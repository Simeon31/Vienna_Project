import { useEffect, useState } from 'react';
import { useLocation } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import StatCard from '../../../components/ui/StatCard';
import Card from '../../../components/ui/Card';
import ButtonLink from '../../../components/ui/ButtonLink';
import SearchInput from '../../../components/ui/SearchInput';
import AccountTable from '../components/AccountTable';
import AccountStatusDialog from '../components/AccountStatusDialog';
import { activateAccount, deactivateAccount, getAccounts, AccountNotFoundError } from '../api/accountsApi';
import { EMPLOYEE_ROLE_ID, MANAGER_ROLE_ID, ROLES } from '../types';
import SelectField from '../../../components/ui/SelectField';
import type { Account } from '../types';
import styles from './AccountsPage.module.css';

const ALL_ROLES = '';

const ROLE_FILTER_OPTIONS = [
    { value: ALL_ROLES, label: 'All roles' },
    ...ROLES.map((role) => ({ value: String(role.id), label: role.name })),
];

export default function AccountsPage() {
    const [accounts, setAccounts] = useState<Account[] | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [search, setSearch] = useState('');
    const [roleFilter, setRoleFilter] = useState(ALL_ROLES);
    const location = useLocation();
    const [notice, setNotice] = useState<string | null>(
        (location.state as { notice?: string } | null)?.notice ?? null,
    );

    const [selected, setSelected] = useState<Account | null>(null);
    const [saving, setSaving] = useState(false);
    const [statusError, setStatusError] = useState<string | null>(null);

    useEffect(() => {
        let ignore = false;

        getAccounts()
            .then((data) => {
                if (!ignore) setAccounts(data);
            })
            .catch((caught) => {
                console.error('Loading accounts failed:', caught);
                if (!ignore) setError('Accounts could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, []);

    const total = accounts?.length ?? 0;
    const active = accounts?.filter((a) => a.active).length ?? 0;
    const managers = accounts?.filter((a) => a.roleId === MANAGER_ROLE_ID).length ?? 0;
    const employees = accounts?.filter((a) => a.roleId === EMPLOYEE_ROLE_ID).length ?? 0;

    const query = search.trim().toLowerCase();
    const filtering = query !== '' || roleFilter !== ALL_ROLES;
    const filtered = (accounts ?? []).filter(
        (a) =>
            (roleFilter === ALL_ROLES || a.roleId === Number(roleFilter)) &&
            (a.username.toLowerCase().includes(query) || a.email.toLowerCase().includes(query)),
    );

    const openStatusChange = (account: Account) => {
        setNotice(null);
        setStatusError(null);
        setSelected(account);
    };

    const confirmStatusChange = async () => {
        if (!selected) return;

        setSaving(true);
        setStatusError(null);

        try {
            const updated = selected.active
                ? await deactivateAccount(selected.id)
                : await activateAccount(selected.id);

            setAccounts((current) =>
                current ? current.map((a) => (a.id === updated.id ? updated : a)) : current,
            );
            setNotice(`${updated.username} was ${updated.active ? 'activated' : 'deactivated'}.`);
            setSelected(null);
        } catch (caught) {
            if (caught instanceof AccountNotFoundError) {
                setStatusError('This account no longer exists.');
            } else {
                console.error('Changing the account status failed:', caught);
                setStatusError('The status could not be changed. Please try again.');
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <>
            <PageHeader
                title="Account Management"
                subtitle="Create, edit, activate and deactivate accounts and manage who has access to the system."
                actions={
                    <ButtonLink to="/accounts/new" variant="primary">
                        + Add Account
                    </ButtonLink>
                }
            />

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}

            <section className={styles.stats} aria-label="Account figures" aria-busy={!accounts && !error}>
                <StatCard
                    label="Total Accounts"
                    value={accounts ? total : '—'}
                    hint={accounts ? `${total - active} inactive` : undefined}
                />
                <StatCard label="Managers" value={accounts ? managers : '—'} hint="Warehouse or store access" />
                <StatCard label="Employees" value={accounts ? employees : '—'} hint="Assigned to warehouses" />
            </section>
            <section className={styles.filters} aria-label="Filter accounts">
                <div className={styles.search}>
                    <SearchInput
                        label="Search accounts"
                        placeholder="Search by name or email"
                        value={search}
                        onChange={setSearch}
                    />
                </div>
                <SelectField label="Role" options={ROLE_FILTER_OPTIONS} value={roleFilter} onChange={setRoleFilter} />
            </section>

            {notice && (
                <p className={styles.notice} role="status">
                    {notice}
                </p>
            )}

            <Card
                title="Accounts"
                subtitle={
                    accounts
                        ? filtering
                            ? `${filtered.length} of ${total} accounts`
                            : `${total} accounts`
                        : 'All accounts in the system'
                }
            >
                {!error && !accounts && <p className={styles.message}>Loading…</p>}

                {accounts && filtered.length === 0 && (
                    <p className={styles.message}>
                        {filtering ? 'No accounts match your search or filters.' : 'No accounts yet. Add the first one.'}
                    </p>
                )}

                {accounts && filtered.length > 0 && (
                    <AccountTable accounts={filtered} onToggleActive={openStatusChange} />
                )}
            </Card>

            <AccountStatusDialog
                account={selected}
                saving={saving}
                error={statusError}
                onCancel={() => setSelected(null)}
                onConfirm={confirmStatusChange}
            />
        </>
    );
}
