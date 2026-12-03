export interface NavItem {
    label: string;
    path: string;
    /** Only shown to admins. */
    adminOnly?: boolean;
}

export const NAV_ITEMS: NavItem[] = [
    { label: 'Dashboard', path: '/' },
    { label: 'Warehouses', path: '/warehouses' },
    { label: 'Products', path: '/products' },
    { label: 'Shipments', path: '/shipments' },
    { label: 'Store', path: '/inventory' },
    { label: 'Optimization', path: '/optimization' },
    { label: 'Accounts', path: '/accounts', adminOnly: true },
];