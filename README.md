# Block 3 project: Electronic Patient Dossier

## What the app does

`FULL Codes project` is a console-based JDM (Juvenile Dermatomyositis) patient dossier and progression tracker.

It:
- loads patient records from a SQLite database,
- combines clinical CMAS scores with lab biomarker results into visit timelines,
- computes a disease progression status per patient (`IMPROVING`, `STABLE`, `WORSENING`),
- provides a menu to list all patients or search by patient ID.

## Folder contents (`FULL Codes project/`)

- `src/` - Java source code
  - `Main.java` - app entry point, data loading, menu startup
  - `DataLoader.java` - SQLite access + mapping database rows to domain objects
  - `EPDMenu.java` - interactive CLI menu
  - `ProgressionAnalyzer.java` - trend logic using CMAS and CXCL10
  - `PatientRepository.java` - in-memory patient storage
  - Domain model: `Patient.java`, `Visit.java`, `CMASScore.java`, `BiomarkerResult.java`, `ProgressionStatus.java`
- `data/` - dataset and SQLite DB used by the project
- `lib/` - required runtime jars (`sqlite-jdbc`, `slf4j-api`)
- `bin/` - compiled `.class` files

## Core workflow

1. `Main` creates a `PatientRepository`.
2. `DataLoader` reads all patient IDs from the database and loads each patient's visits.
3. Each `Visit` may contain one CMAS score and many biomarker measurements.
4. `EPDMenu` lets the user:
   - view all patients with computed progression status,
   - search for a patient by ID.
5. `ProgressionAnalyzer` compares the two most recent visits:
   - CMAS up + CXCL10 down -> `IMPROVING`
   - CMAS down or CXCL10 up -> `WORSENING`
   - otherwise -> `STABLE`