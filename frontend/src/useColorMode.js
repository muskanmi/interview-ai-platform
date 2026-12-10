import { useContext } from "react";

import { ColorModeContext } from "./colorModeContext";

export default function useColorMode() {
    return useContext(ColorModeContext);
}
