CREATE OR REPLACE FUNCTION delete_older_users_refresh_tokens()
   RETURNS TRIGGER
   LANGUAGE PLPGSQL
AS $$
BEGIN
   DELETE FROM refresh_token
   WHERE user_id = NEW.user_id;

   RETURN NEW;
END;
$$;

CREATE TRIGGER before_insert_refresh_token_trigger
BEFORE INSERT
ON refresh_token
FOR EACH ROW
EXECUTE FUNCTION delete_older_users_refresh_tokens();