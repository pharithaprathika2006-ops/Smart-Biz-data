export default function KpiCard({ label, value, meta }) {
  return (
    <div className="sb-kpi-card">
      <div className="sb-kpi-label">{label}</div>
      <div className="sb-kpi-value">{value}</div>
      {meta ? <div className="sb-kpi-meta">{meta}</div> : null}
    </div>
  );
}
