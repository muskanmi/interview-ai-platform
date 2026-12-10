import { scoreHex } from "../utils/score";

/** Line chart of average scores over time (oldest to newest), drawn in plain SVG. */
export default function TrendChart({ points }) {
    if (points.length < 2) {
        return null;
    }

    const width = 640;
    const height = 200;
    const pad = { left: 32, right: 16, top: 16, bottom: 28 };
    const innerW = width - pad.left - pad.right;
    const innerH = height - pad.top - pad.bottom;

    const x = (index) => pad.left + (index / (points.length - 1)) * innerW;
    const y = (score) => pad.top + innerH - (score / 10) * innerH;
    const path = points.map((point, index) => `${index === 0 ? "M" : "L"}${x(index)},${y(point.score)}`).join(" ");

    return (
        <svg viewBox={`0 0 ${width} ${height}`} width="100%" role="img" aria-label="Score trend across your interviews">
            {[0, 5, 10].map((tick) => (
                <g key={tick}>
                    <line x1={pad.left} x2={width - pad.right} y1={y(tick)} y2={y(tick)} stroke="currentColor" strokeOpacity="0.15" />
                    <text x={pad.left - 6} y={y(tick) + 4} fontSize="11" textAnchor="end" fill="currentColor" fillOpacity="0.6">
                        {tick}
                    </text>
                </g>
            ))}

            <path d={path} fill="none" stroke="#6366f1" strokeWidth="2.5" />

            {points.map((point, index) => (
                <g key={point.id}>
                    <circle cx={x(index)} cy={y(point.score)} r="5" fill={scoreHex(point.score)} stroke="white" strokeWidth="2">
                        <title>{`${point.label}: ${point.score}/10`}</title>
                    </circle>
                    <text x={x(index)} y={height - 8} fontSize="11" textAnchor="middle" fill="currentColor" fillOpacity="0.6">
                        {point.label}
                    </text>
                </g>
            ))}
        </svg>
    );
}
