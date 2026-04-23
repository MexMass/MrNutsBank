CREATE OR REPLACE FUNCTION delete_older_users_refresh_tokens()
   RETURNS TRIGGER
   LANGUAGE PLPGSQL
AS $$
BEGIN
   DELETE FROM refresh_token
   WHERE user_id = NEW.user_id;

   DELETE FROM refresh_token
   WHERE expiry_date < now() - interval '1 day';

   RETURN NEW;
END;
$$;