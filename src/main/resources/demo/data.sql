INSERT INTO Physician VALUES(1,'John Dorian','Staff Internist',111111111);
INSERT INTO Physician VALUES(2,'Elliot Reid','Attending Physician',222222222);
INSERT INTO Physician VALUES(3,'Christopher Turk','Surgical Attending Physician',333333333);
INSERT INTO Physician VALUES(4,'Percival Cox','Senior Attending Physician',444444444);
INSERT INTO Physician VALUES(5,'Bob Kelso','Head Chief of Medicine',555555555);
INSERT INTO Physician VALUES(6,'Todd Quinlan','Surgical Attending Physician',666666666);
INSERT INTO Physician VALUES(7,'John Wen','Surgical Attending Physician',777777777);
INSERT INTO Physician VALUES(8,'Keith Dudemeister','MD Resident',888888888);
INSERT INTO Physician VALUES(9,'Molly Clock','Attending Psychiatrist',999999999);

INSERT INTO Patient(SSN, Name, Address, Phone, InsuranceID, PCP) VALUES(100000001,'John Smith','42 Foobar Lane','555-0256',68476213,1);
INSERT INTO Patient(SSN, Name, Address, Phone, InsuranceID, PCP) VALUES(100000002,'Grace Ritchie','37 Snafu Drive','555-0512',36546321,2);
INSERT INTO Patient(SSN, Name, Address, Phone, InsuranceID, PCP) VALUES(100000003,'Random J. Patient','101 Omgbbq Street','555-1204',65465421,2);
INSERT INTO Patient(SSN, Name, Address, Phone, InsuranceID, PCP) VALUES(100000004,'Dennis Doe','1100 Foobaz Avenue','555-2048',68421879,3);

INSERT INTO Nurse(EmployeeID, Name, Position, Registered, SSN) VALUES(101,'Carla Espinosa','Head Nurse',TRUE,111111110);
INSERT INTO Nurse(EmployeeID, Name, Position, Registered, SSN) VALUES(102,'Laverne Roberts','Nurse',TRUE,222222220);
INSERT INTO Nurse(EmployeeID, Name, Position, Registered, SSN) VALUES(103,'Paul Flowers','Nurse',FALSE,333333330);

INSERT INTO Procedures(Code, Name, Cost) VALUES(1,'Reverse Rhinopodoplasty',1500.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(2,'Obtuse Pyloric Recombobulation',3750.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(3,'Folded Demiophtalmectomy',4500.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(4,'Complete Walletectomy',10000.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(5,'Obfuscated Dermogastrotomy',4899.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(6,'Reversible Pancreomyoplasty',5600.0);
INSERT INTO Procedures(Code, Name, Cost) VALUES(7,'Follicular Demiectomy',25.0);

INSERT INTO Medication(Code, Name, Brand, Description) VALUES(1,'Procrastin-X','X','N/A');
INSERT INTO Medication(Code, Name, Brand, Description) VALUES(2,'Thesisin','Foo Labs','N/A');
INSERT INTO Medication(Code, Name, Brand, Description) VALUES(3,'Awakin','Bar Laboratories','N/A');

INSERT INTO Room(RoomNumber, RoomType, BlockFloor, BlockCode, Unavailable) VALUES(111,'Single',1,2,FALSE);
INSERT INTO Room(RoomNumber, RoomType, BlockFloor, BlockCode, Unavailable) VALUES(112,'Single',1,2,TRUE);
INSERT INTO Room(RoomNumber, RoomType, BlockFloor, BlockCode, Unavailable) VALUES(123,'Single',1,3,FALSE);

INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(13216584,100000001,101,1,'2008-04-24 10:00:00','2008-04-24 11:00:00','A');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(26548913,100000002,101,2,'2008-04-24 10:00:00','2008-04-24 11:00:00','B');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(36549879,100000001,102,1,'2008-04-25 10:00:00','2008-04-25 11:00:00','A');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(46846589,100000004,103,4,'2008-04-25 10:00:00','2008-04-25 11:00:00','B');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(59871321,100000004,NULL,4,'2008-04-26 10:00:00','2008-04-26 11:00:00','C');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(69879231,100000003,103,2,'2008-04-26 11:00:00','2008-04-26 12:00:00','C');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(76983231,100000001,NULL,3,'2008-04-26 12:00:00','2008-04-26 13:00:00','C');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(86213939,100000004,102,9,'2008-04-27 10:00:00','2008-04-27 11:00:00','A');
INSERT INTO Appointment(AppointmentID, Patient, PrepNurse, Physician, Starto, Endo, ExaminationRoom) VALUES(93216548,100000002,101,2,'2008-04-27 10:00:00','2008-04-27 11:00:00','B');

INSERT INTO Prescribes(Physician, Patient, Medication, `Date`, `Appointment`, Dose) VALUES(1,100000001,1,'2008-04-24 10:47:00',13216584,'5');
INSERT INTO Prescribes(Physician, Patient, Medication, `Date`, `Appointment`, Dose) VALUES(9,100000004,2,'2008-04-27 10:53:00',86213939,'10');
INSERT INTO Prescribes(Physician, Patient, Medication, `Date`, `Appointment`, Dose) VALUES(9,100000004,2,'2008-04-30 16:53:00',NULL,'5');

INSERT INTO Stay(StayID, Patient, Room, StayStart, StayEnd) VALUES(3215,100000001,111,'2008-05-01 00:00:00','2008-05-04 00:00:00');
INSERT INTO Stay(StayID, Patient, Room, StayStart, StayEnd) VALUES(3216,100000003,123,'2008-05-03 00:00:00','2008-05-14 00:00:00');
INSERT INTO Stay(StayID, Patient, Room, StayStart, StayEnd) VALUES(3217,100000004,112,'2008-05-02 00:00:00','2008-05-03 00:00:00');

INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000001,6,3215,'2008-05-02 00:00:00',3,101);
INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000001,2,3215,'2008-05-03 00:00:00',7,101);
INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000004,1,3217,'2008-05-07 00:00:00',3,102);
INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000004,5,3217,'2008-05-09 00:00:00',6,NULL);
INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000001,7,3217,'2008-05-10 00:00:00',7,101);
INSERT INTO Undergoes(Patient, Procedures, Stay, DateUndergoes, Physician, AssistingNurse) VALUES(100000004,4,3217,'2008-05-13 00:00:00',3,103);