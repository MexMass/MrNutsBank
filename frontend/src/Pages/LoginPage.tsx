import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";

import Logo from "../components/custom/Logo";
import AuthBackgroundShape from "@/assets/svg/auth-background-shape";
import LoginForm from "../components/custom/LoginForm";

const LoginPage = () => {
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
            <LoginForm />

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
              <a href={`${import.meta.env.VITE_BACKEND_HOST}/api/oauth2/authorization/google`}>
                Sign in with google
              </a>
            </Button>
            <Button variant="ghost" className="w-full" asChild>
              <a href={`${import.meta.env.VITE_BACKEND_HOST}/api/oauth2/authorization/github`}>
                Sign in with github
              </a>
            </Button>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};

export default LoginPage;
