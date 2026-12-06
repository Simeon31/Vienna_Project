import { NavLink, useNavigate } from 'react-router';
import { NAV_ITEMS } from '../../config/navigation';
import { ROLE_LABELS, canManageAccounts } from '../../features/auth/access';
import { useAuth } from '../../features/auth/useAuth';
import styles from './Sidebar.module.css';

interface SidebarProps {
    open: boolean;
    onClose: () => void;
}

export default function Sidebar({ open, onClose }: SidebarProps) {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const items = NAV_ITEMS.filter((item) => !item.adminOnly || (user !== null && canManageAccounts(user)));

    const handleLogout = async () => {
        try {
            await logout();
        } catch (caught) {
            console.error('Logout failed:', caught);
        }
        navigate('/login', { replace: true });
    };

    return (
        <aside id="sidebar" className={`${styles.sidebar} ${open ? styles.open : ''}`}>
            <div className={styles.brand}>
                <span className={styles.logo} aria-hidden="true" />
                <div>
                    <strong>DNO</strong>
                    <small>Distribution Network Optimizer</small>
                </div>
            </div>

            <nav aria-label="Main navigation">
                <ul className={styles.list}>
                    {items.map((item) => (
                        <li key={item.path}>
                            <NavLink
                                to={item.path}
                                end={item.path === '/'}
                                onClick={onClose}
                                className={({ isActive }) => (isActive ? `${styles.link} ${styles.active}` : styles.link)}
                            >
                                {item.label}
                            </NavLink>
                        </li>
                    ))}
                </ul>
            </nav>

            {user && (
                <div className={styles.footer}>
                    <strong>{user.username}</strong>
                    <small>{ROLE_LABELS[user.role]}</small>
                    <button type="button" className={styles.logout} onClick={handleLogout}>
                        Log out
                    </button>
                </div>
            )}
        </aside>
    );
}