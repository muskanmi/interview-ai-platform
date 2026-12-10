import { useContext } from "react";

import { ToastContext } from "./toastContext";

/** `const toast = useToast(); toast.success("Saved")` */
export default function useToast() {
    const { show } = useContext(ToastContext);

    return {
        success: (message) => show(message, "success"),
        error: (message) => show(message, "error"),
        info: (message) => show(message, "info"),
    };
}
