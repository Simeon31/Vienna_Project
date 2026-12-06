import { useEffect, useMemo, useState } from 'react';
import { useLocation, useNavigate } from 'react-router';
import PageHeader from '../../../components/ui/PageHeader';
import Button from '../../../components/ui/Button';
import ButtonLink from '../../../components/ui/ButtonLink';
import Table from '../../../components/ui/Table';
import Snackbar from '../../../components/ui/Snackbar';
import { useSnackbar } from '../../../hooks/useSnackbar';
import { useAuth } from '../../auth/useAuth';
import { canChangeStores } from '../../auth/access';
import { getWarehouses } from '../../warehouses/api/warehousesApi';
import type { Warehouse } from '../../warehouses/types';
import { deleteStore, getStores, StoreInUseError, StoreNotFoundError } from '../api/storeAPI';
import { STORE_MESSAGES, type StoreNoticeState } from '../storeMessages';
import type { Store } from '../types';
import styles from './StorePage.module.css';

export default function StorePage() {
    const { user } = useAuth();
    const canEdit = user !== null && canChangeStores(user);
    const [stores, setStores] = useState<Store[] | null>(null);
    const [storesLoadError, setStoresLoadError] = useState<string | null>(null);
    const [search, setSearch] = useState('');
    const [viewingStore, setViewingStore] = useState<Store | null>(null);
    const [deletingStore, setDeletingStore] = useState<Store | null>(null);
    const [deleting, setDeleting] = useState(false);
    const [deleteError, setDeleteError] = useState<string | null>(null);
    const [warehouses, setWarehouses] = useState<Warehouse[] | null>(null);
    const snackbar = useSnackbar(STORE_MESSAGES);
    const showSnackbar = snackbar.show;
    const location = useLocation();
    const navigate = useNavigate();

    // The add and edit pages come back here with a message to show
    useEffect(() => {
        const notice = (location.state as StoreNoticeState | null)?.snackbar;
        if (!notice) return;

        showSnackbar(notice.key, notice.detail);
        // Forget it, so a page refresh or going back doesn't show it again
        navigate(location.pathname, { replace: true, state: null });
    }, [location.state, location.pathname, navigate, showSnackbar]);

    useEffect(() => {
        let ignore = false;

        getStores()
            .then((loaded) => {
                if (!ignore) setStores(loaded);
            })
            .catch((caught) => {
                console.error('Loading stores failed:', caught);
                if (ignore) return;
                setStoresLoadError('The stores could not be loaded.');
                showSnackbar('loadFailed');
            });

        // Only for showing warehouse names, so a failure just leaves the ids visible
        getWarehouses()
            .then((loaded) => {
                if (!ignore) setWarehouses(loaded);
            })
            .catch((caught) => console.error('Loading warehouses failed:', caught));

        return () => {
            ignore = true;
        };
    }, [showSnackbar]);

    const warehouseNames = useMemo(
        () => new Map((warehouses ?? []).map((warehouse) => [String(warehouse.id), warehouse.name])),
        [warehouses],
    );

    /** The warehouse's name, or its ID while loading or when it no longer exists. */
    const warehouseLabel = (warehouseId: string) =>
        warehouseNames.get(warehouseId) ?? `Warehouse #${warehouseId}`;

    const visibleStores = useMemo(() => {
        const query = search.trim().toLowerCase();
        if (!stores) return [];
        if (!query) return stores;

        return stores.filter((store) =>
            [store.name, store.address, store.city, warehouseNames.get(store.warehouseId) ?? '', store.warehouseId]
                .join(' ')
                .toLowerCase()
                .includes(query),
        );
    }, [search, stores, warehouseNames]);

    const closeDeleteDialog = () => {
        if (deleting) return;
        setDeletingStore(null);
        setDeleteError(null);
    };

    const confirmDelete = async () => {
        if (!deletingStore) return;

        setDeleting(true);
        setDeleteError(null);
        try {
            await deleteStore(deletingStore.id);
            setStores((current) => (current ?? []).filter((store) => store.id !== deletingStore.id));
            setDeleting(false);
            setDeletingStore(null);
            showSnackbar('deleted', deletingStore.name);
        } catch (caught) {
            setDeleting(false);
            if (caught instanceof StoreNotFoundError) {
                // Someone else already deleted it, so drop it from the list and close the dialog
                setStores((current) => (current ?? []).filter((store) => store.id !== deletingStore.id));
                setDeletingStore(null);
                showSnackbar('alreadyDeleted', deletingStore.name);
                return;
            }
            if (caught instanceof StoreInUseError) {
                setDeleteError(caught.message);
                return;
            }
            console.error('Deleting the store failed:', caught);
            setDeleteError('The store could not be deleted. Please try again.');
        }
    };

    return (
        <>
            <PageHeader
                title="Store Management"
                subtitle="Add and manage store locations."
                actions={
                    canEdit ? (
                        <ButtonLink to="/inventory/new" variant="primary">
                            + Add Store
                        </ButtonLink>
                    ) : undefined
                }
            />

            <section className={styles.tableCard} aria-labelledby="store-list-title">
                <div className={styles.toolbar}>
                    <div>
                        <h2 id="store-list-title">Stores</h2>
                        <p>{stores === null ? 'Loading...' : `${visibleStores.length} records`}</p>
                    </div>
                    <div className={styles.filters}>
                        <label className={styles.searchLabel}>
                            <span className={styles.visuallyHidden}>Search stores</span>
                            <input
                                type="search"
                                value={search}
                                onChange={(event) => setSearch(event.target.value)}
                                placeholder="Search stores..."
                            />
                        </label>
                    </div>
                </div>

                <div className={styles.tableWrap}>
                    <Table>
                        <thead>
                            <tr>
                                <th>Store</th>
                                <th>Location</th>
                                <th>Warehouse</th>
                                <th>Capacity (m³)</th>
                                <th><span className={styles.visuallyHidden}>Actions</span></th>
                            </tr>
                        </thead>
                        <tbody>
                            {visibleStores.map((store) => (
                                <tr key={store.id}>
                                    <td>
                                        <strong>{store.name}</strong>
                                    </td>
                                    <td>{store.address}, {store.city}</td>
                                    <td>{warehouseLabel(store.warehouseId)}</td>
                                    <td>{store.capacityM3.toLocaleString()}</td>
                                    <td>
                                        <div className={styles.actions}>
                                            <Button variant="text" onClick={() => setViewingStore(store)}>
                                                View
                                            </Button>
                                            {canEdit && (
                                                <>
                                                    <ButtonLink variant="text" to={`/inventory/${store.id}/edit`}>
                                                        Edit
                                                    </ButtonLink>
                                                    <Button variant="text" onClick={() => setDeletingStore(store)}>
                                                        Delete
                                                    </Button>
                                                </>
                                            )}
                                        </div>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </Table>
                    {storesLoadError && (
                        <p className={styles.emptyState} role="alert">{storesLoadError}</p>
                    )}
                    {stores !== null && visibleStores.length === 0 && (
                        <p className={styles.emptyState}>
                            {stores.length === 0 ? 'No stores yet.' : 'No stores match your search.'}
                        </p>
                    )}
                </div>
            </section>

            {viewingStore && (
                <div className={styles.modalBackdrop} role="presentation" onClick={() => setViewingStore(null)}>
                    <section
                        className={styles.modal}
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="store-modal-title"
                        onClick={(event) => event.stopPropagation()}
                    >
                        <div className={styles.sectionHeader}>
                            <div>
                                <h2 id="store-modal-title">{viewingStore.name}</h2>
                                <p>Store details</p>
                            </div>
                            <button
                                className={styles.closeButton}
                                type="button"
                                onClick={() => setViewingStore(null)}
                                aria-label="Close store details"
                            >
                                ×
                            </button>
                        </div>
                        <dl className={styles.details}>
                            <div><dt>Address</dt><dd>{viewingStore.address}</dd></div>
                            <div><dt>City</dt><dd>{viewingStore.city}</dd></div>
                            <div><dt>Warehouse</dt><dd>{warehouseLabel(viewingStore.warehouseId)}</dd></div>
                            <div><dt>Capacity</dt><dd>{viewingStore.capacityM3.toLocaleString()} m³</dd></div>
                            <div>
                                <dt>Coordinates</dt>
                                <dd>{viewingStore.latitude}, {viewingStore.longitude}</dd>
                            </div>
                        </dl>
                    </section>
                </div>
            )}

            {deletingStore && (
                <div className={styles.modalBackdrop} role="presentation" onClick={closeDeleteDialog}>
                    <section
                        className={styles.modal}
                        role="alertdialog"
                        aria-modal="true"
                        aria-labelledby="delete-store-title"
                        aria-describedby="delete-store-description"
                        onClick={(event) => event.stopPropagation()}
                    >
                        <div className={styles.sectionHeader}>
                            <div>
                                <h2 id="delete-store-title">Delete store?</h2>
                                <p id="delete-store-description">
                                    This permanently deletes <strong>{deletingStore.name}</strong>. It cannot be undone.
                                </p>
                            </div>
                            <button
                                className={styles.closeButton}
                                type="button"
                                onClick={closeDeleteDialog}
                                aria-label="Close delete confirmation"
                            >
                                ×
                            </button>
                        </div>
                        {deleteError && (
                            <p className={styles.submitError} role="alert">{deleteError}</p>
                        )}
                        <div className={styles.modalActions}>
                            <Button variant="secondary" onClick={closeDeleteDialog} disabled={deleting}>
                                {deleteError ? 'Close' : 'Cancel'}
                            </Button>
                            {!deleteError && (
                                <Button variant="danger" onClick={confirmDelete} disabled={deleting}>
                                    {deleting ? 'Deleting...' : 'Delete store'}
                                </Button>
                            )}
                        </div>
                    </section>
                </div>
            )}

            <Snackbar {...snackbar.props} />
        </>
    );
}
