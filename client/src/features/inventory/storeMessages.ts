import type { SnackbarMessageTemplate } from '../../hooks/useSnackbar';

/** What the snackbar says on the store pages. The detail is the store's name. */
export const STORE_MESSAGES = {
    created: (name) => ({ text: `Store "${name}" was created.`, variant: 'success' }),
    updated: (name) => ({ text: `Store "${name}" was updated.`, variant: 'success' }),
    deleted: (name) => ({ text: `Store "${name}" was deleted.`, variant: 'success' }),
    alreadyDeleted: (name) => ({ text: `Store "${name}" had already been deleted.`, variant: 'info' }),
    loadFailed: { text: 'The stores could not be loaded. Please refresh the page.', variant: 'error' },
} satisfies Record<string, SnackbarMessageTemplate>;

export type StoreMessageKey = keyof typeof STORE_MESSAGES;

/**
 * Sent along when the add and edit pages go back to the store list,
 * so the list can show the message there: navigate('/inventory', { state: storeNotice('created', name) }).
 */
export interface StoreNoticeState {
    snackbar: { key: StoreMessageKey; detail: string };
}

export function storeNotice(key: StoreMessageKey, detail: string): StoreNoticeState {
    return { snackbar: { key, detail } };
}
