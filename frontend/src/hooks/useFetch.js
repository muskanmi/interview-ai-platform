import { useCallback, useEffect, useState } from "react";

import interviewApi, { errorMessage } from "../api/interviewApi";

/** GETs `url` on mount (and whenever it changes) and tracks loading and error state. */
export default function useFetch(url) {
    const [state, setState] = useState({ data: null, error: "", loading: true });

    const load = useCallback(async () => {
        setState((previous) => ({ ...previous, loading: true, error: "" }));

        try {
            const response = await interviewApi.get(url);

            setState({ data: response.data, error: "", loading: false });
        } catch (err) {
            setState({ data: null, error: errorMessage(err), loading: false });
        }
    }, [url]);

    useEffect(() => {
        load();
    }, [load]);

    return { ...state, reload: load };
}
