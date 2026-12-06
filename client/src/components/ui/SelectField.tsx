import { useId, type SelectHTMLAttributes } from 'react';
import styles from './SelectField.module.css';

interface SelectFieldProps extends Omit<SelectHTMLAttributes<HTMLSelectElement>, 'id' | 'onChange'> {
    /** Visible label above the field. */
    label: string;
    /** Choices from top to bottom. */
    options: { value: string; label: string }[];
    /** Called with the value of the chosen option. */
    onChange: (value: string) => void;
    /** Error message shown under the field. */
    error?: string;
}

/** Labelled native select, e.g. for filters with many or changing options. */
export default function SelectField({ label, options, onChange, error, required, className, ...rest }: SelectFieldProps) {
    const id = useId();
    const errorId = `${id}-error`;
    const selectClasses = [styles.select, error ? styles.invalid : undefined, className].filter(Boolean).join(' ');

    return (
        <div className={styles.field}>
            <label htmlFor={id} className={styles.label}>
                {label}
                {required && ' *'}
            </label>
            <select
                id={id}
                className={selectClasses}
                required={required}
                aria-invalid={error ? true : undefined}
                aria-describedby={error ? errorId : undefined}
                onChange={(event) => onChange(event.target.value)}
                {...rest}
            >
                {options.map((option) => (
                    <option key={option.value} value={option.value}>
                        {option.label}
                    </option>
                ))}
            </select>
            {error && (
                <p id={errorId} className={styles.error}>
                    {error}
                </p>
            )}
        </div>
    );
}