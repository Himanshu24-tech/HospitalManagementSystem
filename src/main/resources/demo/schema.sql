-- Himanshu's Physician master
CREATE TABLE Physician (
  EmployeeID INTEGER NOT NULL,
  Name VARCHAR(30) NOT NULL,
  Position VARCHAR(30) NOT NULL,
  SSN INTEGER NOT NULL,
  CONSTRAINT pk_physician PRIMARY KEY(EmployeeID)
);

-- Kalyan's Department master references Himanshu's Physician master.
CREATE TABLE Department (
  DepartmentID INTEGER PRIMARY KEY,
  Name VARCHAR(50) NOT NULL,
  Head INTEGER REFERENCES Physician(EmployeeID),
  is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Purva's Procedure master
CREATE TABLE Procedures (
  Code INTEGER PRIMARY KEY,
  Name VARCHAR(30) NOT NULL,
  Cost DECIMAL(10,2) NOT NULL,
  Active BOOLEAN NOT NULL DEFAULT TRUE,
  is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Harshada's Nurse master
CREATE TABLE Nurse (
  EmployeeID INTEGER PRIMARY KEY,
  Name VARCHAR(30) NOT NULL,
  Position VARCHAR(30) NOT NULL,
  Registered BOOLEAN NOT NULL,
  SSN INTEGER NOT NULL,
  Active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Harish's Patient master
CREATE TABLE Patient (
  SSN INTEGER PRIMARY KEY,
  Name VARCHAR(50) NOT NULL,
  Address VARCHAR(100) NOT NULL
);
