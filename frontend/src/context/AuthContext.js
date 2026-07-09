import React, { createContext, useContext, useState } from "react";
import { login as loginApi, register as registerApi } from "../api/authApi";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem("dineontime_user");
    return stored ? JSON.parse(stored) : null;
  });

  const persist = (authResponse) => {
    localStorage.setItem("dineontime_token", authResponse.token);
    const userInfo = {
      userId: authResponse.userId,
      name: authResponse.name,
      email: authResponse.email,
      role: authResponse.role,
    };
    localStorage.setItem("dineontime_user", JSON.stringify(userInfo));
    setUser(userInfo);
    return userInfo;
  };

  const login = async (email, password) => {
    const { data } = await loginApi({ email, password });
    return persist(data);
  };

  const register = async (payload) => {
    const { data } = await registerApi(payload);
    return persist(data);
  };

  const logout = () => {
    localStorage.removeItem("dineontime_token");
    localStorage.removeItem("dineontime_user");
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
