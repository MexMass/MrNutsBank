import { createContext, useContext } from "react";

export type User = {
  id: string;
  name: string;
  password: string;
  email: string;
  bio: string;
  enabled: boolean;
  role: string;
};

export type UserContextType = {
  user: User | null;
  setUser: (u: User | null) => void;
};

export const UserContext = createContext<UserContextType | null>(null);

export function useUser() {
  const ctx = useContext(UserContext);
  if (!ctx) {
    throw new Error("useUser must be used within UserProvider");
  }
  return ctx;
}