-- Azure SQL, the default schema is dbo
-- Azure SQL / SQL Server does NOT support multi-row inserts

INSERT INTO dbo.users (userid, name, age, sex, address, email) 
VALUES (1001, 'Adam Smith', 35, 'M', 'Toronto', 'adam.smith@email.com');

INSERT INTO dbo.users (userid, name, age, sex, address, email) 
VALUES (1002, 'Emily Chen', 29, 'F', 'Vancouver', 'emily.chen@email.com');

INSERT INTO dbo.users (userid, name, age, sex, address, email) 
VALUES (1003, 'John Doe', 42, 'M', 'Montreal', 'john.doe@email.com');

INSERT INTO dbo.users (userid, name, age, sex, address, email) 
VALUES (1004, 'Anna Lee', 31, 'F', 'Calgary', 'anna.lee@email.com');

INSERT INTO dbo.users (userid, name, age, sex, address, email) 
VALUES (1005, 'Michael Brown', 28, 'M', 'Ottawa', 'michael.brown@email.com');

------------------------
INSERT INTO dbo.user_details (userid, department, title, superviser) 
VALUES (1001, 'IT', 'Senior Dev', 'David Wilson');

INSERT INTO dbo.user_details (userid, department, title, superviser) 
VALUES (1002, 'Finance', 'Accountant', 'Laura Green');

INSERT INTO dbo.user_details (userid, department, title, superviser) 
VALUES (1003, 'Operations', 'Manager', 'Robert King');

INSERT INTO dbo.user_details (userid, department, title, superviser) 
VALUES (1004, 'Marketing', 'Analyst', 'Susan White');

INSERT INTO dbo.user_details (userid, department, title, superviser) 
VALUES (1005, 'IT', 'Developer', 'David Wilson');

----------------------
INSERT INTO dbo.pays (userid, salary, rrsp, deduction) 
VALUES (1001, 95000, 5000, 12000);

INSERT INTO dbo.pays (userid, salary, rrsp, deduction) 
VALUES (1002, 72000, 4000, 9000);

INSERT INTO dbo.pays (userid, salary, rrsp, deduction) 
VALUES (1003, 110000, 6000, 15000);

INSERT INTO dbo.pays (userid, salary, rrsp, deduction) 
VALUES (1004, 80000, 4500, 10000);

INSERT INTO dbo.pays (userid, salary, rrsp, deduction) 
VALUES (1005, 78000, 4000, 9500);
