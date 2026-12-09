import {
  ArcElement,
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LinearScale,
  LineElement,
  PointElement,
  Tooltip,
} from 'chart.js';
import { Bar, Doughnut, Line } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Tooltip,
  Legend,
  Filler
);

const DEFAULT_OPTIONS = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'bottom',
      labels: {
        boxWidth: 12,
        font: { family: "'DM Sans', sans-serif", size: 12 },
      },
    },
  },
};

export default function ChartCard({ title, subtitle, type = 'bar', data, height = 260, options }) {
  const mergedOptions = { ...DEFAULT_OPTIONS, ...options };

  const renderChart = () => {
    if (!data || !data.labels || data.labels.length === 0) {
      return (
        <div className="sb-empty-state" style={{ padding: '64px 16px' }}>
          No chart data available for the selected filters.
        </div>
      );
    }
    if (type === 'line') return <Line data={data} options={mergedOptions} />;
    if (type === 'doughnut') return <Doughnut data={data} options={mergedOptions} />;
    return <Bar data={data} options={mergedOptions} />;
  };

  return (
    <div className="sb-card">
      <div className="sb-card-header" style={{ marginBottom: 12 }}>
        <div>
          <h3 className="sb-card-title">{title}</h3>
          {subtitle ? <div style={{ fontSize: 12.5, color: '#64748b' }}>{subtitle}</div> : null}
        </div>
      </div>
      <div style={{ height }}>{renderChart()}</div>
    </div>
  );
}
