import { useNavigate, useParams } from 'react-router';
import Breadcrumb from '../../../components/ui/Breadcrumb';
import PageHeader from '../../../components/ui/PageHeader';
import ButtonLink from '../../../components/ui/ButtonLink';
import StoreForm, { type StoreFormValues } from '../components/StoreForm';
import { updateStore } from '../api/storeAPI';
import { useStore } from '../hooks/useStore';
import { storeNotice } from '../storeMessages';
import type { Store, StoreInput } from '../types';
import styles from './EditStorePage.module.css';

function toFormValues(store: Store): StoreFormValues {
    return {
        name: store.name,
        address: store.address,
        city: store.city,
        warehouseId: store.warehouseId,
        capacityM3: String(store.capacityM3),
        latitude: String(store.latitude),
        longitude: String(store.longitude),
    };
}

export default function EditStorePage() {
    const { id } = useParams();
    const { storeId, store, notFound, failed } = useStore(id);
    const navigate = useNavigate();

    const handleUpdate = async (input: StoreInput) => {
        const updated = await updateStore(storeId, input);
        navigate('/inventory', { state: storeNotice('updated', updated.name) });
    };

    return (
        <>
            <Breadcrumb items={[{ label: 'Stores', to: '/inventory' }, { label: 'Edit Store' }]} />
            <PageHeader
                title="Edit Store"
                subtitle="Update an existing store's information."
                actions={
                    <ButtonLink to="/inventory">
                        <span aria-hidden="true">←</span> Back to Stores
                    </ButtonLink>
                }
            />

            {notFound && (
                <p className={styles.message} role="alert">
                    This store does not exist.
                </p>
            )}

            {failed && (
                <p className={styles.message} role="alert">
                    The store could not be loaded. Please try again later.
                </p>
            )}

            {!notFound && !failed && !store && <p className={styles.message}>Loading…</p>}

            {store && (
                <StoreForm
                    key={store.id}
                    initialValues={toFormValues(store)}
                    submitLabel="Save Changes"
                    footerNote="Updated store details will be saved."
                    onSubmit={handleUpdate}
                    onCancel={() => navigate('/inventory')}
                />
            )}
        </>
    );
}
