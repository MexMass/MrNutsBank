import React, { createContext, useContext, useEffect, useState } from "react";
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
  login: () => {},
  logout: () => {},
});

export const useAuth = () => {
  return useContext(AuthContext);
};

const AuthContextProvider = ({ children }: { children: React.ReactNode }) => {
    const [requestStatus, setRequestStatus] = useState<'pending' | 'complete' | 'error'>('pending')
    const [user, setUser] = useState<User | null>(null);
    
    useEffect(() => {

    const checkUser = async () => {
        try {
            const { data } = await axios.get(import.meta.env.VITE_BACKEND_HOST + "/api/v1/user", {
            withCredentials: true,
        });

        if(data) {
            setUser(data.user);
            setRequestStatus('complete');
        }
        } catch (error) {
        console.log(error);
        setRequestStatus('error');
        }
    };

    checkUser();
  }, []);

  const login = async (userLoginData: UserLoginData) => {
    try {
      await axios.post(import.meta.env.VITE_BACKEND_HOST + "/api/v1/auth/login/browser", userLoginData, {
        withCredentials: true,
      });

      const { data } = await axios.get(import.meta.env.VITE_BACKEND_HOST + "/api/v1/user", {
        withCredentials: true,
      });

        if(data) {
          setUser(data.user);
        }

  } catch (error) {
  setRequestStatus('error');
  if (axios.isAxiosError<ApiError>(error)) {
    console.log(error.response?.data);
  } else {
    console.log("Unknown error: " + error);
  }
}
  };

  const logout = async () => {
    try {
      await axios.post("http://" + import.meta.env.VITE_BACKEND_HOST + "/api/v1/auth/logout");
      setUser(null);
    } catch (error) {
      console.log(error);
    }
  };

  return (
    <AuthContext.Provider value={{ user, requestStatus, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContextProvider;