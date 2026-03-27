import pandas as pd
import sqlite3
import uuid

conn = sqlite3.connect('projectDatabase.db')
cursor = conn.cursor()

def import_csv(file_name, table_name):
    df = pd.read_csv(file_name)

    if table_name == "clinicalAssessments":
        first_col = df.columns[0]
        df = df.rename(columns={first_col: "AssessmentType"})

        # CMAS headers mix YYYY-MM-DD and DD-MM-YYYY; parse both explicitly.
        value_columns = [col for col in df.columns if col != "AssessmentType"]
        parsed_iso = pd.to_datetime(value_columns, format="%Y-%m-%d", errors="coerce")
        parsed_dmy = pd.to_datetime(value_columns, format="%d-%m-%Y", errors="coerce")
        parsed_dates = [iso if pd.notna(iso) else dmy for iso, dmy in zip(parsed_iso, parsed_dmy)]
        date_map = {
            col: parsed
            for col, parsed in zip(value_columns, parsed_dates)
            if pd.notna(parsed)
        }

        # CMAS.csv is wide (dates as columns); convert to one row per score/date.
        df = df.melt(id_vars=["AssessmentType"], var_name="Date", value_name="Score")
        df["Date"] = df["Date"].map(date_map)
        df["Score"] = pd.to_numeric(df["Score"], errors="coerce")
        df["AssessmentType"] = df["AssessmentType"].astype(str).str.strip()
        df = df.dropna(subset=["Date", "Score"])

        patient_df = pd.read_csv("PatientX/Patient.csv", usecols=["PatientID"])
        patient_id = patient_df["PatientID"].dropna().iloc[0]
        df["PatientID"] = patient_id
        df["AssessmentID"] = df.apply(
            lambda row: str(
                uuid.uuid5(
                    uuid.NAMESPACE_URL,
                    f"{row['PatientID']}|{row['AssessmentType']}|{row['Date'].date()}",
                )
            ),
            axis=1,
        )
        df = df[["AssessmentID", "PatientID", "AssessmentType", "Date", "Score"]]

    if table_name == "labResults":
        df = df.rename(columns={"ResultName": "ResultNameNL"})

    if "DateTime" in df.columns:
        cleaned_datetime = (
            df["DateTime"]
            .astype(str)
            .str.replace(r"^\s*\n+", "", regex=True)
            .str.strip()
        )

        df["DateTime"] = pd.to_datetime(
            cleaned_datetime,
            format="%d-%m-%Y%H:%M",
            errors="coerce",
        )

    df.to_sql(table_name, conn, if_exists='append', index=False)
    print(f"Data from {file_name} imported into {table_name} table.")

def import_column(file_name, id_column, value_column, table_name, importing_column):

    df = pd.read_csv(file_name, usecols=[id_column, value_column])
    df_existing = pd.read_sql(f"SELECT * FROM {table_name}", conn)

    df_merged = df_existing.merge(
        df.rename(columns={value_column:importing_column}),
        on = id_column,
        how = "left",
    )

    df_merged.to_sql(table_name, conn, if_exists='replace', index=False)

# import_column("PatientX/LabResults(EN).csv","LabResultID","ResultName_English","labResults","ResultName_English")
# import_csv("PatientX/CMAS.csv", "clinicalAssessments")
