import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Loads Patient domain objects from the SQLite project database.
 */
public class DataLoader {

    private static final DateTimeFormatter DB_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static volatile boolean sqliteDriverReady = false;

    private final String jdbcUrl;

    public DataLoader(String dbPath) {
        this.jdbcUrl = "jdbc:sqlite:" + dbPath;
    }

    public Patient loadFirstPatient() throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement stmt = connection.prepareStatement(
                 "SELECT PatientID FROM patients ORDER BY PatientID LIMIT 1");
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {
                return null;
            }

            return loadPatientById(rs.getString("PatientID"));
        }
    }

    public Patient loadPatientById(String patientId) throws SQLException {
        try (Connection connection = openConnection()) {
            Patient patient = loadPatientHeader(connection, patientId);
            if (patient == null) {
                return null;
            }

            Map<LocalDate, Visit> visitsByDate = new HashMap<>();
            loadCmasScores(connection, patientId, visitsByDate);
            loadBiomarkerResults(connection, patientId, visitsByDate);

            List<Visit> orderedVisits = new ArrayList<>(visitsByDate.values());
            orderedVisits.sort(Comparator.comparing(Visit::getDate));
            for (Visit visit : orderedVisits) {
                patient.addVisit(visit);
            }

            return patient;
        }
    }

    private Connection openConnection() throws SQLException {
        ensureSqliteDriver();
        return DriverManager.getConnection(jdbcUrl);
    }

    private void ensureSqliteDriver() throws SQLException {
        if (sqliteDriverReady) {
            return;
        }

        try {
            Class.forName("org.sqlite.JDBC");
            sqliteDriverReady = true;
            return;
        } catch (ClassNotFoundException | NoClassDefFoundError ignored) {
            // Fall through and try loading jars from ./lib for IDE runs.
        }

        Driver loadedDriver = loadSqliteDriverFromLocalLib();
        DriverManager.registerDriver(new DriverShim(loadedDriver));
        sqliteDriverReady = true;
    }

    private Driver loadSqliteDriverFromLocalLib() throws SQLException {
        File libDir = new File("lib");
        File[] jarFiles = libDir.listFiles(file -> file.getName().endsWith(".jar"));

        if (jarFiles == null || jarFiles.length == 0) {
            throw new SQLException(
                "SQLite JDBC driver not found. Put sqlite-jdbc and slf4j jars in ./lib or add them to the run classpath."
            );
        }

        URL[] urls = new URL[jarFiles.length];
        for (int i = 0; i < jarFiles.length; i++) {
            try {
                urls[i] = jarFiles[i].toURI().toURL();
            } catch (MalformedURLException e) {
                throw new SQLException("Invalid jar path: " + jarFiles[i].getAbsolutePath(), e);
            }
        }

        try {
            URLClassLoader loader = new URLClassLoader(urls, DataLoader.class.getClassLoader());
            Class<?> driverClass = Class.forName("org.sqlite.JDBC", true, loader);
            return (Driver) driverClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | NoClassDefFoundError e) {
            throw new SQLException(
                "Failed to load SQLite JDBC from ./lib. Ensure sqlite-jdbc and slf4j-api jars are present.",
                e
            );
        }
    }

    /**
     * Wrapper keeps DriverManager happy when a Driver is loaded by a child classloader.
     */
    private static class DriverShim implements Driver {
        private final Driver driver;

        private DriverShim(Driver driver) {
            this.driver = driver;
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return driver.connect(url, info);
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }

        @Override
        public java.sql.DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }

        @Override
        public int getMajorVersion() {
            return driver.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return driver.getMinorVersion();
        }

        @Override
        public boolean jdbcCompliant() {
            return driver.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }

    private Patient loadPatientHeader(Connection connection, String patientId) throws SQLException {
        String sql = "SELECT PatientID, Name FROM patients WHERE PatientID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Patient(rs.getString("PatientID"), rs.getString("Name"));
            }
        }
    }

    private void loadCmasScores(Connection connection, String patientId, Map<LocalDate, Visit> visitsByDate) throws SQLException {
        String sql = """
            SELECT Date, Score, AssessmentType
            FROM clinicalAssessments
            WHERE PatientID = ?
            ORDER BY Date
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalDate visitDate = parseDate(rs.getString("Date"));
                    if (visitDate == null) {
                        continue;
                    }

                    int score = (int) Math.round(rs.getDouble("Score"));
                    String assessmentType = rs.getString("AssessmentType");

                    Visit visit = visitsByDate.computeIfAbsent(visitDate, Visit::new);
                    visit.setCmasScore(new CMASScore(visitDate, score, assessmentType));
                }
            }
        }
    }

    private void loadBiomarkerResults(Connection connection, String patientId, Map<LocalDate, Visit> visitsByDate)
        throws SQLException {
        String sql = """
            SELECT
                m.DateTime,
                m.Value,
                COALESCE(NULLIF(lr.ResultName_English, ''), NULLIF(lr.ResultNameEN, ''), lr.ResultNameNL, 'Unknown') AS BiomarkerName,
                COALESCE(lt.GroupName, 'Unknown') AS GroupName,
                COALESCE(lr.Unit, '') AS Unit
            FROM measurements m
            JOIN labResults lr ON lr.LabResultID = m.LabResultID
            LEFT JOIN labTypes lt ON lt.LabResultGroupID = lr.LabResultGroupID
            WHERE lr.PatientID = ?
            ORDER BY m.DateTime
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime dateTime = parseDateTime(rs.getString("DateTime"));
                    if (dateTime == null) {
                        continue;
                    }

                    Visit visit = visitsByDate.computeIfAbsent(dateTime.toLocalDate(), Visit::new);
                    visit.addBiomarkerResult(new BiomarkerResult(
                        rs.getString("BiomarkerName"),
                        rs.getString("Value"),
                        rs.getString("Unit"),
                        rs.getString("GroupName"),
                        dateTime
                    ));
                }
            }
        }
    }

    private LocalDate parseDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }

        String trimmed = rawDate.trim();
        if (trimmed.length() >= 10) {
            trimmed = trimmed.substring(0, 10);
        }

        try {
            return LocalDate.parse(trimmed);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String rawDateTime) {
        if (rawDateTime == null || rawDateTime.isBlank()) {
            return null;
        }

        String trimmed = rawDateTime.trim();

        try {
            return LocalDateTime.parse(trimmed, DB_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(trimmed);
            } catch (DateTimeParseException e) {
                return null;
            }
        }
    }

    public List<Patient> loadAllPatients() throws SQLException {
        List<Patient> allPatients = new ArrayList<>();
        String sql = "SELECT PatientID FROM patients";
        
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
             
            while (rs.next()) {
                Patient p = loadPatientById(rs.getString("PatientID"));
                if (p != null) {
                    allPatients.add(p);
                }
            }
        }
        return allPatients;
    }
}
