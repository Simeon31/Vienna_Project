import { useEffect, useState, type FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import AccountSideInfo from '../components/AccountSideInfo';
import { assignPermissions, assignRole, AccountValidationError } from '../api/accountsApi';
import { useAccount } from '../hooks';
import { MANAGER_ROLE_ID, ROLES, STORE_BRANCH_MANAGEMENT, WAREHOUSE_MANAGEMENT, getRoleName } from '../types';
import styles from '../components/AccountForm.module.css';

export default function AccountAccessPage() {
    const { id } = useParams();
    const { accountId, account, notFound, failed } = useAccount(id);
    const navigate = useNavigate();

    const [roleId, setRoleId] = useState('');
    const [warehouseAccess, setWarehouseAccess] = useState(false);
    const [storeAccess, setStoreAccess] = useState(false);
    const [accessError, setAccessError] = useState('');
    const [saving, setSaving] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);

    useEffect(() => {
        if (account) {
            setRoleId(String(account.roleId));
        }
    }, [account]);

    const isManager = Number(roleId) === MANAGER_ROLE_ID;

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!account) return;

        if (isManager && !warehouseAccess && !storeAccess) {
            setAccessError('Please select warehouse access, store / branch access or both.');
            return;
        }
        setAccessError('');
        setSaving(true);
        setSubmitError(null);

        try {
            if (Number(roleId) !== account.roleId) {
                await assignRole(accountId, Number(roleId));
            }

            if (isManager) {
                const permissions: string[] = [];
                if (warehouseAccess) permissions.push(WAREHOUSE_MANAGEMENT);
                if (storeAccess) permissions.push(STORE_BRANCH_MANAGEMENT);
                await assignPermissions(accountId, permissions);
            }

            navigate('/accounts', { state: { notice: `Role and access of ${account.username} were saved.` } });
        } catch (caught) {
            if (caught instanceof AccountValidationError) {
                setSubmitError(caught.message);
            } else {
                console.error('Saving role and access failed:', caught);
                setSubmitError('Role and access could not be saved. Please try again later.');
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Accounts', to: '/accounts' }, { label: 'Role & Access' }]} />
            <PageHeader
                title="Role & Access"
                subtitle="Assign a role and permissions so the user can use the functions that match their responsibilities."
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
                <div className={styles.layout}>
                    <form onSubmit={handleSubmit} noValidate>
                        <Card
                            title="Role and Permissions"
                            subtitle={`${account.username} · ${account.email}`}
                            footer={
                                <div className={styles.buttons}>
                                    <Button variant="secondary" onClick={() => navigate('/accounts')} disabled={saving}>
                                        Cancel
                                    </Button>
                                    <Button type="submit" disabled={saving}>
                                        {saving ? 'Saving…' : 'Save Access'}
                                    </Button>
                                </div>
                            }
                        >
                            <div className={styles.fields}>
                                <div className={styles.field}>
                                    <label htmlFor="role" className={styles.label}>
                                        Role *
                                    </label>
                                    <select
                                        id="role"
                                        className={styles.select}
                                        value={roleId}
                                        onChange={(e) => setRoleId(e.target.value)}
                                    >
                                        {ROLES.map((role) => (
                                            <option key={role.id} value={role.id}>
                                                {role.name}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                {isManager && (
                                    <fieldset className={styles.fieldset}>
                                        <legend className={styles.label}>Manager Access *</legend>
                                        <div className={styles.checkboxes}>
                                            <label className={styles.checkbox}>
                                                <input
                                                    type="checkbox"
                                                    checked={warehouseAccess}
                                                    onChange={(e) => setWarehouseAccess(e.target.checked)}
                                                />
                                                <span>
                                                    <span className={styles.checkboxTitle}>Warehouse Management</span>
                                                    <span className={styles.checkboxHint}>
                                                        Manage warehouses, incoming shipments and capacity.
                                                    </span>
                                                </span>
                                            </label>
                                            <label className={styles.checkbox}>
                                                <input
                                                    type="checkbox"
                                                    checked={storeAccess}
                                                    onChange={(e) => setStoreAccess(e.target.checked)}
                                                />
                                                <span>
                                                    <span className={styles.checkboxTitle}>Store / Branch Management</span>
                                                    <span className={styles.checkboxHint}>
                                                        Manage store and branch orders.
                                                    </span>
                                                </span>
                                            </label>
                                        </div>
                                        {accessError && <p className={styles.error}>{accessError}</p>}
                                    </fieldset>
                                )}

                                {!isManager && (
                                    <p className={styles.guidance}>
                                        Warehouse and store access can only be given to managers.
                                    </p>
                                )}

                                {submitError && (
                                    <p className={styles.submitError} role="alert">
                                        {submitError}
                                    </p>
                                )}
                            </div>
                        </Card>
                    </form>

                    <div className={styles.side}>
                        <AccountSideInfo
                            details={[
                                { label: 'Account', value: account.username },
                                { label: 'Current Role', value: getRoleName(account.roleId) },
                                { label: 'Status', value: account.active ? 'Active' : 'Inactive' },
                                { label: 'Access', value: 'Role + permissions' },
                            ]}
                            guidance="Saving replaces the current manager access with the selected options. A manager needs warehouse access, store / branch access or both."
                        />
                    </div>
                </div>
            )}
        </>
    );
}
