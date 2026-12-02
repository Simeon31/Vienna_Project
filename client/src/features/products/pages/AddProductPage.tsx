import { useNavigate } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import ProductForm from '../components/ProductForm';
import { createProduct } from '../api/productsApi';
import type { ProductFormValues, ProductInput } from '../types';

const EMPTY_VALUES: ProductFormValues = {
    sku: '',
    name: '',
    category: '',
    lengthCm: '',
    widthCm: '',
    heightCm: '',
    weightKg: '',
};

export default function AddProductPage() {
    const navigate = useNavigate();

    const handleCreate = async (input: ProductInput) => {
        const created = await createProduct(input);
        navigate('/products', { state: { notice: `${created.name} was created.` } });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Products', to: '/products' }, { label: 'Add Product' }]} />
            <PageHeader
                title="Add Product"
                subtitle="Add a new product to the catalogue."
                actions={
                    <ButtonLink to="/products">
                        <span aria-hidden="true">←</span> Back to Products
                    </ButtonLink>
                }
            />
            <ProductForm
                initialValues={EMPTY_VALUES}
                submitLabel="Add Product"
                status={{
                    title: 'Product Status',
                    label: 'Active',
                    hint: 'Set automatically',
                    note: 'New products are automatically created with Active status.',
                }}
                onSubmit={handleCreate}
                onCancel={() => navigate('/products')}
            />
        </>
    );
}