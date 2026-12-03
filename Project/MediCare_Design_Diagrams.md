# MediCare – Smart Hospital Management System
## AOOP Project | Group 1 | Section S4

---

# 1. Entity Relationship (ER) Diagram

The ER model covers user accounts and role profiles, departments, appointments, medical records, and bills.

```mermaid
erDiagram
    USER {
        int user_id PK
        string full_name
        string email UK
        string password_hash
        string role
    }

    PATIENT {
        int patient_id PK
        int user_id FK,UK
        date date_of_birth
        string gender
        string phone
        string address
    }

    DOCTOR {
        int doctor_id PK
        int user_id FK,UK
        int department_id FK
        string specialization
        string availability
    }

    DEPARTMENT {
        int department_id PK
        string department_name
        string description
    }

    APPOINTMENT {
        int appointment_id PK
        int patient_id FK
        int doctor_id FK
        date appointment_date
        time appointment_time
        string status
        string reason
    }

    MEDICAL_RECORD {
        int record_id PK
        int appointment_id FK,UK
        string diagnosis
        string prescription
        date record_date
    }

    BILL {
        int bill_id PK
        int appointment_id FK,UK
        decimal amount
        date bill_date
        string payment_status
        string payment_method
    }

    USER ||--o| PATIENT : "has patient profile"
    USER ||--o| DOCTOR : "has doctor profile"
    DEPARTMENT ||--o{ DOCTOR : "contains"
    PATIENT ||--o{ APPOINTMENT : "books"
    DOCTOR ||--o{ APPOINTMENT : "attends"
    APPOINTMENT ||--o| MEDICAL_RECORD : "may generate"
    APPOINTMENT ||--o| BILL : "may generate"
```


---

# 2. System Architecture

The AOOP implementation is a Java desktop application. Swing handles screens, controller classes handle user actions, service classes contain application rules, DAO classes handle persistence through JDBC, and MySQL stores the records.

```mermaid
flowchart TB
    ROLES["Roles: Patient / Doctor / Admin"]

    subgraph PRESENTATION["1. Presentation Layer – Java Swing"]
        LOGIN["Login / Registration"]
        PATIENT_UI["Patient Dashboard"]
        DOCTOR_UI["Doctor Dashboard"]
        ADMIN_UI["Admin Dashboard"]
        BOOK_UI["Appointment & Records Screens"]
    end

    subgraph APPLICATION["2. Application Layer – Java"]
        CONTROLLER["Controllers"]
        AUTH["Authentication Service"]
        PATIENT_SVC["Patient & Doctor Services"]
        APPT_SVC["Appointment Service"]
        RECORD_SVC["Medical Record Service"]
        BILL_SVC["Billing Service"]
    end

    subgraph DOMAIN["3. Domain / OOP Model"]
        USER["User (abstract)"]
        PATIENT["Patient"]
        DOCTOR["Doctor"]
        ADMIN["Admin"]
        APPT["Appointment"]
        RECORD["MedicalRecord"]
        BILL["Bill"]
        INTERFACES["Interfaces: Payment, Notification"]
    end

    subgraph DATA["4. Data Access Layer"]
        DAO["DAO Interfaces / Implementations"]
        JDBC["JDBC Connection & PreparedStatement"]
    end

    DB[("MySQL Database")]

    ROLES --> PRESENTATION
    LOGIN --> CONTROLLER
    PATIENT_UI --> CONTROLLER
    DOCTOR_UI --> CONTROLLER
    ADMIN_UI --> CONTROLLER
    BOOK_UI --> CONTROLLER

    CONTROLLER --> AUTH
    CONTROLLER --> PATIENT_SVC
    CONTROLLER --> APPT_SVC
    CONTROLLER --> RECORD_SVC
    CONTROLLER --> BILL_SVC

    AUTH --> USER
    USER --> PATIENT
    USER --> DOCTOR
    USER --> ADMIN
    APPT_SVC --> APPT
    RECORD_SVC --> RECORD
    BILL_SVC --> BILL
    BILL_SVC -. "implements / uses" .-> INTERFACES

    AUTH --> DAO
    PATIENT_SVC --> DAO
    APPT_SVC --> DAO
    RECORD_SVC --> DAO
    BILL_SVC --> DAO
    DAO --> JDBC
    JDBC <--> DB
```



