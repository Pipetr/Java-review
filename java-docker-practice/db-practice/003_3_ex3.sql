CREATE OR REPLACE PROCEDURE checkin_book (
       p_isbn   IN books.isbn%TYPE,
       p_status OUT VARCHAR2
) IS
       v_book_count     NUMBER;
       v_checked_out    NUMBER;
BEGIN
    SELECT count(*) INTO v_book_count
    FROM books WHERE isbn = p_isbn;

    SELECT count(*) INTO v_checked_out
    FROM checked_out WHERE isbn = p_isbn;

    IF v_book_count = 0 THEN
       p_status := 'ERROR: Book not found';
       RETURN;
    END IF;

    IF v_checked_out = 0 THEN
       p_status := 'ERROR: Book is not checked out';
       RETURN;
    END IF;

    DELETE FROM checked_out
    WHERE isbn = p_isbn;

--  The trigger will handle this step
--     INSERT INTO checkout_log (isbn, action)
--     VALUES (p_isbn, 'CHECKIN');

    p_status := 'SUCCESS';

EXCEPTION
    WHEN OTHERS THEN
        p_status := 'Unexpected error: ' || SQLERRM;
END;
/

SET SERVEROUTPUT ON;
-- Test 1: book not found
DECLARE v_status VARCHAR2(200);
BEGIN checkin_book('0000000000', v_status);
DBMS_OUTPUT.PUT_LINE('Test 1: ' || v_status); END;
/

-- Test 2: Book exists but is not checked out
DECLARE v_status VARCHAR2(200);
BEGIN checkin_book('0140449116', v_status);
DBMS_OUTPUT.PUT_LINE('Test 2: ' || v_status); END;
/

-- Test 3: success
DECLARE v_status VARCHAR2(200);
BEGIN checkin_book('0306406152', v_status);
DBMS_OUTPUT.PUT_LINE('Test 3: ' || v_status); END;
/

-- Test 4: book not checked out
DECLARE v_status VARCHAR2(200);
BEGIN checkin_book('0306406152', v_status);
DBMS_OUTPUT.PUT_LINE('Test 4: ' || v_status); END;
/
