CREATE TABLE Physician (
                           EmployeeID INTEGER NOT NULL PRIMARY KEY,
                           Name VARCHAR(30) NOT NULL,
                           Position VARCHAR(30) NOT NULL,
                           SSN INTEGER NOT NULL
);
CREATE TABLE Department (
                            DepartmentID INTEGER NOT NULL PRIMARY KEY,
                            Name VARCHAR(30) NOT NULL,
                            Head INTEGER NOT NULL,
                            is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE Affiliated_With (
                                 Physician INTEGER NOT NULL,
                                 Department INTEGER NOT NULL,
                                 PrimaryAffiliation BIT NOT NULL,
                                 PRIMARY KEY (Physician, Department)
);
CREATE TABLE Procedures (
                            Code INTEGER NOT NULL PRIMARY KEY,
                            Name VARCHAR(30) NOT NULL,
                            Cost REAL NOT NULL,
                            Active BOOLEAN NOT NULL DEFAULT TRUE,
                            is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE Trained_In (
                            Physician INTEGER NOT NULL,
                            Treatment INTEGER NOT NULL,
                            CertificationDate DATETIME NOT NULL,
                            CertificationExpires DATETIME NOT NULL,
                            PRIMARY KEY (Physician, Treatment)
);
CREATE TABLE Patient (
                         SSN INTEGER NOT NULL PRIMARY KEY,
                         Name VARCHAR(30) NOT NULL,
                         Address VARCHAR(30) NOT NULL,
                         Phone VARCHAR(30) NOT NULL,
                         InsuranceID INTEGER NOT NULL,
                         PCP INTEGER NOT NULL,
                         Active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE Nurse (
                       EmployeeID INTEGER NOT NULL PRIMARY KEY,
                       Name VARCHAR(30) NOT NULL,
                       Position VARCHAR(30) NOT NULL,
                       Registered BIT NOT NULL,
                       SSN INTEGER NOT NULL,
                       Active BOOLEAN NOT NULL DEFAULT TRUE,
                       is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE Appointment (
                             AppointmentID INTEGER NOT NULL PRIMARY KEY,
                             Patient INTEGER NOT NULL,
                             PrepNurse INTEGER,
                             Physician INTEGER NOT NULL,
                             Starto DATETIME NOT NULL,
                             Endo DATETIME NOT NULL,
                             ExaminationRoom TEXT NOT NULL
);
CREATE TABLE Medication (
                            Code INTEGER NOT NULL PRIMARY KEY,
                            Name VARCHAR(30) NOT NULL,
                            Brand VARCHAR(30) NOT NULL,
                            Description VARCHAR(30) NOT NULL
);
CREATE TABLE Prescribes (
                            Physician INTEGER NOT NULL,
                            Patient INTEGER NOT NULL,
                            Medication INTEGER NOT NULL,
                            `Date` DATETIME NOT NULL,
                            `Appointment` INTEGER,
                            Dose VARCHAR(30) NOT NULL,
                            PRIMARY KEY (Physician, Patient, Medication, `Date`)
);
CREATE TABLE Room (
                      RoomNumber INTEGER NOT NULL PRIMARY KEY,
                      RoomType VARCHAR(30) NOT NULL,
                      BlockFloor INTEGER NOT NULL,
                      BlockCode INTEGER NOT NULL,
                      Unavailable BIT NOT NULL
);
CREATE TABLE Stay (
                      StayID INTEGER NOT NULL PRIMARY KEY,
                      Patient INTEGER NOT NULL,
                      Room INTEGER NOT NULL,
                      StayStart DATETIME NOT NULL,
                      StayEnd DATETIME NOT NULL
);
CREATE TABLE Undergoes (
                           Patient INTEGER NOT NULL,
                           Procedures INTEGER NOT NULL,
                           Stay INTEGER NOT NULL,
                           DateUndergoes DATETIME NOT NULL,
                           Physician INTEGER NOT NULL,
                           AssistingNurse INTEGER,
                           PRIMARY KEY (Patient, Procedures, Stay, DateUndergoes)
);


-- Nurse association records use a composite key including the duty interval.
CREATE TABLE On_Call (
                         Nurse INTEGER NOT NULL,
                         BlockFloor INTEGER NOT NULL,
                         BlockCode INTEGER NOT NULL,
                         OnCallStart DATETIME NOT NULL,
                         OnCallEnd DATETIME NOT NULL,
                         PRIMARY KEY (Nurse, BlockFloor, BlockCode, OnCallStart, OnCallEnd)
);