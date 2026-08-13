import { HoleBackground } from "@/components/animate-ui/components/backgrounds/hole";
import LoginForm from "../components/custom/LoginForm";
import VerifyEmailCodeForm from "@/components/custom/VerifyEmailCodeForm";
import { useState } from "react";

const LoginPage = () => {
  const [showConfirmEmailForm, setShowConfirmEmailForm] = useState(false);
  const [verifyEmail, setVerifyEmail] = useState<string>("");

  return (
    <>
     <HoleBackground className="absolute inset-0 flex items-center justify-center rounded-xl z-0"/>
      {showConfirmEmailForm 
      ? <VerifyEmailCodeForm email={verifyEmail} goBack={() => {setShowConfirmEmailForm(false)}} />
      : <LoginForm showConfirmEmailForm={(email: string) => {setShowConfirmEmailForm(true); setVerifyEmail(email)}} />}
    </>
  );
};

export default LoginPage;
