"use client";

import { useState } from "react";

import { EyeIcon, EyeOffIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

import { useAuth } from "./contexts/AuthContext";
import { Navigate } from "react-router-dom";

const LoginForm = () => {
  const [isVisible, setIsVisible] = useState(false);

  const [loginDto, setLoginDto] = useState({
    email: "",
    password: "",
  });

  const auth = useAuth();

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    try{
      auth.login(loginDto);
      return <Navigate to='/profile' />;
    } catch (error) {
      console.log(error)
    }

  };

  const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    setLoginDto({ ...loginDto, [e.target.name]: e.target.value });
  };

  return (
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

      {auth.authError !== null ?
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
  );
};

export default LoginForm;