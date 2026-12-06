import { useCallback, useRef, useState } from 'react';
import type { ActiveSnackbarMessage, SnackbarMessage } from '../components/ui/Snackbar';

/** A fixed message */
export type SnackbarMessageTemplate = SnackbarMessage | ((detail: string) => SnackbarMessage);

/**
 * Connects a page to the Snackbar. The page passes its own messages, so every page decides its own texts:
 */
export function useSnackbar<M extends Record<string, SnackbarMessageTemplate>>(messages: M) {
    const [message, setMessage] = useState<ActiveSnackbarMessage | null>(null);
    const nextId = useRef(0);

    // Define the messages outside the component, so show stays the same between renders
    const show = useCallback(
        (key: keyof M, detail = '') => {
            const template: SnackbarMessageTemplate = messages[key];
            const resolved: SnackbarMessage = typeof template === 'function' ? template(detail) : template;
            nextId.current += 1;
            setMessage({ ...resolved, id: nextId.current });
        },
        [messages],
    );

    const hide = useCallback(() => setMessage(null), []);

    return { show, hide, props: { message, onClose: hide } };
}
