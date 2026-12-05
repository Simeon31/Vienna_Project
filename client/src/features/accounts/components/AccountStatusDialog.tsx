import Modal from '../../../components/ui/Modal';
import Button from '../../../components/ui/Button';
import DetailList from '../../../components/ui/DetailList';
import { getRoleName } from '../types';
import type { Account } from '../types';
import styles from './AccountStatusDialog.module.css';

interface AccountStatusDialogProps {
    account: Account | null;
    saving: boolean;
    error: string | null;
    onCancel: () => void;
    onConfirm: () => void;
}

export default function AccountStatusDialog({ account, saving, error, onCancel, onConfirm }: AccountStatusDialogProps) {
    const activating = account ? !account.active : false;

    return (
        <Modal
            open={account !== null}
            onClose={onCancel}
            title={activating ? 'Activate Account?' : 'Deactivate Account?'}
            description={
                account &&
                (activating ? (
                    <>
                        <strong>{account.username}</strong> will be able to log in to the system again.
                    </>
                ) : (
                    <>
                        <strong>{account.username}</strong> will no longer be able to log in. The account is
                        kept and can be activated again at any time.
                    </>
                ))
            }
            actions={
                <>
                    <Button variant="secondary" onClick={onCancel} disabled={saving}>
                        Cancel
                    </Button>
                    <Button variant={activating ? 'primary' : 'danger'} onClick={onConfirm} disabled={saving}>
                        {saving ? 'Saving…' : activating ? 'Activate Account' : 'Deactivate Account'}
                    </Button>
                </>
            }
        >
            {account && (
                <DetailList
                    items={[
                        { label: 'Username', value: account.username },
                        { label: 'Email', value: account.email },
                        { label: 'Role', value: getRoleName(account.roleId) },
                        { label: 'Current Status', value: account.active ? 'Active' : 'Inactive' },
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
