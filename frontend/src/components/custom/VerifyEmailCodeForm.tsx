import { Button } from "@/components/ui/button";
import {
    Card,
    CardContent,
    CardDescription,
    CardHeader,
    CardTitle,
} from "@/components/ui/card";

import AuthBackgroundShape from "@/assets/svg/auth-background-shape";
import Logo from "./Logo";
import { Label } from "../ui/label";
import { Input } from "../ui/input";
import { useState } from "react";
import axiosInstance from "@/util/AxiosResponseInterceptor";
import axios from "axios";
import ClipLoader from "react-spinners/ClipLoader";
import { Check } from "lucide-react";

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
    const [resendRequestStatus, setResendRequestStatus] = useState<'not started' | 'pending' | 'complete'>('not started')
    const [apiError, setApiError] = useState<ApiError | null>(null);

    const renderSwitch = (param: string) => {
        switch (param) {
            case 'not started':
                return <></>;
            case 'pending':
                return <ClipLoader size={15} />;
            case 'complete':
                return <Check size={20} />;
            default:
                return <></>;
        }
    }

    const [verifyEmailDto, setVerifyEmailDto] = useState({
        email: email,
        code: "",
    });

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        try {
            await axiosInstance.post("/api/v1/auth/register/verify", verifyEmailDto);
            goBack();
            console.log("Email have been verified");
            // toast.pushMessage(success, "Email have been verified"); IMPLEMENT THIS
        } catch (error) {
            if (axios.isAxiosError<ApiError>(error) && error.response) {
                console.log(error.response?.data.timestamp + " " + error.response?.data.error);
                setApiError(error.response.data);
            }

        }
    };

    const handleInput = (e: React.ChangeEvent<HTMLInputElement>) => {
        setVerifyEmailDto({ ...verifyEmailDto, [e.target.name]: e.target.value });
    };

    const resendVerify = async () => {
        setResendRequestStatus("pending");
        await axiosInstance.post("/api/v1/auth/register/resendVerify", { email })
        setResendRequestStatus("complete");
    };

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
                            Verify your email
                        </CardTitle>
                        <CardDescription className="text-sm p-4">
                            We have sent a code to
                            <p className="leading-6 font-bold">{verifyEmailDto.email}</p>
                        </CardDescription>
                    </div>
                </CardHeader>

                <CardContent>
                    <div className="space-y-4">

                        <form className="space-y-4" onSubmit={handleSubmit}>
                            <div className="space-y-1">
                                <Label htmlFor="userEmail" className="leading-5">
                                    Verification code
                                </Label>
                                <Input
                                    required
                                    type="text"
                                    name="code"
                                    maxLength={6}
                                    placeholder="Enter your verification code"
                                    onChange={handleInput}
                                    value={verifyEmailDto.code}
                                />
                            </div>

                            {apiError?.error !== null ?
                                <p className="text-red-600 text-left text-sm leading-none">{apiError?.error}</p>
                                : <></>}

                            <div className="flex items-center">
                                <p className="text-left text-sm">
                                    Code expired or lost?
                                    <Button type="button" variant={"link"} className="px-1 text-blue-600 cursor-pointer hover:text-blue-800" onClick={resendVerify}>
                                        Let's resend it
                                    </Button>
                                </p>
                                {renderSwitch(resendRequestStatus)}
                            </div>

                            <div className="flex flex-row justify-center">
                                <Button type="button" variant="link" onClick={goBack}>
                                    Back
                                </Button>

                                <Button className="w-42 ml-6" type="submit">
                                    Verify
                                </Button>
                            </div>
                        </form>

                    </div>
                </CardContent>
            </Card>
        </div>
    );
};

export default VerifyEmailCodeForm;
