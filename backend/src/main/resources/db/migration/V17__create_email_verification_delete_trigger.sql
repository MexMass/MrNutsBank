CREATE OR REPLACE FUNCTION delete_older_email_verifications()
   RETURNS TRIGGER
   LANGUAGE PLPGSQL
AS $$
BEGIN
   DELETE FROM email_verification
   WHERE user_id = NEW.user_id;

   DELETE FROM email_verification
   WHERE expiry_date < now();

   RETURN NEW;
END;
$$;

CREATE TRIGGER before_insert_email_verification_trigger
BEFORE INSERT
ON email_verification
FOR EACH ROW
EXECUTE FUNCTION delete_older_email_verifications();