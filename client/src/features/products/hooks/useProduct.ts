import { useEffect, useState } from 'react';
import { ProductNotFoundError, getProduct } from '../api/productsApi';
import type { Product } from '../types';

/** Loads one product by the id from the URL. Handles invalid ids, 404 and other errors. */
export function useProduct(idParam: string | undefined) {
    const productId = Number(idParam);
    const invalidId = !Number.isInteger(productId) || productId <= 0;

    const [product, setProduct] = useState<Product | null>(null);
    const [loadError, setLoadError] = useState<'not-found' | 'failed' | null>(null);

    useEffect(() => {
        if (invalidId) return;
        let ignore = false;

        getProduct(productId)
            .then((data) => {
                if (!ignore) setProduct(data);
            })
            .catch((caught) => {
                if (caught instanceof ProductNotFoundError) {
                    if (!ignore) setLoadError('not-found');
                } else {
                    console.error('Loading the product failed:', caught);
                    if (!ignore) setLoadError('failed');
                }
            });

        return () => {
            ignore = true;
        };
    }, [productId, invalidId]);

    return {
        productId,
        product,
        notFound: invalidId || loadError === 'not-found',
        failed: loadError === 'failed',
    };
}