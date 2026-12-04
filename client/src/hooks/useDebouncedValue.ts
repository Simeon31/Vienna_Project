import { useEffect, useState } from 'react';

/** Returns the value only after it has stopped changing for `delayMs`, e.g. while someone is typing. */
export function useDebouncedValue<T>(value: T, delayMs: number): T {
    const [debounced, setDebounced] = useState(value);

    useEffect(() => {
        const timer = setTimeout(() => setDebounced(value), delayMs);
        // A new keystroke cancels the pending update
        return () => clearTimeout(timer);
    }, [value, delayMs]);

    return debounced;
}