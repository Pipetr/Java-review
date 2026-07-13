CREATE OR REPLACE TRIGGER trg_checkout_audit
AFTER INSERT OR DELETE ON checked_out
FOR EACH ROW
DECLARE
    v_action VARCHAR2(50);
BEGIN
    if inserting then
       v_action := 'CHECKOUT';
       insert into checkout_log (isbn, action)
       values (:new.isbn, v_action);

    elsif deleting then
        v_action := 'CHECKIN';
        insert into checkout_log(isbn, action)
        values (:old.isbn, v_action);
    end if;
end;
/

-- Should fire CHECKOUT log entry
INSERT INTO checked_out (isbn) VALUES ('0306406152');
COMMIT;

-- Should fire CHECKIN log entry
DELETE FROM checked_out WHERE isbn = '0306406152';
COMMIT;

-- Verify both entries logged
SELECT * FROM checkout_log ORDER BY action_date;


