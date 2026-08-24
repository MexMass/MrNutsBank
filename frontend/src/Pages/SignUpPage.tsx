import { Button as AButton } from "@/components/animate-ui/components/buttons/button";
import { useAuth } from "@/components/custom/contexts/AuthContext";
import Logo from "@/components/custom/Logo";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Field, FieldDescription, FieldError, FieldGroup, FieldLabel, FieldLegend, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import axiosInstance from "@/util/AxiosResponseInterceptor";
import { delay } from "@/util/DelayFunction";
import axios from "axios";
import { Check, CircleX, EyeIcon, EyeOffIcon, X } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router";
import ClipLoader from "react-spinners/ClipLoader";
import { toast } from "sonner";

type ApiError = {
    timestamp: string,
    status: string,
    error: string
}

type AvailableResponse = {
    timestamp: string,
    status: string,
    available: string
}

type SignUpDto = {
    name: string,
    email: string,
    password: string
}

const SignUpPage = () => {
    const [isVisible, setIsVisible] = useState(false);
    const [apiError, setApiError] = useState<ApiError | null>(null);
    const [submitStatus, setSubmitStatus] = useState<'not started' | 'pending'>('not started');
    const [nameCheckStatus, setNameCheckStatus] = useState<'not started' | 'pending' | 'available' | 'unavailable'>('not started');
    const [emailCheckStatus, setEmailCheckStatus] = useState<'not started' | 'pending' | 'available' | 'unavailable'>('not started');
    const nameRef = useRef<HTMLInputElement>(null);
    const emailRef = useRef<HTMLInputElement>(null);
    const navigate = useNavigate();
    const auth = useAuth();

    const availableRender = (param: string) => {
        switch (param) {
            case 'not started':
                return <></>;
            case 'pending':
                return <ClipLoader size={15} className="absolute inset-y-2 right-2" />;
            case 'available':
                return <Check size={20} className="absolute inset-y-2 right-2" />;
            case 'unavailable':
                return <X size={20} className="absolute inset-y-2 right-2" />;
        }
    }

    const submitRenderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return "Submit";
            case 'pending':
                return <ClipLoader size={15} color="white" />;
        }
    }

    const [signUpDto, setSignUpDto] = useState<SignUpDto>({
        name: "",
        email: "",
        password: ""
    });

    useEffect(() => {
        if (auth.authStatus === 'authenticated')
            navigate('/profile');
    }, [auth.authStatus])


    if (auth.authStatus === "pending" || auth.authStatus === 'authenticated') {
        return <ClipLoader />
    }

    const checkName = async () => {
        try {
            setNameCheckStatus('pending');
            await delay(100)
            const { data } = await axiosInstance.post("/api/v1/auth/register/available/name", { name: signUpDto.name })
            if (data.available) {
                setNameCheckStatus('available');
                nameRef.current?.setCustomValidity('')
            }
            else {
                setNameCheckStatus('unavailable');
                nameRef.current?.setCustomValidity('Name not available')
            }
        } catch (error) {
            setNameCheckStatus('unavailable');
            nameRef.current?.setCustomValidity('Name not available')
        }
    }

    const checkEmail = async () => {
        try {
            setEmailCheckStatus('pending');
            await delay(100)
            const { data } = await axiosInstance.post("/api/v1/auth/register/available/email", { email: signUpDto.email })
            if (data.available) {
                setEmailCheckStatus('available');
                emailRef.current?.setCustomValidity('')
            }

            else {
                setEmailCheckStatus('unavailable');
                emailRef.current?.setCustomValidity('Email not available')
            }
        } catch (error) {
            setEmailCheckStatus('unavailable');
            emailRef.current?.setCustomValidity('Email not available')
        }
    }

    const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
        setSignUpDto({ ...signUpDto, [e.target.name]: e.target.value });
        if (apiError)
            setApiError(null)
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            setSubmitStatus("pending");
            setApiError(null);
            await axiosInstance.post("/api/v1/auth/register", signUpDto);
            setSubmitStatus("not started");
            navigate('/login', { state: { passedVerifyEmail: signUpDto.email } });
            toast.success("Account created successfully", { position: "top-center", duration: 5000 })
        } catch (error) {
            if (axios.isAxiosError<ApiError>(error) && error.response) {
                console.log(error.response.data)
                await delay(500);
                setSubmitStatus("not started");
                setApiError(error.response.data);
            }

        }
    }

    return (
        <>
            <div className="relative flex h-auto min-h-screen items-center justify-center overflow-x-hidden px-4 py-10 sm:px-6 lg:px-8">
                <Card className="z-1 w-full border-none shadow-md sm:max-w-lg">
                    <CardHeader className="gap-6">
                        <Logo className="gap-3" />
                        <div>
                            <CardTitle className="mb-1.5 text-2xl">
                                Sign up
                            </CardTitle>
                            <CardDescription>
                                <p className="text-muted-foreground text-center">
                                    Please enter your information to create an account
                                </p>
                            </CardDescription>

                        </div>
                    </CardHeader>
                    <CardContent>
                        <div className="w-full max-w-md">
                            <form className="contents" onSubmit={handleSubmit}>
                                <FieldGroup>
                                    {/* Name */}
                                    <Field>
                                        <FieldLabel htmlFor="name">
                                            Name
                                        </FieldLabel>
                                        <div className="relative">
                                            <Input
                                                id="name"
                                                name="name"
                                                required
                                                minLength={3}
                                                maxLength={32}
                                                placeholder="John Pork"
                                                onChange={handleInput}
                                                onBlur={checkName}
                                                ref={nameRef}
                                            />
                                            {availableRender(nameCheckStatus)}
                                        </div>
                                    </Field>

                                    {/* Email */}
                                    <Field>
                                        <FieldLabel htmlFor="email">
                                            Email
                                        </FieldLabel>
                                        <div className="relative">
                                            <Input
                                                required
                                                type="email"
                                                name="email"
                                                minLength={12}
                                                maxLength={254}
                                                placeholder="Enter your email"
                                                onChange={handleInput}
                                                onBlur={checkEmail}
                                                ref={emailRef}
                                            />
                                            {availableRender(emailCheckStatus)}
                                        </div>
                                    </Field>

                                    {/* Password */}
                                    <Field>
                                        <FieldLabel htmlFor="password">
                                            Password
                                        </FieldLabel>
                                        <div className="relative">
                                            <Input
                                                required
                                                type={isVisible ? "text" : "password"}
                                                id="password"
                                                name="password"
                                                minLength={8}
                                                maxLength={36}
                                                placeholder="••••••••••••••••"
                                                onChange={handleInput}
                                                value={signUpDto.password}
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
                                    </Field>

                                    {apiError !== null &&
                                        <p className="text-red-600 text-center text-sm leading-none">{apiError?.error}</p>}

                                    <Field orientation="horizontal" className="flex flex-row justify-center">
                                        <Button type="button" variant="link" onClick={() => navigate('/login')}>
                                            Back
                                        </Button>

                                        <AButton className="w-42 ml-6" type="submit">
                                            {submitRenderSwitch(submitStatus)}
                                        </AButton>
                                    </Field>
                                </FieldGroup>
                            </form>
                        </div>
                    </CardContent>
                </Card>
            </div>
        </>
    );
};

export default SignUpPage;
