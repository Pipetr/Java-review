CREATE OR REPLACE PROCEDURE checkout_book (
       p_isbn           IN  books.isbn%TYPE,
       p_borrower_id    IN  borrowers.borrower_id%TYPE,
       p_status         OUT VARCHAR2
) IS
    v_book_count        NUMBER;
    v_borrower_count    NUMBER;
    v_checked_out       NUMBER;
BEGIN
    SELECT count(*) INTO v_book_count
    FROM books WHERE isbn = p_isbn;

    SELECT count(*) INTO v_borrower_count
    FROM borrowers WHERE borrower_id = p_borrower_id;

    SELECT count(*) INTO v_checked_out
    FROM checked_out WHERE isbn = p_isbn;

    IF v_book_count = 0 THEN
        p_status := 'ERROR: Book not found';
        RETURN;
    END IF;

    IF v_borrower_count = 0 THEN
       p_status := 'ERROR: Borrower not found';
       RETURN;
    END IF;

    IF v_checked_out > 0 THEN
       p_status := 'ERROR: Book already checked out';
       RETURN;
    END IF;

    INSERT INTO checked_out (isbn) VALUES (p_isbn);
--  The trigger will take care of this
--     INSERT INTO checkout_log (isbn, borrower_id, action)
--     VALUES (p_isbn, p_borrower_id, 'CHECKOUT');

    p_status := 'SUCCESS';

EXCEPTION
    WHEN OTHERS THEN
        p_status := 'Unexpected error: ' || SQLERRM;
END;
/

SET SERVEROUTPUT ON;
-- Test 1: book not found
DECLARE v_status VARCHAR2(200);
BEGIN checkout_book('0000000000', 1, v_status);
DBMS_OUTPUT.PUT_LINE('Test 1: ' || v_status); END;
/

-- Test 2: borrower not found
DECLARE v_status VARCHAR2(200);
BEGIN checkout_book('0306406152', 99, v_status);
DBMS_OUTPUT.PUT_LINE('Test 2: ' || v_status); END;
/

-- Test 3: success
DECLARE v_status VARCHAR2(200);
BEGIN checkout_book('0306406152', 1, v_status);
DBMS_OUTPUT.PUT_LINE('Test 3: ' || v_status); END;
/

-- Test 4: already checked out
DECLARE v_status VARCHAR2(200);
BEGIN checkout_book('0306406152', 1, v_status);
DBMS_OUTPUT.PUT_LINE('Test 4: ' || v_status); END;
/