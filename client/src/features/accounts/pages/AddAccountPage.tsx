import { useNavigate } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import AccountForm from '../components/AccountForm';
import { createAccount } from '../api/accountsApi';
import type { AccountFormValues } from '../types';

const EMPTY_VALUES: AccountFormValues = {
    username: '',
    email: '',
    password: '',
    roleId: '',
};

export default function AddAccountPage() {
    const navigate = useNavigate();

    const handleCreate = async (values: AccountFormValues) => {
        const created = await createAccount({
            username: values.username.trim(),
            email: values.email.trim(),
            password: values.password,
            roleId: Number(values.roleId),
        });
        navigate('/accounts', { state: { notice: `${created.username} was created.` } });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Accounts', to: '/accounts' }, { label: 'Add Account' }]} />
            <PageHeader
                title="Add Account"
                subtitle="Create a new account and choose its role."
                actions={
                    <ButtonLink to="/accounts">
                        <span aria-hidden="true">←</span> Back to Accounts
                    </ButtonLink>
                }
            />
            <AccountForm
                initialValues={EMPTY_VALUES}
                isNew
                submitLabel="Create Account"
                status={{
                    title: 'Account Status',
                    label: 'Active',
                    hint: 'Set automatically',
                    note: 'New accounts are active right away. Manager access and warehouses are set after the account is created.',
                }}
                onSubmit={handleCreate}
                onCancel={() => navigate('/accounts')}
            />
        </>
    );
}
