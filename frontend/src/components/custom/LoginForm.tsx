"use client";

import { useEffect, useState } from "react";

import { EyeIcon, EyeOffIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

import { useAuth } from "./contexts/AuthContext";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "../ui/card";
import Logo from "./Logo";
import { Separator } from "../ui/separator";
import AuthBackgroundShape from "@/assets/svg/auth-background-shape";

type LoginFormProps = {
  showConfirmEmailForm: (email: string) => void;
};

const LoginForm = ({ showConfirmEmailForm }: LoginFormProps) => {
  const [isVisible, setIsVisible] = useState(false);

  const [loginDto, setLoginDto] = useState({
    email: "",
    password: "",
  });

  const auth = useAuth();

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    auth.login(loginDto);
  };

  const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    setLoginDto({ ...loginDto, [e.target.name]: e.target.value });
  };

  useEffect(() => {
    if(auth.authError?.error === "User is disabled")
      showConfirmEmailForm(loginDto.email);
      auth.clearAuthError();
  }, [auth.authError]);

  return (
    <div className="relative flex h-auto min-h-screen items-center justify-center overflow-x-hidden px-4 py-10 sm:px-6 lg:px-8">
      <div className="absolute">
        <AuthBackgroundShape />
      </div>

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

              {/* Password */}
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

              {auth.authError !== null && auth.authError.error !== "User is disabled" ?
                <p className="text-red-600 text-left text-sm leading-none">{auth.authError?.error}</p>
                : <></>}

              {/* Remember Me and Forgot Password */}
              <div className="flex items-center justify-between gap-y-2">
                <div className="flex items-center gap-3">
                  <Checkbox id="rememberMe" className="size-6" />
                  <Label htmlFor="rememberMe" className="text-muted-foreground">
                    {" "}
                    Remember Me
                  </Label>
                </div>

                <a href="#" className="hover:underline">
                  Forgot Password?
                </a>
              </div>

              <Button className="w-full" type="submit">
                Sign in
              </Button>
            </form>
            <p className="text-muted-foreground text-center">
              New on our platform?{" "}
              <a href="#" className="text-card-foreground hover:underline">
                Create an account
              </a>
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