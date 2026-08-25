import axios, { AxiosError } from "axios";
import { toast } from "sonner";


const axiosInstance = axios.create({
    withCredentials: true,
});

let setAuthStatusError: (() => void) | null = null;

export function setAuthStatusErrorHandler(fn: () => void) {
    setAuthStatusError = fn;
}

// Add a response interceptor
function createAxiosResponseInterceptor() {

    const interceptor = axiosInstance.interceptors.response.use(
        function (response) {
            return response; // Return resposne when status code within range of 2xx
        },
        function (error: AxiosError) {

            if (error.code === "ERR_BAD_RESPONSE") { // If connection to backend fails
                toast.error("Connection to backend not available", { position: "top-center", duration: 5000 })
            }

            if (error.response?.status === 401) {
                /*
                * When response code is 401, try to refresh the token.
                * Eject the interceptor so it doesn't loop in case
                * token refresh causes another 401 response.
                *
                * Must be re-attached later on or the token refresh will only happen once
                */
                axiosInstance.interceptors.response.eject(interceptor);

                return axiosInstance.post("/api/v1/auth/refresh")
                    .then(() => {
                        if (error.response !== undefined)
                            return axiosInstance(error.response.config); // Retry the initial call
                    })
                    .catch((error2) => {
                        if (setAuthStatusError)
                            setAuthStatusError();

                        toast.error("Your session has expired", { position: "top-center", duration: 5000 })

                        return Promise.reject(error2);
                    })
                    .finally(createAxiosResponseInterceptor); // Re-attach the interceptor
            }
            return Promise.reject(error); // Reject promise if usual error
        }
    );
}

createAxiosResponseInterceptor();

export default axiosInstance;