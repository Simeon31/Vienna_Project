import { useEffect, useState, type FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import SelectField from '../../../components/ui/SelectField';
import { assignPermissions, assignRole, getPermissions, AccountValidationError } from '../api/accountsApi';
import { useAccount } from '../hooks/useAccount';
import { MANAGER_ROLE_ID, ROLES, STORE_BRANCH_MANAGEMENT, WAREHOUSE_MANAGEMENT } from '../types';
import styles from '../components/AccountForm.module.css';

const ROLE_OPTIONS = ROLES.map((role) => ({ value: String(role.id), label: role.name }));

export default function AccountAccessPage() {
    const { id } = useParams();
    const { accountId, account, notFound, failed } = useAccount(id);
    const navigate = useNavigate();

    // null = nothing chosen yet, so the account's current role is shown
    const [chosenRoleId, setRoleId] = useState<string | null>(null);
    const roleId = chosenRoleId ?? (account ? String(account.roleId) : '');
    const [warehouseAccess, setWarehouseAccess] = useState(false);
    const [storeAccess, setStoreAccess] = useState(false);
    const [accessError, setAccessError] = useState('');
    const [saving, setSaving] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [permissionsLoaded, setPermissionsLoaded] = useState(false);

    // Start from the current role and access, so saving never removes access by accident
    useEffect(() => {
        if (!account) return;

        let ignore = false;

        getPermissions(account.id)
            .then((names) => {
                if (ignore) return;
                setWarehouseAccess(names.includes(WAREHOUSE_MANAGEMENT));
                setStoreAccess(names.includes(STORE_BRANCH_MANAGEMENT));
                setPermissionsLoaded(true);
            })
            .catch((caught) => {
                console.error('Loading permissions failed:', caught);
                if (!ignore) setSubmitError('The current access could not be loaded. Please reload the page.');
            });

        return () => {
            ignore = true;
        };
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
                <form className={styles.form} onSubmit={handleSubmit} noValidate>
                    <Card
                        title="Role and Permissions"
                        subtitle={`${account.username} · ${account.email}`}
                        footer={
                            <>
                                <span>Fields marked with * are required.</span>
                                <div className={styles.buttons}>
                                    <Button variant="secondary" onClick={() => navigate('/accounts')} disabled={saving}>
                                        Cancel
                                    </Button>
                                    <Button type="submit" disabled={saving || !permissionsLoaded}>
                                        {saving ? 'Saving…' : 'Save Access'}
                                    </Button>
                                </div>
                            </>
                        }
                    >
                        <div className={styles.fields}>
                            <SelectField label="Role" required options={ROLE_OPTIONS} value={roleId} onChange={setRoleId} />

                            {isManager ? (
                                <fieldset className={styles.fieldset}>
                                    <legend className={styles.legend}>Manager Access *</legend>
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
                                                <span className={styles.checkboxHint}>Manage store and branch orders.</span>
                                            </span>
                                        </label>
                                    </div>
                                    {accessError && <p className={styles.error}>{accessError}</p>}
                                </fieldset>
                            ) : (
                                <p className={styles.guidance}>Warehouse and store access can only be given to managers.</p>
                            )}

                            <p className={styles.guidance}>
                                Saving replaces the current manager access with the selected options. Changing the role
                                away from Manager removes this access.
                            </p>

                            {submitError && (
                                <p className={styles.submitError} role="alert">
                                    {submitError}
                                </p>
                            )}
                        </div>
                    </Card>
                </form>
            )}
        </>
    );
}