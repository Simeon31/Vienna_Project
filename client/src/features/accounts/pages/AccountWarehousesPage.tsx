import { useEffect, useState, type FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import Badge from '../../../components/ui/Badge';
import AccountSideInfo from '../components/AccountSideInfo';
import { assignWarehouses, getAssignedWarehouses, AccountValidationError } from '../api/accountsApi';
import { getWarehouses } from '../../warehouses/api/warehousesApi';
import type { Warehouse } from '../../warehouses/types';
import { useAccount } from '../hooks';
import { EMPLOYEE_ROLE_ID, MANAGER_ROLE_ID, getRoleName } from '../types';
import styles from '../components/AccountForm.module.css';

export default function AccountWarehousesPage() {
    const { id } = useParams();
    const { accountId, account, notFound, failed } = useAccount(id);
    const navigate = useNavigate();

    const [warehouses, setWarehouses] = useState<Warehouse[] | null>(null);
    const [selectedIds, setSelectedIds] = useState<number[]>([]);
    const [loadError, setLoadError] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);

    useEffect(() => {
        if (!account) return;
        let ignore = false;

        Promise.all([getWarehouses(), getAssignedWarehouses(account.id)])
            .then(([allWarehouses, assigned]) => {
                if (!ignore) {
                    setWarehouses(allWarehouses);
                    setSelectedIds(assigned);
                }
            })
            .catch((caught) => {
                console.error('Loading warehouses failed:', caught);
                if (!ignore) setLoadError('The warehouses could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, [account]);

    const canBeAssigned = account ? account.roleId === EMPLOYEE_ROLE_ID || account.roleId === MANAGER_ROLE_ID : false;

    const toggle = (warehouseId: number) => {
        if (selectedIds.includes(warehouseId)) {
            setSelectedIds(selectedIds.filter((x) => x !== warehouseId));
        } else {
            setSelectedIds([...selectedIds, warehouseId]);
        }
    };

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!account) return;

        setSaving(true);
        setSubmitError(null);

        try {
            await assignWarehouses(accountId, selectedIds);
            navigate('/accounts', { state: { notice: `Warehouses of ${account.username} were saved.` } });
        } catch (caught) {
            if (caught instanceof AccountValidationError) {
                setSubmitError(caught.message);
            } else {
                console.error('Saving warehouses failed:', caught);
                setSubmitError('The warehouses could not be saved. Please try again later.');
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Accounts', to: '/accounts' }, { label: 'Assign Warehouses' }]} />
            <PageHeader
                title="Assign Warehouses"
                subtitle="Assign employees or managers to warehouses so they work with the correct warehouse."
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
                            title="Warehouses"
                            subtitle={`${account.username} · ${getRoleName(account.roleId)}`}
                            footer={
                                <div className={styles.buttons}>
                                    <Button variant="secondary" onClick={() => navigate('/accounts')} disabled={saving}>
                                        Cancel
                                    </Button>
                                    <Button type="submit" disabled={saving || !canBeAssigned || !warehouses}>
                                        {saving ? 'Saving…' : 'Save Warehouses'}
                                    </Button>
                                </div>
                            }
                        >
                            <div className={styles.fields}>
                                {!canBeAssigned && (
                                    <p className={styles.guidance}>
                                        Only employees and managers can be assigned to warehouses.
                                    </p>
                                )}

                                {canBeAssigned && loadError && (
                                    <p className={styles.submitError} role="alert">
                                        {loadError}
                                    </p>
                                )}

                                {canBeAssigned && !loadError && !warehouses && <p className={styles.message}>Loading…</p>}

                                {canBeAssigned && warehouses && warehouses.length === 0 && (
                                    <p className={styles.message}>There are no warehouses yet.</p>
                                )}

                                {canBeAssigned && warehouses && warehouses.length > 0 && (
                                    <div className={styles.checkboxes}>
                                        {warehouses.map((warehouse) => (
                                            <label key={warehouse.id} className={styles.checkbox}>
                                                <input
                                                    type="checkbox"
                                                    checked={selectedIds.includes(warehouse.id)}
                                                    onChange={() => toggle(warehouse.id)}
                                                />
                                                <span>
                                                    <span className={styles.checkboxTitle}>
                                                        {warehouse.name}{' '}
                                                        {!warehouse.active && <Badge variant="neutral">Inactive</Badge>}
                                                    </span>
                                                    <span className={styles.checkboxHint}>{warehouse.address}</span>
                                                </span>
                                            </label>
                                        ))}
                                    </div>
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
                                { label: 'Role', value: getRoleName(account.roleId) },
                                { label: 'Selected', value: `${selectedIds.length} warehouses` },
                                { label: 'Access', value: 'Role + location' },
                            ]}
                            guidance="Select every warehouse this person works in. Saving replaces the current assignment. If nothing is selected, the person is removed from all warehouses."
                        />
                    </div>
                </div>
            )}
        </>
    );
}
