import { useEffect, useState } from 'react';
import { useLocation } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import StatCard from '../../../components/ui/StatCard';
import Card from '../../../components/ui/Card';
import ButtonLink from '../../../components/ui/ButtonLink';
import SearchInput from '../../../components/ui/SearchInput';
import SegmentedControl from '../../../components/ui/SegmentedControl';
import Pagination from '../../../components/ui/Pagination';
import WarehouseTable from '../components/WarehouseTable';
import WarehouseStatusDialogs from '../components/WarehouseStatusDialogs';
import { useWarehouseStatusChange } from '../hooks/useWarehouseStatusChange';
import { useDebouncedValue } from '../../../hooks/useDebouncedValue';
import { getWarehouseStats, getWarehouses, searchWarehouses } from '../api/warehousesApi';
import { CRITICAL_THRESHOLD, WARNING_THRESHOLD, isNearCapacity } from '../capacity';
import type { Page } from '../../../types/page';
import type { Warehouse, WarehouseStats } from '../types';
import styles from './WarehousesPage.module.css';
import { useAuth } from '../../auth/useAuth';
import { canChangeWarehouses } from '../../auth/access';

type StatusFilter = 'all' | 'active' | 'inactive';

const STATUS_OPTIONS: { value: StatusFilter; label: string }[] = [
    { value: 'all', label: 'All' },
    { value: 'active', label: 'Active' },
    { value: 'inactive', label: 'Inactive' },
];

// Small on purpose while there are only a few warehouses, so the pagination is visible
const PAGE_SIZE = 5;
const SEARCH_DELAY_MS = 300;

/** Inactive warehouses only show under 'Inactive'; 'All' lists the active ones. */
function toActiveParam(filter: StatusFilter): boolean {
    return filter !== 'inactive';
}

export default function WarehousesPage() {
    const { user } = useAuth();
    const canEdit = user !== null && canChangeWarehouses(user);
    const [result, setResult] = useState<Page<Warehouse> | null>(null);
    const [stats, setStats] = useState<WarehouseStats | null>(null);
    const [nearCapacity, setNearCapacity] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [search, setSearch] = useState('');
    const [statusFilter, setStatusFilter] = useState<StatusFilter>('all');
    const [page, setPage] = useState(0);
    // Increased after a change, so list and figures are loaded again
    const [reloadKey, setReloadKey] = useState(0);
    const debouncedSearch = useDebouncedValue(search, SEARCH_DELAY_MS);
    const location = useLocation();
    const [notice, setNotice] = useState<string | null>(
        (location.state as { notice?: string } | null)?.notice ?? null,
    );

    // The current page of the list, searched, filtered and paginated by the backend
    useEffect(() => {
        let ignore = false;

        searchWarehouses({ search: debouncedSearch, active: toActiveParam(statusFilter), page, size: PAGE_SIZE })
            .then((data) => {
                if (ignore) return;
                // The last item of a page was filtered out (e.g. deactivated): go back one page
                if (data.items.length === 0 && data.page > 0) {
                    setPage(data.page - 1);
                    return;
                }
                setResult(data);
                setError(null);
            })
            .catch((caught) => {
                console.error('Loading warehouses failed:', caught);
                if (!ignore) setError('Warehouses could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, [debouncedSearch, statusFilter, page, reloadKey]);

    // Figures over all warehouses, independent of search, filter and page
    useEffect(() => {
        let ignore = false;

        getWarehouseStats()
            .then((data) => {
                if (!ignore) setStats(data);
            })
            .catch((caught) => console.error('Loading warehouse figures failed:', caught));

        // Near capacity uses sample utilization, so it still needs the full list until 2.2 provides real data
        getWarehouses()
            .then((all) => {
                if (!ignore) setNearCapacity(all.filter(isNearCapacity).length);
            })
            .catch((caught) => console.error('Loading warehouses for capacity failed:', caught));

        return () => {
            ignore = true;
        };
    }, [reloadKey]);

    const statusChange = useWarehouseStatusChange((updated, action) => {
        setNotice(`${updated.name} was ${action === 'activate' ? 'activated' : 'deactivated'}.`);
        setReloadKey((key) => key + 1);
    });

    const handleToggleActive = (warehouse: Warehouse) => {
        setNotice(null);
        statusChange.open(warehouse);
    };

    const handleSearchChange = (value: string) => {
        setSearch(value);
        setPage(0);
    };

    const handleStatusFilterChange = (value: StatusFilter) => {
        setStatusFilter(value);
        setPage(0);
    };

    const filtering = debouncedSearch.trim() !== '' || statusFilter !== 'all';
    const activeShare = stats && stats.total > 0 ? ((stats.active / stats.total) * 100).toFixed(1) : '0.0';

    return (
        <>
            <PageHeader
                title="Warehouse Management"
                subtitle="View and manage warehouses, monitor capacity and update warehouse information."
                actions={
                    canEdit ? (
                        <ButtonLink to="/warehouses/new" variant="primary">
                            + Add Warehouse
                        </ButtonLink>
                    ) : undefined
                }
            />

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}

            <section className={styles.stats} aria-label="Warehouse figures" aria-busy={!stats && !error}>
                <StatCard
                    label="Total Warehouses"
                    value={stats ? stats.total : '—'}
                    hint={stats ? `${stats.total - stats.active} inactive` : undefined}
                />
                <StatCard
                    label="Active Warehouses"
                    value={stats ? stats.active : '—'}
                    hint={stats ? `${activeShare}% of all warehouses` : undefined}
                />
                <StatCard
                    label="Warehouses Near Capacity"
                    value={nearCapacity ?? '—'}
                    hint={`At or above ${WARNING_THRESHOLD}% committed`}
                />
            </section>

            <section className={styles.filters} aria-label="Filter warehouses">
                <div className={styles.search}>
                    <SearchInput
                        label="Search warehouses"
                        value={search}
                        onChange={handleSearchChange}
                        placeholder="Search by warehouse name or location"
                    />
                </div>
                <SegmentedControl
                    label="Status"
                    options={STATUS_OPTIONS}
                    value={statusFilter}
                    onChange={handleStatusFilterChange}
                />
            </section>

            {notice && (
                <p className={styles.notice} role="status">
                    {notice}
                </p>
            )}

            <Card
                title="Warehouses"
                subtitle={
                    result
                        ? filtering && stats
                            ? `${result.totalItems} of ${stats.total} warehouses`
                            : `${result.totalItems} ${result.totalItems === 1 ? 'warehouse' : 'warehouses'}`
                        : 'All registered warehouses'
                }
                footer={
                    <>
                        <span>
                            Committed = occupied + reserved incoming · Normal below {WARNING_THRESHOLD}% · Warning{' '}
                            {WARNING_THRESHOLD}–{CRITICAL_THRESHOLD - 1}% · Critical {CRITICAL_THRESHOLD}% or above
                        </span>
                        <span>Sample capacity data</span>
                    </>
                }
            >
                {!error && !result && <p className={styles.message}>Loading…</p>}

                {result && result.totalItems === 0 && (
                    <p className={styles.message}>
                        {filtering
                            ? 'No warehouses match your search or filters.'
                            : stats && stats.total > 0
                              ? 'No active warehouses. Deactivated ones are listed under Inactive.'
                              : 'No warehouses yet. Add the first one.'}
                    </p>
                )}

                {result && result.items.length > 0 && (
                    <>
                        <WarehouseTable warehouses={result.items} onToggleActive={handleToggleActive} canEdit={canEdit} />
                        <Pagination
                            page={result.page}
                            totalPages={result.totalPages}
                            totalItems={result.totalItems}
                            onPageChange={setPage}
                        />
                    </>
                )}
            </Card>

            <WarehouseStatusDialogs statusChange={statusChange} />
        </>
    );
}