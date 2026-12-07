-- Himanshu's Physician demo records
INSERT INTO Physician VALUES(1,'John Dorian','Staff Internist',111111111);
INSERT INTO Physician VALUES(2,'Elliot Reid','Attending Physician',222222222);
INSERT INTO Physician VALUES(3,'Christopher Turk','Surgical Attending Physician',333333333);
INSERT INTO Physician VALUES(4,'Percival Cox','Senior Attending Physician',444444444);
INSERT INTO Physician VALUES(5,'Bob Kelso','Head Chief of Medicine',555555555);
INSERT INTO Physician VALUES(6,'Todd Quinlan','Surgical Attending Physician',666666666);
INSERT INTO Physician VALUES(7,'John Wen','Surgical Attending Physician',777777777);
INSERT INTO Physician VALUES(8,'Keith Dudemeister','MD Resident',888888888);
INSERT INTO Physician VALUES(9,'Molly Clock','Attending Psychiatrist',999999999);

-- Kalyan's department demo records
INSERT INTO Department (DepartmentID, Name, Head) VALUES
  (1, 'General Medicine', 4), (2, 'Surgery', 7), (3, 'Psychiatry', 9);

-- Purva's procedure demo records
INSERT INTO Procedures (Code, Name, Cost) VALUES
  (1, 'Ultrasound', 1200.00), (2, 'ECG', 450.00), (3, 'X-ray', 600.00);

-- Harshada's nurse demo records
INSERT INTO Nurse (EmployeeID, Name, Position, Registered, SSN, Active) VALUES
  (101, 'Carla Espinosa', 'Head Nurse', TRUE, 900000101, TRUE),
  (102, 'Paul Flowers', 'Staff Nurse', TRUE, 900000102, TRUE),
  (103, 'Laverne Roberts', 'Staff Nurse', TRUE, 900000103, TRUE);

-- Harish's fictional patient demo records
INSERT INTO Patient (SSN, Name, Address) VALUES
  (900001001, 'Alex Morgan', '12 Sample Lane'),
  (900001002, 'Sam Taylor', '24 Sample Lane'),
  (900001003, 'Robin Lee', '36 Sample Lane');
