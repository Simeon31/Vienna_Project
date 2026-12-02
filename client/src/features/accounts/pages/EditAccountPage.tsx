import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import AccountForm from '../components/AccountForm';
import { updateAccount } from '../api/accountsApi';
import { useAccount } from '../hooks/useAccount';
import { getRoleName } from '../types';
import type { AccountFormValues } from '../types';
import styles from '../components/AccountForm.module.css';
import ChangePasswordCard from '../components/ChangePasswordCard';

export default function EditAccountPage() {
    const { id } = useParams();
    const { accountId, account, notFound, failed } = useAccount(id);
    const navigate = useNavigate();

    const handleUpdate = async (values: AccountFormValues) => {
        const updated = await updateAccount(accountId, {
            username: values.username.trim(),
            email: values.email.trim(),
        });
        navigate('/accounts', { state: { notice: `${updated.username} was updated.` } });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Accounts', to: '/accounts' }, { label: 'Edit Account' }]} />
            <PageHeader
                title="Edit Account"
                subtitle="Update the username, email or password of an account."
                actions={
                    <ButtonLink to="/accounts">
                        <span aria-hidden="true">←</span> Back to Accounts
                    </ButtonLink>
                }
            />

            {notFound && (
                <p className={styles.message} role="alert">
                    This account does not exist.
                </p>
            )}

            {failed && (
                <p className={styles.message} role="alert">
                    The account could not be loaded. Please try again later.
                </p>
            )}

            {!notFound && !failed && !account && <p className={styles.message}>Loading…</p>}

            {account && (
                <>
                    <AccountForm
                        key={account.id}
                        initialValues={{
                            username: account.username,
                            email: account.email,
                            password: '',
                            roleId: String(account.roleId),
                        }}
                        isNew={false}
                        submitLabel="Save Changes"
                        status={{
                            title: 'Current Role and Status',
                            label: `${getRoleName(account.roleId)} · ${account.active ? 'Active' : 'Inactive'}`,
                            hint: 'Read-only',
                            note: 'Role and access are changed on the Role & Access page, activation in the Accounts overview.',
                        }}
                        onSubmit={handleUpdate}
                        onCancel={() => navigate('/accounts')}
                    />
                    <ChangePasswordCard accountId={account.id} username={account.username} />
                </>
            )}
        </>
    );
}
