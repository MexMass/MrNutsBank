import React, { createContext, useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router";
import axiosInstance, { setAuthStatusErrorHandler } from "@/util/AxiosResponseInterceptor";
import axios from "axios";
import { delay } from "@/util/DelayFunction";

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
  authError: ApiError | null;
  clearAuthError: () => void;
  login: (userLoginData: UserLoginData) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextProps>({
  user: null,
  requestStatus: 'pending',
  authError: null,
  clearAuthError: () => { },
  login: () => { },
  logout: () => { },
});

export const useAuth = () => {
  return useContext(AuthContext);
};

const AuthContextProvider = ({ children }: { children: React.ReactNode }) => {
  const [requestStatus, setRequestStatus] = useState<'pending' | 'complete' | 'error'>('pending')
  const [user, setUser] = useState<User | null>(null);
  const [authError, setAuthError] = useState<ApiError | null>(null);
  const navigate = useNavigate();

  useEffect(() => {

    const checkUser = async () => {
      const { data } = await axiosInstance.get("/api/v1/user");

      if (data) {
        setUser(data.user);
        setRequestStatus('complete');
      }
    };

    checkUser();
    setAuthStatusErrorHandler(() => { setRequestStatus("error") });
  }, []);

  const clearAuthError = () => {
    setAuthError(null);
  }

  const login = async (userLoginData: UserLoginData) => {
    try {
      await axiosInstance.post("/api/v1/auth/login", userLoginData);

      const { data } = await axiosInstance.get("/api/v1/user");

      if (data) {
        setUser(data.user);
        setRequestStatus('complete');
        navigate("/profile");
        await delay(1); // Delay for smoother ui flow (see logout delay comment)
        setAuthError(null);
      }

    } catch (error) {
      setRequestStatus('error');
      
      if (axios.isAxiosError<ApiError>(error) && error.response) {
        console.log(error.response?.data.timestamp + " " + error.response?.data.error);
        setAuthError(error.response.data);
      }
      else console.log("Unknown error: " + error);
    }
  };

  const logout = async () => {
    navigate("/login");
    await axiosInstance.post("/api/v1/auth/logout");
    setRequestStatus("pending");
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, requestStatus, authError, clearAuthError, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContextProvider;