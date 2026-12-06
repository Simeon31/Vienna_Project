import { useEffect, useState } from 'react';
import { StoreNotFoundError, getStore } from '../api/storeAPI';
import type { Store } from '../types';

/** Loads one store by the id from the URL. Handles invalid ids, 404 and other errors. */
export function useStore(idParam: string | undefined) {
    const storeId = Number(idParam);
    const invalidId = !Number.isInteger(storeId) || storeId <= 0;

    const [store, setStore] = useState<Store | null>(null);
    const [loadError, setLoadError] = useState<'not-found' | 'failed' | null>(null);

    useEffect(() => {
        if (invalidId) return;
        let ignore = false;

        getStore(storeId)
            .then((data) => {
                if (!ignore) setStore(data);
            })
            .catch((caught) => {
                if (ignore) return;
                if (!(caught instanceof StoreNotFoundError)) console.error('Loading the store failed:', caught);
                setLoadError(caught instanceof StoreNotFoundError ? 'not-found' : 'failed');
            });

        return () => {
            ignore = true;
        };
    }, [storeId, invalidId]);

    return {
        storeId,
        store,
        notFound: invalidId || loadError === 'not-found',
        failed: loadError === 'failed',
    };
}
