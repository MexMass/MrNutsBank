import axios from "axios";
import { Button } from "../ui/button";
import { UserContext } from "./contexts/UserContext";
import { useContext } from "react";

function GetDetails() {
  const { setUser } = useContext(UserContext);

  const getDetails = async () => {
    try {
      const res = await axios.get("http://localhost:8080/api/v1/user", {
        withCredentials: true,
      });
      setUser(res.data.user);
    } catch (err) {
      console.log(err);
    }
  };

  return (
    <>
      <Button onClick={getDetails}>Get user details</Button>
    </>
  );
}

export default GetDetails;
