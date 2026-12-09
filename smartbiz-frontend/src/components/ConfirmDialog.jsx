import Modal from './Modal';

export default function ConfirmDialog({
  open,
  title = 'Confirm Deletion',
  message = 'Are you sure you want to delete this record? This action cannot be undone.',
  confirmLabel = 'Delete',
  loading = false,
  onConfirm,
  onCancel,
}) {
  return (
    <Modal
      open={open}
      title={title}
      onClose={onCancel}
      small
      footer={
        <>
          <button type="button" className="sb-btn sb-btn-secondary" onClick={onCancel} disabled={loading}>
            Cancel
          </button>
          <button type="button" className="sb-btn sb-btn-danger" onClick={onConfirm} disabled={loading}>
            {loading ? 'Deleting...' : confirmLabel}
          </button>
        </>
      }
    >
      <p style={{ margin: 0, color: '#475569', fontSize: 14 }}>{message}</p>
    </Modal>
  );
}
