import { useId, type SelectHTMLAttributes } from 'react';
import styles from './SelectField.module.css';

interface SelectFieldProps extends Omit<SelectHTMLAttributes<HTMLSelectElement>, 'id' | 'onChange'> {
    /** Visible label above the field. */
    label: string;
    /** Choices from top to bottom. */
    options: { value: string; label: string }[];
    /** Called with the value of the chosen option. */
    onChange: (value: string) => void;
}

/** Labelled native select, e.g. for filters with many or changing options. */
export default function SelectField({ label, options, onChange, className, ...rest }: SelectFieldProps) {
    const id = useId();
    const selectClasses = [styles.select, className].filter(Boolean).join(' ');

    return (
        <div className={styles.field}>
            <label htmlFor={id} className={styles.label}>
                {label}
            </label>
            <select id={id} className={selectClasses} onChange={(event) => onChange(event.target.value)} {...rest}>
                {options.map((option) => (
                    <option key={option.value} value={option.value}>
                        {option.label}
                    </option>
                ))}
            </select>
        </div>
    );
}