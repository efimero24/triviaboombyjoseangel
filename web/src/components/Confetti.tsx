import React, { useMemo } from "react";

const COLORS = ["#FF4D7D", "#FFB800", "#00C2A8", "#6C2BD9", "#2B82FF", "#FF66D9", "#22C55E"];

export const ConfettiOverlay: React.FC<{ count?: number }> = ({ count = 48 }) => {
  const pieces = useMemo(() => {
    return Array.from({ length: count }).map((_, i) => ({
      id: i,
      left: Math.random() * 100,
      delay: Math.random() * 2.4,
      duration: 2.6 + Math.random() * 2.2,
      size: 7 + Math.random() * 7,
      color: COLORS[i % COLORS.length],
    }));
  }, [count]);

  return (
    <div className="tb-confetti-layer" aria-hidden="true">
      {pieces.map((p) => (
        <span
          key={p.id}
          className="tb-confetti-piece"
          style={{
            left: `${p.left}%`,
            width: p.size,
            height: p.size * 0.6,
            backgroundColor: p.color,
            animationDelay: `${p.delay}s`,
            animationDuration: `${p.duration}s`,
          }}
        />
      ))}
    </div>
  );
};
