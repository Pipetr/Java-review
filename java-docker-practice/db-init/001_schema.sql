-- This file runs automatically (as SYS) the FIRST time the oracle-db
-- container starts. We switch into the practice user's schema so the
-- tables actually land where you expect them, then build the same
-- schema used throughout the PL/SQL practice file.

ALTER SESSION SET CONTAINER = FREEPDB1;

ALTER SESSION SET CURRENT_SCHEMA = PRACTICE;

CREATE TABLE departments (
    dept_id    NUMBER PRIMARY KEY,
    dept_name  VARCHAR2(50)
);

CREATE TABLE employees (
    emp_id     NUMBER PRIMARY KEY,
    emp_name   VARCHAR2(100),
    salary     NUMBER,
    dept_id    NUMBER REFERENCES departments(dept_id),
    hire_date  DATE
);

INSERT INTO departments VALUES (1, 'Engineering');
INSERT INTO departments VALUES (2, 'Sales');
INSERT INTO departments VALUES (3, 'HR');

INSERT INTO employees VALUES (101, 'Alice Chen', 75000, 1, DATE '2022-03-15');
INSERT INTO employees VALUES (102, 'Brian Osei', 62000, 2, DATE '2021-07-01');
INSERT INTO employees VALUES (103, 'Carla Reyes', 58000, 3, DATE '2023-01-10');
INSERT INTO employees VALUES (104, 'David Kim', 91000, 1, DATE '2020-11-20');

COMMIT;
