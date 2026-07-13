CREATE OR REPLACE PACKAGE library_mgmt AS
       PROCEDURE checkout_book(p_isbn IN books.isbn%TYPE,
                               p_borrower_id IN borrowers.borrower_id%TYPE,
                               p_status OUT VARCHAR2 );

       PROCEDURE checkin_book(p_isbn IN books.isbn%TYPE,
                              p_status OUT VARCHAR2);

       FUNCTION days_checked_out(p_isbn IN books.isbn%TYPE)
            RETURN NUMBER;
END library_mgmt;
/

CREATE OR REPLACE PACKAGE BODY library_mgmt AS
    -- check out book procedure ---
    PROCEDURE checkout_book (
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
        p_status := 'SUCCESS';
    EXCEPTION
        WHEN OTHERS THEN
            p_status := 'Unexpected error: ' || SQLERRM;
    END checkout_book;

    -- procedure check in --
    PROCEDURE checkin_book (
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
        p_status := 'SUCCESS';

    EXCEPTION
        WHEN OTHERS THEN
            p_status := 'Unexpected error: ' || SQLERRM;

    END checkin_book;

    -- days checked out function
    function days_checked_out (
       p_isbn in books.isbn%type
    ) return number is
           v_days_checked_out number;
           v_checked_out number;
           v_book_count number;
    begin
        select count(*) into v_book_count
        from books where isbn = p_isbn;

        if v_book_count = 0 then
                   return -1;
        end if;

        select  count(*) into v_checked_out
        from checked_out where isbn = p_isbn;

        if v_checked_out = 0 then
               return -1;
        end if;

        select TRUNC(SYSDATE) - TRUNC(checked_out_at) as days_checked_out into v_days_checked_out
        from checked_out where isbn = p_isbn;

        if v_days_checked_out is not null then
               return v_days_checked_out;
        end if;
        return -1;

    EXCEPTION
        WHEN OTHERS THEN
            RETURN -1;

    end days_checked_out;
END library_mgmt;
/

-- usage:
SET SERVEROUTPUT ON;

-- Test 1: checkout — book not found
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkout_book('0000000000', 1, v_status);
    DBMS_OUTPUT.PUT_LINE('Test 1: ' || v_status);
END;
/

-- Test 2: checkout — borrower not found
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkout_book('0306406152', 99, v_status);
    DBMS_OUTPUT.PUT_LINE('Test 2: ' || v_status);
END;
/

-- Test 3: checkout — success
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkout_book('0306406152', 1, v_status);
    DBMS_OUTPUT.PUT_LINE('Test 3: ' || v_status);
END;
/

-- Test 4: checkout — already checked out
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkout_book('0306406152', 2, v_status);
    DBMS_OUTPUT.PUT_LINE('Test 4: ' || v_status);
END;
/

-- Test 5: days checked out — currently checked out (should be 0 or more)
BEGIN
    DBMS_OUTPUT.PUT_LINE('Test 5: ' || library_mgmt.days_checked_out('0306406152'));
END;
/

-- Test 6: checkin — success
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkin_book('0306406152', v_status);
    DBMS_OUTPUT.PUT_LINE('Test 6: ' || v_status);
END;
/

-- Test 7: checkin — not checked out
DECLARE v_status VARCHAR2(200);
BEGIN
    library_mgmt.checkin_book('0306406152', v_status);
    DBMS_OUTPUT.PUT_LINE('Test 7: ' || v_status);
END;
/

-- Test 8: days checked out — not checked out (should be -1)
BEGIN
    DBMS_OUTPUT.PUT_LINE('Test 8: ' || library_mgmt.days_checked_out('0306406152'));
END;
/

-- Verify audit log captured everything
SELECT isbn, action, action_date
FROM checkout_log
ORDER BY action_date;
