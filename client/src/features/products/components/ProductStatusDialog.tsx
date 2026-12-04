import Modal from '../../../components/ui/Modal';
import Button from '../../../components/ui/Button';
import DetailList from '../../../components/ui/DetailList';
import type { Product } from '../types';
import styles from './ProductStatusDialog.module.css';

/** A status change the user has started but not yet confirmed. */
export interface PendingProductStatusChange {
    product: Product;
    action: 'activate' | 'deactivate';
}

interface ProductStatusDialogProps {
    /** The planned change, or null when the dialog is closed. */
    pendingChange: PendingProductStatusChange | null;
    /** True while the request is running; disables the buttons. */
    saving: boolean;
    /** Error message if the last attempt failed. */
    error: string | null;
    onCancel: () => void;
    onConfirm: () => void;
}

export default function ProductStatusDialog({
                                                pendingChange,
                                                saving,
                                                error,
                                                onCancel,
                                                onConfirm,
                                            }: ProductStatusDialogProps) {
    const product = pendingChange?.product;
    const activating = pendingChange?.action === 'activate';

    return (
        <Modal
            open={pendingChange !== null}
            onClose={onCancel}
            title={activating ? 'Activate Product?' : 'Deactivate Product?'}
            description={
                product &&
                (activating ? (
                    <>
                        <strong>{product.name}</strong> will be available again for new orders.
                    </>
                ) : (
                    <>
                        <strong>{product.name}</strong> will no longer be available for new orders. It stays in
                        the catalogue and can be activated again at any time.
                    </>
                ))
            }
            actions={
                <>
                    <Button variant="secondary" onClick={onCancel} disabled={saving}>
                        Cancel
                    </Button>
                    <Button variant={activating ? 'primary' : 'danger'} onClick={onConfirm} disabled={saving}>
                        {saving ? 'Saving…' : activating ? 'Activate Product' : 'Deactivate Product'}
                    </Button>
                </>
            }
        >
            {product && (
                <DetailList
                    items={[
                        { label: 'Product', value: product.name },
                        { label: 'SKU', value: product.sku },
                        { label: 'Current Status', value: product.active ? 'Active' : 'Inactive' },
                        { label: 'New Status', value: activating ? 'Active' : 'Inactive' },
                    ]}
                />
            )}

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}
        </Modal>
    );
}