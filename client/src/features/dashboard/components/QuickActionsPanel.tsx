import { Link } from 'react-router';
import Card from '../../../components/ui/Card';
import { useAuth } from '../../auth/useAuth';
import { canChangeWarehouses, canManageAccounts } from '../../auth/access';
import type { CurrentUser } from '../../auth/types';
import styles from './QuickActionsPanel.module.css';

interface QuickAction {
    label: string;
    to: string;
    /** Who sees the action; everyone if missing. */
    allowed?: (user: CurrentUser) => boolean;
}

const QUICK_ACTIONS: QuickAction[] = [
    { label: 'Create Account', to: '/accounts/new', allowed: canManageAccounts },
    { label: 'Add Warehouse', to: '/warehouses/new', allowed: canChangeWarehouses },
    { label: 'Manage Accounts', to: '/accounts', allowed: canManageAccounts },
    { label: 'View Warehouses', to: '/warehouses' },
    { label: 'View Products', to: '/products' },
    { label: 'Review Optimization', to: '/optimization' },
];

export default function QuickActionsPanel() {
    const { user } = useAuth();
    const actions = QUICK_ACTIONS.filter((action) => !action.allowed || (user !== null && action.allowed(user)));

    return (
        <Card title="Quick Actions">
            <ul className={styles.grid}>
                {actions.map((action) => (
                    <li key={action.label}>
                        <Link to={action.to} className={`${styles.tile} ${styles.link}`}>
                            <span>{action.label}</span>
                            <span className={styles.chevron} aria-hidden="true">
                                ›
                            </span>
                        </Link>
                    </li>
                ))}
            </ul>
        </Card>
    );
}