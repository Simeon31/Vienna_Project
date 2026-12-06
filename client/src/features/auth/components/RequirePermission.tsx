import { Outlet } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import { useAuth } from '../useAuth';
import type { CurrentUser } from '../types';

interface RequirePermissionProps {
    /** Who may open the nested pages, e.g. canManageAccounts. */
    allowed: (user: CurrentUser) => boolean;
    /** Shown to everyone else. */
    message: string;
}

/** Shows the nested routes only to users who are allowed to use them. */
export default function RequirePermission({ allowed, message }: RequirePermissionProps) {
    const { user } = useAuth();

    if (!user || !allowed(user)) {
        return <PageHeader title="No access" subtitle={message} />;
    }

    return <Outlet />;
}