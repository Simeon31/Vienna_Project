import { useNavigate } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import StoreForm, { type StoreFormValues } from '../components/StoreForm';
import { createStore } from '../api/storeAPI';
import { storeNotice } from '../storeMessages';
import type { StoreInput } from '../types';

const EMPTY_VALUES: StoreFormValues = {
    name: '',
    address: '',
    city: '',
    warehouseId: '',
    capacityM3: '',
    latitude: '',
    longitude: '',
};

export default function AddStorePage() {
    const navigate = useNavigate();

    const handleCreate = async (input: StoreInput) => {
        const created = await createStore(input);
        navigate('/inventory', { state: storeNotice('created', created.name) });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Stores', to: '/inventory' }, { label: 'Add Store' }]} />
            <PageHeader
                title="Add Store"
                subtitle="Register a new store location and the warehouse that supplies it."
                actions={
                    <ButtonLink to="/inventory">
                        <span aria-hidden="true">←</span> Back to Stores
                    </ButtonLink>
                }
            />
            <StoreForm
                initialValues={EMPTY_VALUES}
                submitLabel="Add Store"
                onSubmit={handleCreate}
                onCancel={() => navigate('/inventory')}
            />
        </>
    );
}
