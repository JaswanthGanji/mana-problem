
import { TrendingUp } from "lucide-react";

export default function StatCard({
  title,
  value,
  note,
  icon: Icon,
  color,
}) {
  return (
    <div className="stat-card">
      <div className="stat-top">
        <span>{title}</span>

        <div className={`stat-icon ${color}`}>
          <Icon size={21} />
        </div>
      </div>

      <h2>{value}</h2>

      <div className="stat-note">
        <TrendingUp size={14} />
        {note}
      </div>
    </div>
  );
}
