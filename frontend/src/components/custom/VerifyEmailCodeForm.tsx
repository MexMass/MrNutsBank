import { Button } from "@/components/animate-ui/components/buttons/button";
import {
    Card,
    CardContent,
    CardDescription,
    CardFooter,
    CardHeader,
    CardTitle,
} from "@/components/ui/card";

import Logo from "./Logo";
import { useState } from "react";
import axiosInstance from "@/util/AxiosResponseInterceptor";
import axios from "axios";
import ClipLoader from "react-spinners/ClipLoader";
import { Check, RefreshCwIcon } from "lucide-react";
import {
    Field,
    FieldLabel,
} from "@/components/ui/field"
import {
    InputOTP,
    InputOTPGroup,
    InputOTPSlot,
} from "@/components/ui/input-otp"
import { delay } from "@/util/DelayFunction";
import { toast } from "sonner";

type ApiError = {
    timestamp: string;
    status: string;
    error: string;
}

type VerifyEmailCodeFormProps = {
    email: string;
    goBack: () => void;
};

const VerifyEmailCodeForm = ({ email, goBack }: VerifyEmailCodeFormProps) => {
    const [resendRequestStatus, setResendRequestStatus] = useState<'not started' | 'pending' | 'complete'>('not started');
    const [sendVerifyStatus, setSendVerifyStatus] = useState<'not started' | 'pending'>('not started');
    const [apiError, setApiError] = useState<ApiError | null>(null);

    const resendRenderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return <RefreshCwIcon />;
            case 'pending':
                return <ClipLoader size={15} />;
            case 'complete':
                return <Check size={20} />;
        }
    }

    const verifyRenderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return "Verify";
            case 'pending':
                return <ClipLoader size={15} color="white" />;
        }
    }

    const [verifyEmailDto, setVerifyEmailDto] = useState({
        email: email,
        code: "",
    });

    const resendVerify = async () => {
        setResendRequestStatus("pending");
        await axiosInstance.post("/api/v1/auth/register/resendVerify", { email })
        setApiError(null);
        setVerifyEmailDto(prev => ({ ...prev, code: "" }));
        setResendRequestStatus("complete");
        await delay(2500);
        setResendRequestStatus("not started");
    };

    const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
        setVerifyEmailDto({ ...verifyEmailDto, [e.target.name]: e.target.value });

        if (apiError)
            setApiError(null)
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            setSendVerifyStatus("pending");
            setApiError(null);
            await axiosInstance.post("/api/v1/auth/register/verify", verifyEmailDto);
            setSendVerifyStatus("not started");
            goBack();
            toast.success("Email has been verified", { position: "top-center", duration: 5000 })
        } catch (error) {
            if (axios.isAxiosError<ApiError>(error) && error.response) {
                await delay(500);
                setSendVerifyStatus("not started");
                console.log(error.response?.data.timestamp + " " + error.response?.data.error);
                setApiError(error.response.data);
            }

        }
    };

    return (
        <div className="relative flex h-auto min-h-screen items-center justify-center overflow-x-hidden px-4 py-10 sm:px-6 lg:px-8">
            <form onSubmit={handleSubmit} className="contents">
                <Card className="z-1 w-full border-none shadow-md sm:max-w-lg">
                    <CardHeader className="gap-6">
                        <Logo className="gap-3" />
                        <div>
                            <CardTitle className="mb-1.5 text-xl">
                                Verify your login
                            </CardTitle>

                            <CardDescription>
                                Enter the verification code we sent to your email address:{" "}
                                <span className="font-medium">{email}</span>.
                            </CardDescription>
                        </div>
                    </CardHeader>
                    <CardContent>
                        <Field>
                            <div className="flex items-center justify-between">
                                <FieldLabel htmlFor="otp-verification">
                                    Verification code
                                </FieldLabel>

                                <Button variant="outline" type="button" disabled={resendRequestStatus === 'pending' || resendRequestStatus === 'complete'} className="disabled:opacity-100 px-3" onClick={resendVerify}>
                                    {resendRenderSwitch(resendRequestStatus)}
                                    Resend Code
                                </Button>
                            </div>

                            <div className="flex justify-center">
                                <InputOTP maxLength={6} minLength={6} id="otp-verification" type="text" name="code" value={verifyEmailDto.code} onChange={(value) => handleInput({target: {name: "code", value: value}} as React.ChangeEvent<HTMLInputElement>)} required className=" items-center justify-center">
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

                            {apiError !== null ?
                                <p className="text-red-600 text-center text-sm leading-none">{apiError?.error}</p>
                                : <></>}

                        </Field>
                    </CardContent>
                    <CardFooter>
                        <Field className="items-center">
                            <Button type="submit" className="w-full disabled:opacity-100" disabled={sendVerifyStatus === 'pending'}>
                                {verifyRenderSwitch(sendVerifyStatus)}
                            </Button>
                            <Button type="button" variant="link" className="text-sm text-muted-foreground p-0 h-6 w-30!" onClick={goBack}>
                                Back to login
                            </Button>
                        </Field>
                    </CardFooter>
                </Card>
            </form>
        </div >
    );
};

export default VerifyEmailCodeForm;
