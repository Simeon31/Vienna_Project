import { useEffect } from 'react';
import styles from './Snackbar.module.css';

export type SnackbarVariant = 'success' | 'error' | 'info';

/** One message as the page that uses the snackbar defines it. */
export interface SnackbarMessage {
    text: string;
    variant?: SnackbarVariant;
}

/** A message that is currently shown. The id makes the same text shown twice count as a new message. */
export interface ActiveSnackbarMessage extends SnackbarMessage {
    id: number;
}

interface SnackbarProps {
    message: ActiveSnackbarMessage | null;
    onClose: () => void;
    /** How long a message stays, in milliseconds. */
    duration?: number;
}

const DEFAULT_DURATION_MS = 4000;

/**
 * Short feedback in the top right corner of the screen.
 */
export default function Snackbar({ message, onClose, duration = DEFAULT_DURATION_MS }: SnackbarProps) {
    const variant = message?.variant ?? 'info';
    const visibleFor = variant === 'error' ? duration * 2 : duration;

    useEffect(() => {
        if (!message) return;
        const timer = window.setTimeout(onClose, visibleFor);
        return () => window.clearTimeout(timer);
        // Restart the timer only for a new message
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [message?.id, visibleFor]);

    // The live region stays in the page, so screen readers notice when a message appears in it
    return (
        <div className={styles.region} role={variant === 'error' ? 'alert' : 'status'} aria-live="polite">
            {message && (
                <div key={message.id} className={`${styles.snackbar} ${styles[variant]}`}>
                    <span className={styles.text}>{message.text}</span>
                    <button type="button" className={styles.close} onClick={onClose} aria-label="Dismiss message">
                        ×
                    </button>
                </div>
            )}
        </div>
    );
}
