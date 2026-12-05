import { useEffect, useState } from 'react';
import { AccountNotFoundError, getAccount } from '../api/accountsApi';
import type { Account } from '../types';

/** Loads one account by the id from the URL. Handles invalid ids, 404 and other errors. */
export function useAccount(idParam: string | undefined) {
    const accountId = Number(idParam);
    const invalidId = !Number.isInteger(accountId) || accountId <= 0;

    const [account, setAccount] = useState<Account | null>(null);
    const [loadError, setLoadError] = useState<'not-found' | 'failed' | null>(null);

    useEffect(() => {
        if (invalidId) return;
        let ignore = false;

        getAccount(accountId)
            .then((data) => {
                if (!ignore) setAccount(data);
            })
            .catch((caught) => {
                if (caught instanceof AccountNotFoundError) {
                    if (!ignore) setLoadError('not-found');
                } else {
                    console.error('Loading the account failed:', caught);
                    if (!ignore) setLoadError('failed');
                }
            });

        return () => {
            ignore = true;
        };
    }, [accountId, invalidId]);

    return {
        accountId,
        account,
        notFound: invalidId || loadError === 'not-found',
        failed: loadError === 'failed',
    };
}