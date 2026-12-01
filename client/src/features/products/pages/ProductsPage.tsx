import { useEffect, useState } from 'react';
import { useLocation } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import StatCard from '../../../components/ui/StatCard';
import Card from '../../../components/ui/Card';
import ButtonLink from '../../../components/ui/ButtonLink';
import ProductTable from '../components/ProductTable';
import ProductStatusDialog, { type PendingProductStatusChange } from '../components/ProductStatusDialog';
import {
    activateProduct,
    deactivateProduct,
    getProducts,
    ProductNotFoundError,
} from '../api/productsApi';
import type { Product } from '../types';
import styles from './ProductsPage.module.css';

export default function ProductsPage() {
    const [products, setProducts] = useState<Product[] | null>(null);
    const [error, setError] = useState<string | null>(null);
    const location = useLocation();
    const [notice, setNotice] = useState<string | null>(
        (location.state as { notice?: string } | null)?.notice ?? null,
    );

    const [pendingChange, setPendingChange] = useState<PendingProductStatusChange | null>(null);
    const [saving, setSaving] = useState(false);
    const [statusError, setStatusError] = useState<string | null>(null);

    useEffect(() => {
        let ignore = false;

        getProducts()
            .then((data) => {
                if (!ignore) setProducts(data);
            })
            .catch((caught) => {
                console.error('Loading products failed:', caught);
                if (!ignore) setError('Products could not be loaded.');
            });

        return () => {
            ignore = true;
        };
    }, []);

    // Derived from the list on every render, so the figures always match the table
    const total = products?.length ?? 0;
    const active = products?.filter((product) => product.active).length ?? 0;
    const categories = new Set(
        (products ?? []).map((product) => product.category).filter((category) => category !== null),
    ).size;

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

            // Replace the changed product in the list; figures and table update automatically
            setProducts((current) =>
                current ? current.map((item) => (item.id === updated.id ? updated : item)) : current,
            );
            setNotice(`${updated.name} was ${action === 'activate' ? 'activated' : 'deactivated'}.`);
            setPendingChange(null);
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

    return (
        <>
            <PageHeader
                title="Product Management"
                subtitle="Manage the product catalogue with dimensions and weight for storage and transport."
                actions={
                    <ButtonLink to="/products/new" variant="primary">
                        + Add Product
                    </ButtonLink>
                }
            />

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}

            <section className={styles.stats} aria-label="Product figures" aria-busy={!products && !error}>
                <StatCard
                    label="Total Products"
                    value={products ? total : '—'}
                    hint={products ? `${total - active} inactive` : undefined}
                />
                <StatCard
                    label="Active Products"
                    value={products ? active : '—'}
                    hint="Available for new orders"
                />
                <StatCard label="Categories" value={products ? categories : '—'} hint="Distinct categories" />
            </section>

            {notice && (
                <p className={styles.notice} role="status">
                    {notice}
                </p>
            )}

            <Card title="Products" subtitle={products ? `${total} products` : 'All products in the catalogue'}>
                {!error && !products && <p className={styles.message}>Loading…</p>}

                {products && products.length === 0 && (
                    <p className={styles.message}>No products yet. Add the first one.</p>
                )}

                {products && products.length > 0 && (
                    <ProductTable products={products} onToggleActive={openStatusChange} />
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