import LoginForm from "../components/custom/LoginForm";
import VerifyEmailCodeForm from "@/components/custom/VerifyEmailCodeForm";
import { useState } from "react";

const LoginPage = () => {
  const [showConfirmEmailForm, setShowConfirmEmailForm] = useState(false);
  const [verifyEmail, setVerifyEmail] = useState<string>("");

  return (
    <>
      {showConfirmEmailForm ?
        <VerifyEmailCodeForm email={verifyEmail} goBack={() => { setShowConfirmEmailForm(false) }} />
        : <LoginForm showConfirmEmailForm={(email: string) => { setShowConfirmEmailForm(true); setVerifyEmail(email) }} />}
    </>
  );
};

export default LoginPage;
