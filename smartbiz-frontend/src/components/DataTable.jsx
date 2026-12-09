import { FiChevronLeft, FiChevronRight } from 'react-icons/fi';

export default function DataTable({
  columns,
  rows,
  loading,
  emptyTitle = 'No records found',
  emptyDescription = 'Try adjusting your filters or create a new record.',
  emptyAction,
  page = 0,
  totalPages = 1,
  totalElements = 0,
  onPageChange,
  keyExtractor = (row) => row.id,
}) {
  if (loading) {
    return (
      <div className="sb-table-wrap">
        <table className="sb-table">
          <thead>
            <tr>
              {columns.map((col) => (
                <th key={col.key}>{col.header}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {[1, 2, 3, 4, 5].map((n) => (
              <tr key={n}>
                {columns.map((col) => (
                  <td key={col.key}>
                    <div
                      style={{
                        height: 14,
                        background: '#e2e8f0',
                        borderRadius: 4,
                        width: '75%',
                      }}
                    />
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    );
  }

  if (!rows || rows.length === 0) {
    return (
      <div className="sb-card sb-empty-state">
        <h3 style={{ fontSize: '1rem', marginBottom: 6 }}>{emptyTitle}</h3>
        <p style={{ margin: '0 0 16px', fontSize: 14 }}>{emptyDescription}</p>
        {emptyAction || null}
      </div>
    );
  }

  return (
    <div>
      <div className="sb-table-wrap">
        <table className="sb-table">
          <thead>
            <tr>
              {columns.map((col) => (
                <th key={col.key} className={col.align === 'right' ? 'sb-text-right' : ''}>
                  {col.header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={keyExtractor(row)}>
                {columns.map((col) => (
                  <td key={col.key} className={col.align === 'right' ? 'sb-text-right' : ''}>
                    {col.render ? col.render(row) : row[col.key]}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {onPageChange ? (
        <div className="sb-pagination">
          <span className="tabular-nums">
            Showing page {page + 1} of {Math.max(1, totalPages)} · {totalElements} total records
          </span>
          <div style={{ display: 'flex', gap: 8 }}>
            <button
              type="button"
              className="sb-btn sb-btn-secondary sb-btn-icon"
              disabled={page <= 0}
              onClick={() => onPageChange(page - 1)}
              aria-label="Previous page"
            >
              <FiChevronLeft size={16} />
            </button>
            <button
              type="button"
              className="sb-btn sb-btn-secondary sb-btn-icon"
              disabled={page + 1 >= totalPages}
              onClick={() => onPageChange(page + 1)}
              aria-label="Next page"
            >
              <FiChevronRight size={16} />
            </button>
          </div>
        </div>
      ) : null}
    </div>
  );
}
