import pandas as pd
import sqlite3

conn = sqlite3.connect('projectDatabase.db')
cursor = conn.cursor()

def import_csv(file_name, table_name):
    df = pd.read_csv(file_name)
    if table_name == "patients":
        df = df.rename(columns={"PatientID": "patientId", "Name": "name"})
    df.to_sql(table_name, conn, if_exists='append', index=False)
    print(f"Data from {file_name} imported into {table_name} table.")

import_csv("PatientX/Patient.csv", "patients")