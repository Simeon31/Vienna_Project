import { useEffect, useState } from 'react';
import { useLocation } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import StatCard from '../../../components/ui/StatCard';
import Card from '../../../components/ui/Card';
import ButtonLink from '../../../components/ui/ButtonLink';
import SearchInput from '../../../components/ui/SearchInput';
import SegmentedControl from '../../../components/ui/SegmentedControl';
import SelectField from '../../../components/ui/SelectField';
import Pagination from '../../../components/ui/Pagination';
import ProductTable from '../components/ProductTable';
import ProductStatusDialog, { type PendingProductStatusChange } from '../components/ProductStatusDialog';
import { useDebouncedValue } from '../../../hooks/useDebouncedValue';
import {
    activateProduct,
    deactivateProduct,
    getCategories,
    getProductStats,
    ProductNotFoundError,
    searchProducts,
} from '../api/productsApi';
import type { Page } from '../../../types/page';
import type { Product, ProductStats } from '../types';
import styles from './ProductsPage.module.css';
import { useAuth } from '../../auth/useAuth';
import { canChangeWarehouses } from '../../auth/access';

type StatusFilter = 'all' | 'active' | 'inactive';

const STATUS_OPTIONS: { value: StatusFilter; label: string }[] = [
    { value: 'all', label: 'All' },
    { value: 'active', label: 'Active' },
    { value: 'inactive', label: 'Inactive' },
];

// Value of the "all categories" option; never a real category, because real ones are not empty
const ALL_CATEGORIES = '';

// Small on purpose while there are only a few products, so the pagination is visible
const PAGE_SIZE = 5;
const SEARCH_DELAY_MS = 300;

function toActiveParam(filter: StatusFilter): boolean | undefined {
    if (filter === 'active') return true;
    if (filter === 'inactive') return false;
    return undefined;
}

export default function ProductsPage() {
    const { user } = useAuth();
    const canEdit = user !== null && canChangeWarehouses(user);
    const [result, setResult] = useState<Page<Product> | null>(null);
    const [stats, setStats] = useState<ProductStats | null>(null);
    const [categories, setCategories] = useState<string[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [search, setSearch] = useState('');
    const [statusFilter, setStatusFilter] = useState<StatusFilter>('all');
    const [category, setCategory] = useState(ALL_CATEGORIES);
    const [page, setPage] = useState(0);
    // Increased after a change, so list and figures are loaded again
    const [reloadKey, setReloadKey] = useState(0);
    const debouncedSearch = useDebouncedValue(search, SEARCH_DELAY_MS);
    const location = useLocation();
    const [notice, setNotice] = useState<string | null>(
        (location.state as { notice?: string } | null)?.notice ?? null,
    );

    const [pendingChange, setPendingChange] = useState<PendingProductStatusChange | null>(null);
    const [saving, setSaving] = useState(false);
    const [statusError, setStatusError] = useState<string | null>(null);

    // The current page of the list, searched, filtered and paginated by the backend
    useEffect(() => {
        let ignore = false;

        searchProducts({
            search: debouncedSearch,
            active: toActiveParam(statusFilter),
            category: category === ALL_CATEGORIES ? undefined : category,
            page,
            size: PAGE_SIZE,
        })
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
                console.error('Loading products failed:', caught);
                if (!ignore) setError('Products could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, [debouncedSearch, statusFilter, category, page, reloadKey]);

    // Figures over all products, independent of search, filters and page
    useEffect(() => {
        let ignore = false;

        getProductStats()
            .then((data) => {
                if (!ignore) setStats(data);
            })
            .catch((caught) => console.error('Loading product figures failed:', caught));

        return () => {
            ignore = true;
        };
    }, [reloadKey]);

    // Choices for the category filter
    useEffect(() => {
        let ignore = false;

        getCategories()
            .then((data) => {
                if (!ignore) setCategories(data);
            })
            .catch((caught) => console.error('Loading categories failed:', caught));

        return () => {
            ignore = true;
        };
    }, []);

    const handleSearchChange = (value: string) => {
        setSearch(value);
        setPage(0);
    };

    const handleStatusFilterChange = (value: StatusFilter) => {
        setStatusFilter(value);
        setPage(0);
    };

    const handleCategoryChange = (value: string) => {
        setCategory(value);
        setPage(0);
    };

    const openStatusChange = (product: Product) => {
        setNotice(null);
        setStatusError(null);
        setPendingChange({ product, action: product.active ? 'deactivate' : 'activate' });
    };

    const confirmStatusChange = async () => {
        if (!pendingChange) return;

        const { product, action } = pendingChange;
        setSaving(true);
        setStatusError(null);

        try {
            const updated =
                action === 'activate' ? await activateProduct(product.id) : await deactivateProduct(product.id);
            setNotice(`${updated.name} was ${action === 'activate' ? 'activated' : 'deactivated'}.`);
            setPendingChange(null);
            setReloadKey((key) => key + 1);
        } catch (caught) {
            if (caught instanceof ProductNotFoundError) {
                setStatusError('This product no longer exists.');
            } else {
                console.error('Changing the product status failed:', caught);
                setStatusError('The status could not be changed. Please try again.');
            }
        } finally {
            setSaving(false);
        }
    };

    const filtering = debouncedSearch.trim() !== '' || statusFilter !== 'all' || category !== ALL_CATEGORIES;
    const categoryOptions = [
        { value: ALL_CATEGORIES, label: 'All categories' },
        ...categories.map((name) => ({ value: name, label: name })),
    ];

    return (
        <>
            <PageHeader
                title="Product Management"
                subtitle="Manage the product catalogue with dimensions and weight for storage and transport."
                actions={
                    canEdit ? (
                        <ButtonLink to="/products/new" variant="primary">
                            + Add Product
                        </ButtonLink>
                    ) : undefined
                }
            />

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}

            <section className={styles.stats} aria-label="Product figures" aria-busy={!stats && !error}>
                <StatCard
                    label="Total Products"
                    value={stats ? stats.total : '—'}
                    hint={stats ? `${stats.total - stats.active} inactive` : undefined}
                />
                <StatCard label="Active Products" value={stats ? stats.active : '—'} hint="Available for new orders" />
                <StatCard label="Categories" value={stats ? stats.categories : '—'} hint="Distinct categories" />
            </section>

            <section className={styles.filters} aria-label="Filter products">
                <div className={styles.search}>
                    <SearchInput
                        label="Search products"
                        value={search}
                        onChange={handleSearchChange}
                        placeholder="Search by SKU or name"
                    />
                </div>
                <SegmentedControl
                    label="Status"
                    options={STATUS_OPTIONS}
                    value={statusFilter}
                    onChange={handleStatusFilterChange}
                />
                <SelectField
                    label="Category"
                    options={categoryOptions}
                    value={category}
                    onChange={handleCategoryChange}
                />
            </section>

            {notice && (
                <p className={styles.notice} role="status">
                    {notice}
                </p>
            )}

            <Card
                title="Products"
                subtitle={
                    result
                        ? filtering && stats
                            ? `${result.totalItems} of ${stats.total} products`
                            : `${result.totalItems} ${result.totalItems === 1 ? 'product' : 'products'}`
                        : 'All products in the catalogue'
                }
            >
                {!error && !result && <p className={styles.message}>Loading…</p>}

                {result && result.totalItems === 0 && (
                    <p className={styles.message}>
                        {filtering ? 'No products match your search or filters.' : 'No products yet. Add the first one.'}
                    </p>
                )}

                {result && result.items.length > 0 && (
                    <>
                        <ProductTable products={result.items} onToggleActive={openStatusChange} canEdit={canEdit} />
                        <Pagination
                            page={result.page}
                            totalPages={result.totalPages}
                            totalItems={result.totalItems}
                            onPageChange={setPage}
                        />
                    </>
                )}
            </Card>

            <ProductStatusDialog
                pendingChange={pendingChange}
                saving={saving}
                error={statusError}
                onCancel={() => setPendingChange(null)}
                onConfirm={confirmStatusChange}
            />
        </>
    );
}