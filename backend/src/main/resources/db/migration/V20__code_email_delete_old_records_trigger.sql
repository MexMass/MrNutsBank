DROP FUNCTION IF EXISTS delete_older_email_verifications CASCADE;

CREATE OR REPLACE FUNCTION delete_older_code_emails()
   RETURNS TRIGGER
   LANGUAGE PLPGSQL
AS $$
BEGIN
   DELETE FROM code_email
   WHERE user_id = NEW.user_id
   AND type = NEW.type;

   DELETE FROM code_email
   WHERE expiry_date < now();

   RETURN NEW;
END;
$$;

CREATE TRIGGER before_insert_code_email_trigger
BEFORE INSERT
ON code_email
FOR EACH ROW
EXECUTE FUNCTION delete_older_code_emails();