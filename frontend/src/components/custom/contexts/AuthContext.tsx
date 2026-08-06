import React, { createContext, useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router";
import axiosInstance, { setLogoutHandler } from "@/util/AxiosResponseInterceptor";
import axios from "axios";

type User = {
  id: string;
  name: string;
  password: string;
  email: string;
  bio: string;
  enabled: boolean;
  role: string;
}

type UserLoginData = {
  email: string;
  password: string;
}

type ApiError = {
  timestamp: string;
  status: string;
  error: string;
}

type AuthContextProps = {
  user: User | null;
  requestStatus: 'pending' | 'complete' | 'error';
  login: (userLoginData: UserLoginData) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextProps>({
  user: null,
  requestStatus: 'pending',
  login: () => { },
  logout: () => { },
});

export const useAuth = () => {
  return useContext(AuthContext);
};

const AuthContextProvider = ({ children }: { children: React.ReactNode }) => {
  const [requestStatus, setRequestStatus] = useState<'pending' | 'complete' | 'error'>('pending')
  const [user, setUser] = useState<User | null>(null);
  const navigate = useNavigate();

  useEffect(() => {

    const checkUser = async () => {
      try {
        const { data } = await axiosInstance.get("/api/v1/user", {
          withCredentials: true,
        });

        if (data) {
          setUser(data.user);
          setRequestStatus('complete');
        }
      } catch (error) {
        setRequestStatus('error');
        if (axios.isAxiosError<ApiError>(error))
          console.log(error.response?.data.timestamp + " " + error.response?.data.error);
        else console.log("Unknown error: " + error);
      }
    };

    checkUser();
    setLogoutHandler(logout);
  }, []);

  const login = async (userLoginData: UserLoginData) => {
    try {
      await axiosInstance.post("/api/v1/auth/login/browser", userLoginData);

      const { data } = await axiosInstance.get("/api/v1/user");

      if (data) {
        setUser(data.user);
        setRequestStatus('complete');
        navigate("/profile");
      }

    } catch (error) {
      setRequestStatus('error');

      if (axios.isAxiosError<ApiError>(error))
        console.log(error.response?.data.timestamp + " " + error.response?.data.error);
      else console.log("Unknown error: " + error);
    }
  };

  const logout = async () => {
    try {
      await axiosInstance.post("/api/v1/auth/logout/browser");
      navigate("/login");
      setUser(null);

    } catch (error) {
      if (axios.isAxiosError<ApiError>(error))
        console.log(error.response?.data.timestamp + " " + error.response?.data.error);
      else console.log("Unknown error: " + error);
    }
  };

  return (
    <AuthContext.Provider value={{ user, requestStatus, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContextProvider;