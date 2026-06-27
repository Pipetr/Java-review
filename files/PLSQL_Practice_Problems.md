# PL/SQL — 8 Practice Problems with Solutions

Companion file to Day 5 of the 10-Day Java Interview Prep Plan. All problems use the same simple schema below — set this up first in Oracle (or adapt slightly for another DB if Oracle isn't available; comments note where Oracle-specific syntax is used).

```sql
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
```

---

### Problem 1 — Basic Anonymous Block
**Task:** Print a greeting and the current date using `DBMS_OUTPUT`.

**Solution:**
```sql
SET SERVEROUTPUT ON;

BEGIN
    DBMS_OUTPUT.PUT_LINE('Hello from PL/SQL. Today is: ' || TO_CHAR(SYSDATE, 'YYYY-MM-DD'));
END;
/
```
**Key point:** `SET SERVEROUTPUT ON` is required in SQL*Plus/SQL Developer to actually see `DBMS_OUTPUT` text — a very common "why isn't anything printing" gotcha.

---

### Problem 2 — Stored Procedure with Validation (`IN`/`OUT` params)
**Task:** Write a procedure `GIVE_RAISE` that raises an employee's salary by a percentage, but rejects the raise if it would push salary above 200,000, and returns a status message via an `OUT` parameter.

**Solution:**
```sql
CREATE OR REPLACE PROCEDURE give_raise (
    p_emp_id     IN  employees.emp_id%TYPE,
    p_percentage IN  NUMBER,
    p_status     OUT VARCHAR2
) IS
    v_current_salary employees.salary%TYPE;
    v_new_salary     employees.salary%TYPE;
BEGIN
    SELECT salary INTO v_current_salary
    FROM employees
    WHERE emp_id = p_emp_id;

    v_new_salary := v_current_salary * (1 + p_percentage / 100);

    IF v_new_salary > 200000 THEN
        p_status := 'REJECTED: New salary would exceed cap.';
    ELSE
        UPDATE employees
        SET salary = v_new_salary
        WHERE emp_id = p_emp_id;
        p_status := 'APPROVED: New salary is ' || v_new_salary;
    END IF;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        p_status := 'ERROR: Employee not found.';
END;
/

-- Test it:
DECLARE
    v_result VARCHAR2(200);
BEGIN
    give_raise(101, 10, v_result);
    DBMS_OUTPUT.PUT_LINE(v_result);
END;
/
```
**Key point:** `%TYPE` ties the variable's datatype to the column's, so the procedure stays correct if the column definition ever changes. This is the kind of procedure you'd then call from Java via `CallableStatement` (tying back to Day 4).

---

### Problem 3 — Function Returning a Value
**Task:** Write a function that returns the number of employees in a given department.

**Solution:**
```sql
CREATE OR REPLACE FUNCTION employee_count (
    p_dept_id IN departments.dept_id%TYPE
) RETURN NUMBER IS
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count
    FROM employees
    WHERE dept_id = p_dept_id;

    RETURN v_count;
END;
/

-- Test it:
SELECT employee_count(1) AS engineering_headcount FROM dual;
```
**Key point:** Functions must return exactly one value and are usable directly inside SQL (like above), unlike procedures. Know this distinction cold — it's a near-universal interview question ("difference between a procedure and a function in PL/SQL?").

---

### Problem 4 — Trigger to Prevent Salary Decreases
**Task:** Write a `BEFORE UPDATE` trigger that blocks any update which would lower an employee's salary.

**Solution:**
```sql
CREATE OR REPLACE TRIGGER trg_prevent_salary_decrease
BEFORE UPDATE OF salary ON employees
FOR EACH ROW
BEGIN
    IF :NEW.salary < :OLD.salary THEN
        RAISE_APPLICATION_ERROR(-20001, 'Salary cannot be decreased.');
    END IF;
END;
/

-- Test it (this should fail):
UPDATE employees SET salary = 50000 WHERE emp_id = 101;
```
**Key point:** `:OLD` and `:NEW` are only available in row-level triggers (`FOR EACH ROW`). `RAISE_APPLICATION_ERROR` with a custom negative error number (-20000 to -20999 range) is the standard way to surface a business-rule violation back to the calling application — Java would catch this as a `SQLException`.

---

### Problem 5 — Audit Logging Trigger
**Task:** Every time an employee's salary changes, log the old value, new value, and timestamp into an audit table.

**Solution:**
```sql
CREATE TABLE employees_audit (
    audit_id    NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    emp_id      NUMBER,
    old_salary  NUMBER,
    new_salary  NUMBER,
    changed_at  TIMESTAMP DEFAULT SYSTIMESTAMP
);

CREATE OR REPLACE TRIGGER trg_audit_salary_change
AFTER UPDATE OF salary ON employees
FOR EACH ROW
BEGIN
    INSERT INTO employees_audit (emp_id, old_salary, new_salary)
    VALUES (:OLD.emp_id, :OLD.salary, :NEW.salary);
END;
/
```
**Key point:** Using `AFTER UPDATE` here (rather than `BEFORE`) because we're recording history, not validating — the change has already been accepted by the time we log it. If your Oracle version doesn't support `GENERATED ALWAYS AS IDENTITY` (12c+), use a sequence + trigger instead — be ready to mention that as the "old way."

---

### Problem 6 — Cursor: Loop Through Employees by Department
**Task:** Using an explicit cursor, print each employee's name and salary for a given department, plus a running total.

**Solution:**
```sql
DECLARE
    CURSOR emp_cursor (p_dept_id NUMBER) IS
        SELECT emp_name, salary
        FROM employees
        WHERE dept_id = p_dept_id
        ORDER BY salary DESC;

    v_emp_name employees.emp_name%TYPE;
    v_salary   employees.salary%TYPE;
    v_total    NUMBER := 0;
BEGIN
    OPEN emp_cursor(1);
    LOOP
        FETCH emp_cursor INTO v_emp_name, v_salary;
        EXIT WHEN emp_cursor%NOTFOUND;

        v_total := v_total + v_salary;
        DBMS_OUTPUT.PUT_LINE(v_emp_name || ': ' || v_salary);
    END LOOP;
    CLOSE emp_cursor;

    DBMS_OUTPUT.PUT_LINE('Department total: ' || v_total);
END;
/
```
**Key point:** This is the manual/explicit way. Mention that a `FOR emp_rec IN emp_cursor(1) LOOP ... END LOOP;` (implicit cursor `FOR` loop) does the open/fetch/close automatically — interviewers like hearing you know both, and *why* you might still choose explicit (need more control, e.g. fetching in bulk with `BULK COLLECT`).

---

### Problem 7 — Package Combining Procedure + Function
**Task:** Group the raise procedure and headcount function from Problems 2-3 into a single package.

**Solution:**
```sql
CREATE OR REPLACE PACKAGE emp_management AS
    PROCEDURE give_raise (
        p_emp_id     IN  employees.emp_id%TYPE,
        p_percentage IN  NUMBER,
        p_status     OUT VARCHAR2
    );

    FUNCTION employee_count (
        p_dept_id IN departments.dept_id%TYPE
    ) RETURN NUMBER;
END emp_management;
/

CREATE OR REPLACE PACKAGE BODY emp_management AS

    PROCEDURE give_raise (
        p_emp_id     IN  employees.emp_id%TYPE,
        p_percentage IN  NUMBER,
        p_status     OUT VARCHAR2
    ) IS
        v_current_salary employees.salary%TYPE;
        v_new_salary     employees.salary%TYPE;
    BEGIN
        SELECT salary INTO v_current_salary FROM employees WHERE emp_id = p_emp_id;
        v_new_salary := v_current_salary * (1 + p_percentage / 100);

        IF v_new_salary > 200000 THEN
            p_status := 'REJECTED: New salary would exceed cap.';
        ELSE
            UPDATE employees SET salary = v_new_salary WHERE emp_id = p_emp_id;
            p_status := 'APPROVED: New salary is ' || v_new_salary;
        END IF;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            p_status := 'ERROR: Employee not found.';
    END give_raise;

    FUNCTION employee_count (
        p_dept_id IN departments.dept_id%TYPE
    ) RETURN NUMBER IS
        v_count NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_count FROM employees WHERE dept_id = p_dept_id;
        RETURN v_count;
    END employee_count;

END emp_management;
/

-- Usage:
DECLARE
    v_result VARCHAR2(200);
BEGIN
    emp_management.give_raise(102, 5, v_result);
    DBMS_OUTPUT.PUT_LINE(v_result);
    DBMS_OUTPUT.PUT_LINE('Sales headcount: ' || emp_management.employee_count(2));
END;
/
```
**Key point:** Packages give you a spec (public interface) separate from a body (implementation) — you can change the body without recompiling code that depends on the spec, and you can have private helper procedures in the body that aren't exposed at all. This encapsulation idea is exactly analogous to a Java interface vs. implementation class — a good bridge to mention if asked to compare.

---

### Problem 8 — Custom Exception + `WHEN OTHERS`
**Task:** Write a procedure that raises a custom, named exception for invalid input, and also has a generic catch-all handler.

**Solution:**
```sql
CREATE OR REPLACE PROCEDURE transfer_employee (
    p_emp_id     IN employees.emp_id%TYPE,
    p_new_dept   IN departments.dept_id%TYPE
) IS
    invalid_department EXCEPTION;
    v_dept_exists NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_dept_exists FROM departments WHERE dept_id = p_new_dept;

    IF v_dept_exists = 0 THEN
        RAISE invalid_department;
    END IF;

    UPDATE employees SET dept_id = p_new_dept WHERE emp_id = p_emp_id;

    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Employee ID not found: ' || p_emp_id);
    END IF;

    COMMIT;

EXCEPTION
    WHEN invalid_department THEN
        DBMS_OUTPUT.PUT_LINE('Error: Department ' || p_new_dept || ' does not exist.');
        ROLLBACK;
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Unexpected error: ' || SQLERRM);
        ROLLBACK;
END;
/
```
**Key point:** `WHEN OTHERS` should always come last and is best used as a final safety net that logs `SQLCODE`/`SQLERRM`, not as your primary error-handling strategy — over-relying on it (swallowing every error generically) is a common code-review criticism, and a good thing to mention proactively if asked about error handling philosophy.

---

## Self-Test Checklist
Before moving on, make sure you can explain — without looking at the code — the difference between:
- A procedure vs. a function
- A `BEFORE` vs. `AFTER` trigger, and statement-level vs. row-level
- An implicit cursor (`FOR ... IN ...`) vs. an explicit cursor with `OPEN`/`FETCH`/`CLOSE`
- A package spec vs. package body
- Why `WHEN OTHERS` shouldn't be your only exception handler
