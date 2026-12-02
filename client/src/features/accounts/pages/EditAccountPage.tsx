import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import AccountForm from '../components/AccountForm';
import AccountSideInfo from '../components/AccountSideInfo';
import { updateAccount } from '../api/accountsApi';
import { useAccount } from '../hooks';
import { getRoleName } from '../types';
import type { AccountFormValues } from '../types';
import styles from '../components/AccountForm.module.css';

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
                subtitle="Update the username and email of an account."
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
                <AccountForm
                    key={account.id}
                    initialValues={{ username: account.username, email: account.email, password: '', roleId: String(account.roleId) }}
                    isNew={false}
                    submitLabel="Save Changes"
                    side={
                        <AccountSideInfo
                            details={[
                                { label: 'Account ID', value: account.id },
                                { label: 'Role', value: getRoleName(account.roleId) },
                                { label: 'Status', value: account.active ? 'Active' : 'Inactive' },
                            ]}
                            guidance="Role and access are changed on the Role & Access page. Activation and deactivation are managed from the Accounts overview."
                        />
                    }
                    onSubmit={handleUpdate}
                    onCancel={() => navigate('/accounts')}
                />
            )}
        </>
    );
}
