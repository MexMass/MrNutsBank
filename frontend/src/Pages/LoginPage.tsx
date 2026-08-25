import { useAuth } from "@/components/custom/contexts/AuthContext";
import LoginForm from "../components/custom/LoginForm";
import VerifyEmailCodeForm from "@/components/custom/VerifyEmailCodeForm";
import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router";
import ClipLoader from "react-spinners/ClipLoader";

const LoginPage = () => {
  const location = useLocation();
  const { passedVerifyEmail } = location.state || {};
  const [showConfirmEmailForm, setShowConfirmEmailForm] = useState<boolean>(passedVerifyEmail);
  const [verifyEmail, setVerifyEmail] = useState<string>(passedVerifyEmail || "");
  const navigate = useNavigate();
  const auth = useAuth();


  useEffect(() => {
    if (auth.authStatus === 'authenticated')
      navigate('/profile');
  }, [auth.authStatus])

  // if verify email is passed from state then set it to null
  useEffect(() => {
    if (passedVerifyEmail) {
      navigate(location.pathname, {replace: true, state: null});
    }
  }, [])


  if (auth.authStatus === "pending" || auth.authStatus === 'authenticated') {
    return <ClipLoader />
  }

  return (
    <>
      {/* <HoleBackground className="absolute inset-0 flex items-center justify-center rounded-xl z-0"/> */}
      {showConfirmEmailForm
        ? <VerifyEmailCodeForm email={verifyEmail} goBack={() => { setShowConfirmEmailForm(false) }} />
        : <LoginForm showConfirmEmailForm={(email: string) => { setShowConfirmEmailForm(true); setVerifyEmail(email) }} />}
    </>
  );
};

export default LoginPage;
