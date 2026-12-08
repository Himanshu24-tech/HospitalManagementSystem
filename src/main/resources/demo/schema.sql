CREATE TABLE Physician (
  EmployeeID INTEGER NOT NULL,
  Name VARCHAR(30) NOT NULL,
  Position VARCHAR(30) NOT NULL,
  SSN INTEGER NOT NULL,
  CONSTRAINT pk_physician PRIMARY KEY(EmployeeID)
);
CREATE TABLE Patient (
                         SSN INTEGER NOT NULL,
                         Name VARCHAR(30) NOT NULL,
                         Address VARCHAR(30) NOT NULL,
                         Phone VARCHAR(30) NOT NULL,
                         InsuranceID INTEGER NOT NULL,
                         PCP INTEGER NOT NULL,
                         Active BOOLEAN NOT NULL DEFAULT TRUE,
                         CONSTRAINT pk_patient PRIMARY KEY(SSN),
                         CONSTRAINT fk_patient_physician FOREIGN KEY(PCP) REFERENCES Physician(EmployeeID)
);
