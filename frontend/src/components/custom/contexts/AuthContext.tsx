import React, { createContext, useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router";
import axiosInstance, { setAuthStatusErrorHandler } from "@/util/AxiosResponseInterceptor";
import axios from "axios";
import { delay } from "@/util/DelayFunction";
import { toast } from "sonner";

type User = {
  name: string;
  email: string;
  bio: string;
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
  authStatus: 'pending' | 'authenticated' | 'unauthenticated';
  authError: ApiError | null;
  clearAuthError: () => void;
  login: (userLoginData: UserLoginData) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextProps>({
  user: null,
  authStatus: 'pending',
  authError: null,
  clearAuthError: () => { },
  login: () => { },
  logout: () => { },
});

export const useAuth = () => {
  return useContext(AuthContext);
};

const AuthContextProvider = ({ children }: { children: React.ReactNode }) => {
  const [authStatus, setAuthStatus] = useState<'pending' | 'authenticated' | 'unauthenticated'>('pending')
  const [user, setUser] = useState<User | null>(null);
  const [authError, setAuthError] = useState<ApiError | null>(null);
  const navigate = useNavigate();

  useEffect(() => {

    const checkUser = async () => {
      try {
        const { data } = await axios.get("/api/v1/user", { withCredentials: true });

        if (data) {
          setUser(data.user);
          setAuthStatus('authenticated');
        }
      } catch (error) {
        setAuthStatus('unauthenticated');
        if (axios.isAxiosError<ApiError>(error)) {
          if (error.code === "ERR_BAD_RESPONSE") { // If connection to backend fails
            toast.error("Connection to backend not available", { position: "top-center", duration: 5000 })
          }
        }
        else console.log("Unknown error: " + error);
      }
    };


checkUser();
setAuthStatusErrorHandler(() => { setAuthStatus('unauthenticated') });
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
      setAuthStatus('authenticated');
      navigate("/profile");
      await delay(1); // Delay for smoother ui flow (see logout delay comment)
      setAuthError(null);
    }

  } catch (error) {
    setAuthStatus('unauthenticated');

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
  setAuthStatus("unauthenticated");
  setUser(null);
};

return (
  <AuthContext.Provider value={{ user, authStatus, authError, clearAuthError, login, logout }}>
    {children}
  </AuthContext.Provider>
);
};

export default AuthContextProvider;