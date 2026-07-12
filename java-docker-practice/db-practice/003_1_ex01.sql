SET SERVEROUTPUT ON;
DECLARE
    total_books   NUMBER;
    books_checked_out NUMBER;
BEGIN
    SELECT COUNT(*) INTO total_books FROM books;
    SELECT
        COUNT(*) INTO books_checked_out
    FROM checked_out;
    DBMS_OUTPUT.PUT_LINE('Number of books: ' || total_books);
    DBMS_OUTPUT.PUT_LINE('Books checked out: ' || books_checked_out);
END;
/

BEGIN
    FOR book IN (SELECT * FROM checked_out) LOOP
        DBMS_OUTPUT.PUT_LINE('ISBN: ' || book.isbn || ' Time: ' || TO_CHAR(book.checked_out_at, 'YYYY-MM-DD HH24:MI:SS'));
    END LOOP;
END;
/
