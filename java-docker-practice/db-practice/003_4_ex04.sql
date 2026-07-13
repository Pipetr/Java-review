create or replace function days_checked_out (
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
end;
/

select days_checked_out('0306406152') from dual;
