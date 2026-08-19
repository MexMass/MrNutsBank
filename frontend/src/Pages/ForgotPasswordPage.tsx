import { Button } from "@/components/animate-ui/components/buttons/button";
import {
    Card,
    CardContent,
    CardDescription,
    CardHeader,
    CardTitle,
} from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { useRef, useState } from "react";
import { Label } from "@/components/ui/label";
import { useNavigate } from "react-router";
import { Field, FieldLabel } from "@/components/ui/field";
import { InputOTP, InputOTPGroup, InputOTPSlot } from "@/components/ui/input-otp";
import axiosInstance from "@/util/AxiosResponseInterceptor";
import { Check, InfoIcon, RefreshCwIcon } from "lucide-react";
import ClipLoader from "react-spinners/ClipLoader";
import { delay } from "@/util/DelayFunction";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import axios from "axios";
import Logo from "../components/custom/Logo";

type ApiError = {
    timestamp: string;
    status: string;
    error: string;
}

type PasswordResetDto = {
    email: string,
    password: string,
    code: string;
}

type PasswordFields = {
    password: string,
    confirmPassword: string,
}

const ForgotPasswordPage = () => {
    const [showPasswordReset, setShowPasswordReset] = useState<boolean>(false);
    const [showOtp, setShowOtp] = useState<boolean>(false);
    const [apiError, setApiError] = useState<ApiError | null>(null);
    const [submitStatus, setSubmitStatus] = useState<'not started' | 'pending'>('not started');
    const [sendCodeStatus, setSendCodeStatus] = useState<'not started' | 'pending'>('not started');
    const [submitOtpStatus, setSubmitOtpStatus] = useState<'not started' | 'pending'>('not started');
    const [resendCodeStatus, setResendCodeStatus] = useState<'not started' | 'pending' | 'complete'>('not started');
    const [resendCodeCounter, setResendCodeCounter] = useState(0);
    const [passwordsMatch, setPasswordsMatch] = useState(true);
    const emailRef = useRef<HTMLInputElement>(null);
    const confirmPasswordRef = useRef<HTMLInputElement>(null);
    const navigate = useNavigate();

    const [passwordFields, setPasswordFields] = useState<PasswordFields>({
        password: '',
        confirmPassword: ''
    });

    const [passwordResetDto, setPasswordResetDto] = useState<PasswordResetDto>({
        email: '',
        password: '',
        code: ''
    });

    const resendCodeRenderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return <RefreshCwIcon />;
            case 'pending':
                return <ClipLoader size={15} />;
            case 'complete':
                return <Check size={20} />;
        }
    }

    const sendCodeRenderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return "Send code";
            case 'pending':
                return <ClipLoader size={15} color="white" />;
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

    const goBack = () => {
        setShowPasswordReset(false);
        setShowOtp(false);
        setApiError(null);
        setPasswordsMatch(true);
        setPasswordFields({ password: '', confirmPassword: '' });
        setPasswordResetDto({ email: '', password: '', code: '' });

    }

    const handleEmailSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        await sendCode(false);
        setShowOtp(true)
    }

    const handleOtpSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            setSubmitOtpStatus("pending")
            await delay(100);
            await axiosInstance.post("/api/v1/auth/register/check/forgotPassword", { email: passwordResetDto.email, code: passwordResetDto.code })
            setShowOtp(false)
            setShowPasswordReset(true);
            setResendCodeCounter(0);
            setSubmitOtpStatus("not started")
        } catch (error) {
            setSubmitOtpStatus("not started")
            if (axios.isAxiosError<ApiError>(error) && error.response) {
                setApiError(error.response.data);
            }
        }
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            setSubmitStatus("pending");
            setApiError(null);
            await axiosInstance.post("/api/v1/auth/register/resetPassword", passwordResetDto);
            setSubmitStatus("not started");
            navigate('/login');
            // toast.pushMessage(success, "Password has been changed successfully"); IMPLEMENT THIS
        } catch (error) {
            if (axios.isAxiosError<ApiError>(error) && error.response) {
                console.log(error.response.data)
                await delay(500);
                setSubmitStatus("not started");
                setApiError(error.response.data);
            }

        }
    }

    const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.name !== 'confirmPassword')
            setPasswordResetDto({ ...passwordResetDto, [e.target.name]: e.target.value });

        if (apiError)
            setApiError(null)

        // Password matches logic
        const updatedPasswordFields = ({ ...passwordFields, [e.target.name]: e.target.value })
        setPasswordFields(updatedPasswordFields);
        const updatedPasswordsMatch = updatedPasswordFields.password === updatedPasswordFields.confirmPassword;
        setPasswordsMatch(updatedPasswordsMatch);
        if (!updatedPasswordsMatch)
            confirmPasswordRef.current?.setCustomValidity("Passwords don't match!")
        else confirmPasswordRef.current?.setCustomValidity('')
    };

    const sendCode = async (resend: boolean) => {
        if (resend) {
            setResendCodeCounter(resendCodeCounter + 1);
            setResendCodeStatus("pending");
            await axiosInstance.post("/api/v1/auth/register/forgotPassword", { email: passwordResetDto.email })
            setResendCodeStatus("complete");

            setPasswordFields({ password: '', confirmPassword: '' })
            setPasswordResetDto(prev => ({ ...prev, code: '' }))
            setPasswordsMatch(true);

            setApiError(null);
            await delay(2500);
            setResendCodeStatus("not started");
        } else {
            setSendCodeStatus("pending");
            await delay(100);
            await axiosInstance.post("/api/v1/auth/register/forgotPassword", { email: passwordResetDto.email })
            setSendCodeStatus("not started");
        }
    };

    return (
        <div className="relative flex h-auto min-h-screen items-center justify-center overflow-x-hidden px-4 py-10 sm:px-6 lg:px-8">
            <Card className="z-1 w-full border-none shadow-md sm:max-w-lg">
                <CardHeader className="gap-6">
                    <Logo className="gap-3" />
                    <div>
                        <CardTitle className="mb-1.5 text-xl">
                            Reset password
                        </CardTitle>
                        {!showOtp && !showPasswordReset &&
                            <CardDescription>
                                Please enter your email. You will receive a code to set a new password.
                            </CardDescription>}
                        {showOtp &&
                            <>
                                <CardDescription>
                                    Enter the password reset code we sent to your email address:{" "}
                                    <span className="font-medium">
                                        {passwordResetDto.email}
                                    </span>
                                </CardDescription>

                                {resendCodeCounter > 1 &&
                                    <Alert className="text-left">
                                        <InfoIcon />
                                        <AlertTitle>Hold on</AlertTitle>
                                        <AlertDescription>
                                            Accounts which dont have a verified email won't be sent a code.
                                        </AlertDescription>
                                    </Alert>}
                            </>}
                        {showPasswordReset &&
                            <CardDescription>
                                Create and confirm a new password for the account.
                            </CardDescription>}
                    </div>
                </CardHeader>

                {!showOtp && !showPasswordReset &&
                    <CardContent>
                        <form onSubmit={handleEmailSubmit} className="contents">
                            <div className="space-y-4">
                                <div className="space-y-1">
                                    <Label htmlFor="userEmail" className="leading-5">
                                        Email
                                    </Label>
                                    <Input
                                        required
                                        ref={emailRef}
                                        type="email"
                                        name="email"
                                        minLength={12}
                                        maxLength={254}
                                        placeholder="Enter your email"
                                        onChange={handleInput}
                                    />
                                </div>

                                <div className="flex flex-row justify-center">
                                    <Button type="button" variant="link" onClick={() => navigate('/login')}>
                                        Back
                                    </Button>

                                    <Button className="w-42 ml-6" type="submit">
                                        {sendCodeRenderSwitch(sendCodeStatus)}
                                    </Button>
                                </div>
                            </div>
                        </form>
                    </CardContent>}

                {showOtp &&
                    <CardContent>
                        <form onSubmit={handleOtpSubmit} className="contents">
                            <Field>
                                <div className="flex items-center justify-between">
                                    <FieldLabel htmlFor="otp-verification">
                                        Code
                                    </FieldLabel>

                                    <Button variant="outline" type="button" disabled={resendCodeStatus === 'pending' || resendCodeStatus === 'complete'} className="disabled:opacity-100 px-3" onClick={() => sendCode(true)}>
                                        {resendCodeRenderSwitch(resendCodeStatus)}
                                        Resend Code
                                    </Button>
                                </div>

                                <div className="flex justify-center">
                                    <InputOTP maxLength={6} minLength={6} id="otp-verification" type="text" name="code" value={passwordResetDto.code} onChange={(value) => handleInput({target: {name: 'code', value: value}} as React.ChangeEvent<HTMLInputElement>)} required className=" items-center justify-center">
                                        <InputOTPGroup className="*:data-[slot=input-otp-slot]:h-12 *:data-[slot=input-otp-slot]:w-11 *:data-[slot=input-otp-slot]:text-xl">
                                            <InputOTPSlot index={0} aria-invalid={apiError !== null} />
                                            <InputOTPSlot index={2} aria-invalid={apiError !== null} />
                                            <InputOTPSlot index={1} aria-invalid={apiError !== null} />
                                            <InputOTPSlot index={3} aria-invalid={apiError !== null} />
                                            <InputOTPSlot index={4} aria-invalid={apiError !== null} />
                                            <InputOTPSlot index={5} aria-invalid={apiError !== null} />
                                        </InputOTPGroup>
                                    </InputOTP>
                                </div>

                                {apiError !== null && apiError.error === 'Email code is invalid' ?
                                    <p className="text-red-600 text-center text-sm leading-none">{apiError?.error}</p>
                                    : <></>}

                                {/* Password */}
                                <div className="w-full space-y-1">
                                    <Label htmlFor="password" className="leading-5">
                                        New Password
                                    </Label>
                                    <div className="relative">
                                        <Input
                                            required
                                            type={"password"}
                                            name="password"
                                            minLength={8}
                                            maxLength={36}
                                            placeholder="••••••••••••"
                                            onChange={handleInput}
                                            value={passwordFields.password}
                                            className="pr-9"
                                        />
                                    </div>
                                </div>
                                {/* Confirm Password */}
                                <div className="w-full space-y-1">
                                    <Label htmlFor="confirmPassword" className="leading-5">
                                        Confirm password
                                    </Label>
                                    <div className="relative">
                                        <Input
                                            required
                                            type={"password"}
                                            name="confirmPassword"
                                            ref={confirmPasswordRef}
                                            minLength={8}
                                            maxLength={36}
                                            placeholder="••••••••••••"
                                            onChange={handleInput}
                                            value={passwordFields.confirmPassword}
                                            className="pr-9"
                                        />
                                    </div>
                                </div>

                                {passwordsMatch || passwordFields.confirmPassword === '' ?
                                    <></>
                                    : <p className="text-red-600 text-left text-sm leading-none">Passwords don't match!</p>}

                                {apiError !== null && apiError.error !== 'Email code is invalid' ?
                                    <p className="text-red-600 text-center text-sm leading-none">{apiError?.error}</p>
                                    : <></>}

                                <div className="flex flex-row justify-center">
                                    <Button type="button" variant="link" onClick={goBack}>
                                        Back
                                    </Button>

                                    <Button className="w-42 ml-6" type="submit" >
                                        {submitRenderSwitch(submitStatus)}
                                    </Button>
                                </div>

                            </Field>
                        </form>
                    </CardContent>

                    : <CardContent>
                        <form onSubmit={handleEmailSubmit} className="contents">
                            <div className="space-y-4">
                                <div className="space-y-1">
                                    <Label htmlFor="userEmail" className="leading-5">
                                        Email
                                    </Label>
                                    <Input
                                        required
                                        ref={emailRef}
                                        type="email"
                                        name="email"
                                        minLength={12}
                                        maxLength={254}
                                        placeholder="Enter your email"
                                        onChange={handleInput}
                                    />
                                </div>

                                <div className="flex flex-row justify-center">
                                    <Button type="button" variant="link" onClick={() => navigate('/login')}>
                                        Back
                                    </Button>

                                    <Button className="w-42 ml-6" type="submit">
                                        {sendCodeRenderSwitch(sendCodeStatus)}
                                    </Button>
                                </div>
                            </div>
                        </form>
                    </CardContent>}
            </Card>
        </div>
    );
};
export default ForgotPasswordPage;
