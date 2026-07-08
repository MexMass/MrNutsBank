import { Button } from "../ui/button";
import axios from "axios";

const RefreshButton = () => {
  const postRefresh = async () => {
    try {
      axios.post(import.meta.env.VITE_BACKEND_HOST + "/api/v1/auth/refresh/browser", null, {
        withCredentials: true,
      });
    } catch (err) {
      console.log(err);
    }
  };

  return (
    <>
      <Button onClick={postRefresh}>Refresh JWT</Button>
    </>
  );
};

export default RefreshButton;
