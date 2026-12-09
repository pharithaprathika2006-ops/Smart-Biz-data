import { useEffect } from 'react';
import { FiX } from 'react-icons/fi';

export default function Modal({ open, title, onClose, children, footer, small = false }) {
  useEffect(() => {
    if (!open) return undefined;
    const onKeyDown = (e) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [open, onClose]);

  if (!open) return null;

  return (
    <div
      className="sb-modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label={title}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className={`sb-modal ${small ? 'sb-modal-sm' : ''}`}>
        <div className="sb-modal-header">
          <h2 style={{ fontSize: '1.05rem', fontWeight: 600 }}>{title}</h2>
          <button
            type="button"
            className="sb-btn sb-btn-secondary sb-btn-icon"
            onClick={onClose}
            aria-label="Close modal"
          >
            <FiX size={16} />
          </button>
        </div>
        <div className="sb-modal-body">{children}</div>
        {footer ? <div className="sb-modal-footer">{footer}</div> : null}
      </div>
    </div>
  );
}
