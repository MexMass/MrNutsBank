
import React from "react";
import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "./contexts/AuthContext";
import { ClipLoader } from "react-spinners";

const ProtectedRoute: React.FC<{
  children?: React.ReactNode;
}> = ({ children }) => {
  const auth = useAuth();

  // check the request status
  if (auth.requestStatus === "pending") {
    return <ClipLoader />
  }
  
  if (auth.requestStatus === 'error') {
    return <Navigate to='/login' />;
  }

  return children ? children : <Outlet />;
};

export default ProtectedRoute;