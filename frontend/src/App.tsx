import "./App.css";
import { BrowserRouter, Routes, Route } from "react-router";
import { useEffect } from "react";
import LoginPage from "./Pages/LoginPage";
import ProfilePage from "./Pages/ProfilePage";
import ProtectedRoute from "./components/custom/ProtectedRoute";
import HomePage from "./Pages/HomePage";
import AuthContextProvider from "./components/custom/contexts/AuthContext";

function App() {
  useEffect(() => {

  }, []);

  return (
    <>
      <BrowserRouter>
        <AuthContextProvider>
              <Routes>
                <Route path="/" element={<HomePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route element={<ProtectedRoute />}>
                  <Route path="/profile" element={<ProfilePage />} />
                </Route>
              </Routes>
        </AuthContextProvider>
      </BrowserRouter>
    </>
  );
}

export default App;
