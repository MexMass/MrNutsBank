"use client";

import { useEffect, useState } from "react";

import { EyeIcon, EyeOffIcon } from "lucide-react";

import { Button as AButton } from "@/components/animate-ui/components/buttons/button";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

import { useAuth } from "./contexts/AuthContext";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "../ui/card";
import Logo from "./Logo";
import { Separator } from "../ui/separator";
import ClipLoader from "react-spinners/ClipLoader";
import { useNavigate } from "react-router";
import { Field } from "../ui/field";

type LoginFormProps = {
  showConfirmEmailForm: (email: string) => void;
};

const LoginForm = ({ showConfirmEmailForm }: LoginFormProps) => {
  const [isVisible, setIsVisible] = useState(false);
  const [requestStatus, setRequestStatus] = useState<'not started' | 'pending'>('not started');
  const navigate = useNavigate();

  const [loginDto, setLoginDto] = useState({
    email: "",
    password: "",
  });

  const loginRenderSwitch = (param: string) => {
    switch (param) {
      case 'not started':
        return 'Sign in';
      case 'pending':
        return <ClipLoader size={15} color="white" />;
    }
  }

  const auth = useAuth();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setRequestStatus("pending");
    await auth.login(loginDto);
    setRequestStatus("not started");
  };

  const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (auth.authError !== null) {
      auth.clearAuthError();
    }
    setLoginDto({ ...loginDto, [e.target.name]: e.target.value });
  };

  useEffect(() => {
    if (auth.authError?.error === "User is disabled") {
      showConfirmEmailForm(loginDto.email);
      auth.clearAuthError();
    }
  }, [auth.authError]);

  return (
    <div className="relative flex h-auto min-h-screen items-center justify-center overflow-x-hidden px-4 py-10 sm:px-6 lg:px-8">
      <Card className="z-1 w-full border-none shadow-md sm:max-w-lg">
        <CardHeader className="gap-6">
          <Logo className="gap-3" />

          <div>
            <CardTitle className="mb-1.5 text-2xl">
              Sign in to Mr Nuts Bank
            </CardTitle>
            <CardDescription className="text-base">
              We help you stash it away.
            </CardDescription>
          </div>
        </CardHeader>


        <CardContent>
          {/* Login Form */}
          <div className="space-y-4">

            <form className="space-y-4" onSubmit={handleSubmit}>
              {/* Email */}
              <Field data-invalid={auth.authError !== null}>
                <div className="space-y-1">
                  <Label htmlFor="userEmail" className="leading-5">
                    Email address
                  </Label>
                  <Input
                    required
                    type="email"
                    name="email"
                    placeholder="Enter your email address"
                    onChange={handleInput}
                    value={loginDto.email}
                  />
                </div>
              </Field>

              {/* Password */}
              <Field data-invalid={auth.authError !== null}>
                <div className="w-full space-y-1">
                  <Label htmlFor="password" className="leading-5">
                    Password
                  </Label>
                  <div className="relative">
                    <Input
                      required
                      type={isVisible ? "text" : "password"}
                      name="password"
                      placeholder="••••••••••••••••"
                      onChange={handleInput}
                      value={loginDto.password}
                      className="pr-9"
                    />
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      onClick={() => setIsVisible((prevState) => !prevState)}
                      className="text-muted-foreground focus-visible:ring-ring/50 absolute inset-y-0 right-0 rounded-l-none hover:bg-transparent"
                    >
                      {isVisible ? <EyeOffIcon /> : <EyeIcon />}
                      <span className="sr-only">
                        {isVisible ? "Hide password" : "Show password"}
                      </span>
                    </Button>
                  </div>
                </div>
              </Field>

              {auth.authError !== null && auth.authError.error !== "User is disabled" ?
                <p className="text-red-600 text-left text-sm leading-none">{auth.authError?.error}</p>
                : <></>}

              {/* Forgot Password */}
              <div className="flex items-center justify-end gap-y-2">
                <Button type="button" variant={"link"} className="cursor-pointer text-base" onClick={() => {navigate("/forgotPassword"); auth.clearAuthError()}}>
                  Forgot Password?
                </Button>
              </div>

              <AButton className="w-full disabled:opacity-100" type="submit" disabled={requestStatus === 'pending'}>
                {loginRenderSwitch(requestStatus)}
              </AButton>
            </form>
            <p className="text-muted-foreground text-center">
              New on our platform?
              <Button type="button" variant={"link"} className="cursor-pointer text-base px-1" onClick={() => {navigate("/signup"); auth.clearAuthError()}}>
                Create an account
              </Button>
            </p>

            <div className="flex items-center gap-4">
              <Separator className="flex-1" />
              <p>or</p>
              <Separator className="flex-1" />
            </div>

            <Button variant="ghost" className="w-full" asChild>
              <a href={"/api/oauth2/authorization/google"}>
                Sign in with google
              </a>
            </Button>
            <Button variant="ghost" className="w-full" asChild>
              <a href={"/api/oauth2/authorization/github"}>
                Sign in with github
              </a>
            </Button>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};

export default LoginForm;