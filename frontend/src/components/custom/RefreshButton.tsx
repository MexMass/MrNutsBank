import axiosInstance from "@/util/AxiosResponseInterceptor";
import { Button } from "../ui/button";

const RefreshButton = () => {
  const postRefresh = async () => {
    try {
      axiosInstance.post("/api/v1/auth/refresh");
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
