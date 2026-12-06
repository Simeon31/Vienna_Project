import { useEffect, useState, type FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import Badge from '../../../components/ui/Badge';
import { assignWarehouses, getAssignedWarehouses, AccountValidationError } from '../api/accountsApi';
import { getWarehouses } from '../../warehouses/api/warehousesApi';
import type { Warehouse } from '../../warehouses/types';
import { useAccount } from '../hooks/useAccount';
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

    const canBeAssigned = account
        ? account.roleId === EMPLOYEE_ROLE_ID || account.roleId === MANAGER_ROLE_ID
        : false;

    useEffect(() => {
        if (!account || !canBeAssigned) return;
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
    }, [account, canBeAssigned]);

    const hasInvalidSelection =
        selectedIds.length > 1 ||
        (selectedIds.length > 0 &&
            (!account?.active ||
                selectedIds.some((id) =>
                    !warehouses?.some((w) => w.id === id && w.active)
                )));

    const toggle = (warehouseId: number) => {
        setSelectedIds((current) =>
            current.includes(warehouseId) ? current.filter((x) => x !== warehouseId) : [warehouseId],
        );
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
                subtitle="Assign employees or managers to the warehouses they work in."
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
                        title="Warehouses"
                        subtitle={`${account.username} · ${getRoleName(account.roleId)}`}
                        footer={
                            <>
                                <span>
                                    {selectedIds.length} {selectedIds.length === 1 ? 'warehouse' : 'warehouses'} selected
                                </span>
                                <div className={styles.buttons}>
                                    <Button variant="secondary" onClick={() => navigate('/accounts')} disabled={saving}>
                                        Cancel
                                    </Button>
                                    <Button type="submit" disabled={saving || !canBeAssigned || !warehouses || hasInvalidSelection}>
                                        {saving ? 'Saving…' : 'Save Warehouses'}
                                    </Button>
                                </div>
                            </>
                        }
                    >
                        <div className={styles.fields}>
                            {!canBeAssigned && (
                                <p className={styles.guidance}>Only employees and managers can be assigned to warehouses.</p>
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
                                <fieldset className={styles.fieldset}>
                                    <legend className={styles.legend}>Warehouses this person works in</legend>
                                    <div className={styles.checkboxes}>
                                        {warehouses.map((warehouse) => (
                                            <label key={warehouse.id} className={styles.checkbox}>
                                                <input
                                                    type="checkbox"
                                                    checked={selectedIds.includes(warehouse.id)}
                                                    disabled={
                                                        (!warehouse.active || !account.active) &&
                                                        !selectedIds.includes(warehouse.id)
                                                    }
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
                                </fieldset>
                            )}

                            <p className={styles.guidance}>
                                Selecting another warehouse replaces the current selection.
                                Saving without a selected warehouse removes the existing assignment.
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