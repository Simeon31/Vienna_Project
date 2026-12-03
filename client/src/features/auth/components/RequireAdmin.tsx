import { Outlet } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import { canManageAccounts } from '../access';
import { useAuth } from '../useAuth';

/** Shows the nested routes only to admins. */
export default function RequireAdmin() {
    const { user } = useAuth();

    if (!user || !canManageAccounts(user)) {
        return <PageHeader title="No access" subtitle="Only admins can manage accounts." />;
    }

    return <Outlet />;
}