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
<<<<<<< HEAD
=======
    { label: 'Accounts', path: '/accounts', adminOnly: true },
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
];