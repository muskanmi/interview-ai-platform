import axios from "axios";

const DEFAULT_API_URL =
    "https://interview-ai-platform-production-2f91.up.railway.app/api/v1";

export const TOKEN_KEY = "interviewai.token";

export const API_URL = import.meta.env.VITE_API_URL || DEFAULT_API_URL;

const API = axios.create({
    baseURL: API_URL,
});

export const getToken = () => {
    try {
        return localStorage.getItem(TOKEN_KEY);
    } catch {
        return null;
    }
};

export const setToken = (token) => {
    try {
        if (token) {
            localStorage.setItem(TOKEN_KEY, token);
        } else {
            localStorage.removeItem(TOKEN_KEY);
        }
    } catch {
        // storage unavailable (private mode): the session just won't persist
    }
};

API.interceptors.request.use((config) => {
    const token = getToken();

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// An expired or invalid token sends the user back to the login page.
API.interceptors.response.use(
    (response) => response,
    (error) => {
        const url = error.config?.url || "";
        const isAuthCall = url.includes("/api/auth/login") || url.includes("/api/auth/register");

        if (error.response?.status === 401 && !isAuthCall) {
            setToken(null);
            window.dispatchEvent(new Event("auth:expired"));
        }

        return Promise.reject(error);
    }
);

/** Human readable message from the API's uniform error body. */
export const errorMessage = (error, fallback = "Something went wrong. Please try again.") =>
    error?.response?.data?.message || (error?.response ? fallback : "Cannot reach the server.");

export const uploadResumeApi = async (file, onProgress) => {
    const formData = new FormData();

    formData.append("file", file);

    return API.post("/api/resumes/upload", formData, {
        headers: {
            "Content-Type": "multipart/form-data",
        },
        onUploadProgress: (event) => {
            if (onProgress && event.total) {
                onProgress(Math.round((event.loaded / event.total) * 100));
            }
        },
    });
};

export const registerApi = (payload) => API.post("/api/auth/register", payload);
export const loginApi = (payload) => API.post("/api/auth/login", payload);
export const meApi = () => API.get("/api/auth/me");
export const updateProfileApi = (payload) => API.put("/api/auth/me", payload);
export const changePasswordApi = (payload) => API.post("/api/auth/change-password", payload);
export const deleteAccountApi = (password) => API.delete("/api/auth/me", { data: { password } });
export const deleteResumeApi = (id) => API.delete(`/api/resumes/${id}`);

export const retakeInterviewApi = (sessionId) => API.post(`/api/interviews/${sessionId}/retake`);
export const shareReportApi = (sessionId) => API.post(`/api/interviews/${sessionId}/share`);
export const unshareReportApi = (sessionId) => API.delete(`/api/interviews/${sessionId}/share`);

export default API;
