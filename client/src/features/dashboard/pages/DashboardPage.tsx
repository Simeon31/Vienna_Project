import { useEffect, useState } from 'react';
import PageHeader from '../../../components/ui/PageHeader';
import StatCard from '../../../components/ui/StatCard';
import WarehouseCapacityPanel from '../components/WarehouseCapacityPanel';
import CapacityAlertsPanel from '../components/CapacityAlertsPanel';
import QuickActionsPanel from '../components/QuickActionsPanel';
import AccountDistributionPanel from '../components/AccountDistributionPanel';
import { getDashboardStats } from '../api/dashboardApi';
import { useAuth } from '../../auth/useAuth';
import { canManageAccounts } from '../../auth/access';
import type { DashboardStats } from '../types';
import styles from './DashboardPage.module.css';

export default function DashboardPage() {
    const { user } = useAuth();
    const isAdmin = user !== null && canManageAccounts(user);

    const [stats, setStats] = useState<DashboardStats | null>(null);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        let ignore = false;

        getDashboardStats(isAdmin)
            .then((data) => {
                if (!ignore) setStats(data);
            })
            .catch((caught) => {
                console.error('Loading the dashboard failed:', caught);
                if (!ignore) setError('Dashboard data could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, [isAdmin]);

    const totalAccounts = stats?.totalAccounts ?? null;
    const activeAccounts = stats?.activeAccounts ?? null;
    const activePercent =
        totalAccounts && activeAccounts !== null ? Math.round((activeAccounts / totalAccounts) * 100) : 0;

    return (
        <>
            <PageHeader
                title="Dashboard Overview"
                subtitle={isAdmin ? 'Administration and warehouse monitoring' : 'Warehouse monitoring'}
            />

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}

            <section className={styles.stats} aria-label="Key figures" aria-busy={!stats && !error}>
                {isAdmin && (
                    <>
                        <StatCard label="Total Accounts" value={totalAccounts ?? '—'} hint="All registered users" />
                        <StatCard
                            label="Active Accounts"
                            value={activeAccounts ?? '—'}
                            hint={stats ? `${activePercent}% of all accounts` : undefined}
                        />
                    </>
                )}
                <StatCard
                    label="Total Warehouses"
                    value={stats?.totalWarehouses ?? '—'}
                    hint={stats ? `${stats.activeWarehouses} active` : undefined}
                />
                <StatCard
                    label="Warehouses Near Capacity"
                    value={stats?.warehousesNearCapacity ?? '—'}
                    hint="At or above 75% committed"
                />
            </section>

            <div className={styles.panels}>
                <WarehouseCapacityPanel />
                {isAdmin && <AccountDistributionPanel />}
                <CapacityAlertsPanel />
                <QuickActionsPanel />
            </div>
        </>
    );
}