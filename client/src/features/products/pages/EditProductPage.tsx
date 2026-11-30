import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import ProductForm from '../components/ProductForm';
import { updateProduct } from '../api/productsApi';
import { useProduct } from '../hooks/useProduct';
import type { Product, ProductFormValues, ProductInput } from '../types';
import styles from './EditProductPage.module.css';

function toFormValues(product: Product): ProductFormValues {
    return {
        sku: product.sku,
        name: product.name,
        category: product.category ?? '',
        lengthCm: String(product.lengthCm),
        widthCm: String(product.widthCm),
        heightCm: String(product.heightCm),
        weightKg: String(product.weightKg),
    };
}

export default function EditProductPage() {
    const { id } = useParams();
    const { productId, product, notFound, failed } = useProduct(id);
    const navigate = useNavigate();

    const handleUpdate = async (input: ProductInput) => {
        const updated = await updateProduct(productId, input);
        navigate('/products', { state: { notice: `${updated.name} was updated.` } });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Products', to: '/products' }, { label: 'Edit Product' }]} />
            <PageHeader
                title="Edit Product"
                subtitle="Update an existing product's information."
                actions={
                    <ButtonLink to="/products">
                        <span aria-hidden="true">←</span> Back to Products
                    </ButtonLink>
                }
            />

            {notFound && (
                <p className={styles.message} role="alert">
                    This product does not exist.
                </p>
            )}

            {failed && (
                <p className={styles.message} role="alert">
                    The product could not be loaded. Please try again later.
                </p>
            )}

            {!notFound && !failed && !product && <p className={styles.message}>Loading…</p>}

            {product && (
                <ProductForm
                    key={product.id}
                    initialValues={toFormValues(product)}
                    submitLabel="Save Changes"
                    status={{
                        title: 'Current Product Status',
                        label: product.active ? 'Active' : 'Inactive',
                        hint: 'Read-only',
                        note: 'Product activation and deactivation are managed from the Products overview.',
                    }}
                    onSubmit={handleUpdate}
                    onCancel={() => navigate('/products')}
                />
            )}
        </>
    );
}