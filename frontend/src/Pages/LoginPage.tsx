import { useAuth } from "@/components/custom/contexts/AuthContext";
import LoginForm from "../components/custom/LoginForm";
import VerifyEmailCodeForm from "@/components/custom/VerifyEmailCodeForm";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import ClipLoader from "react-spinners/ClipLoader";

const LoginPage = () => {
  const [showConfirmEmailForm, setShowConfirmEmailForm] = useState(false);
  const [verifyEmail, setVerifyEmail] = useState<string>("");
  const navigate = useNavigate();
  const auth = useAuth();

  useEffect(() => {
    if (auth.requestStatus === 'complete')
      navigate('/profile');
  }, [auth.requestStatus])


  if (auth.requestStatus === "pending" || auth.requestStatus === 'complete') {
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
