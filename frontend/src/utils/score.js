/** Colour for a 0-10 score: green, blue, amber, red. */
export const scoreHex = (score) => {
    if (score >= 8) return "#10b981";
    if (score >= 6) return "#3b82f6";
    if (score >= 4) return "#f59e0b";
    return "#ef4444";
};
