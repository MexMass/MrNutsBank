import axios from "axios";


const axiosInstance = axios.create({
    withCredentials: true,
});

let logoutHandler: (() => void) | null = null;

export function setLogoutHandler(fn: () => void) {
    logoutHandler = fn;
}

// Add a response interceptor
function createAxiosResponseInterceptor() {

    const interceptor = axiosInstance.interceptors.response.use(
        function (response) {
            return response; // Return resposne when status code within range of 2xx
        },
        function (error) {
            if (error.response?.status === 401) {
                /*
                * When response code is 401, try to refresh the token.
                * Eject the interceptor so it doesn't loop in case
                * token refresh causes another 401 response.
                *
                * Must be re-attached later on or the token refresh will only happen once
                */
                axiosInstance.interceptors.response.eject(interceptor);

                return axiosInstance.post("/api/v1/auth/refresh/browser", null)
                    .then(() => {
                        return axiosInstance(error.response.config); // Retry the initial call
                    })
                    .catch((error2) => {
                        logoutHandler?.();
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