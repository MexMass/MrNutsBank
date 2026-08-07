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
  authError: ApiError | null;
  login: (userLoginData: UserLoginData) => void;
  logout: () => void;
}

const delay = (ms: number) => new Promise(res => setTimeout(res, ms));

export const AuthContext = createContext<AuthContextProps>({
  user: null,
  requestStatus: 'pending',
  authError: null,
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
      try {
        const { data } = await axiosInstance.get("/api/v1/user");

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

      if (axios.isAxiosError<ApiError>(error) && error.response){
        console.log(error.response?.data.timestamp + " " + error.response?.data.error);
        setAuthError(error.response.data);
      }
      else console.log("Unknown error: " + error);
    }
  };

  const logout = async () => {
    try {
      await axiosInstance.post("/api/v1/auth/logout");
      navigate("/login");
      await delay(1); // If no delay then user get removed before navigation finished leading to missing user info in ui (weird ui)
      setUser(null);

    } catch (error) {
      if (axios.isAxiosError<ApiError>(error))
        console.log(error.response?.data.timestamp + " " + error.response?.data.error);
      else console.log("Unknown error: " + error);
    }
  };

  return (
    <AuthContext.Provider value={{ user, requestStatus, authError, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContextProvider;