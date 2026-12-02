import { useState, type ChangeEvent, type FormEvent, type ReactNode } from 'react';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import { AccountValidationError, AccountNotFoundError } from '../api/accountsApi';
import { ROLES } from '../types';
import type { AccountFormValues } from '../types';
import styles from './AccountForm.module.css';

type FormErrors = Partial<Record<keyof AccountFormValues, string>>;

interface AccountFormProps {
    initialValues: AccountFormValues;
    isNew: boolean;
    submitLabel: string;
    side: ReactNode;
    onSubmit: (values: AccountFormValues) => Promise<void>;
    onCancel: () => void;
}

function validate(values: AccountFormValues, isNew: boolean): FormErrors {
    const errors: FormErrors = {};

    if (!values.username.trim()) {
        errors.username = 'Username is required.';
    }
    if (!values.email.trim()) {
        errors.email = 'Email is required.';
    } else if (!values.email.includes('@')) {
        errors.email = 'Please enter a valid email address.';
    }
    if (isNew) {
        if (values.password.length < 8) {
            errors.password = 'Password must have at least 8 characters.';
        }
        if (!values.roleId) {
            errors.roleId = 'Please select a role.';
        }
    }

    return errors;
}

export default function AccountForm({ initialValues, isNew, submitLabel, side, onSubmit, onCancel }: AccountFormProps) {
    const [values, setValues] = useState(initialValues);
    const [errors, setErrors] = useState<FormErrors>({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);

    const update = (field: keyof AccountFormValues) => (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        setValues({ ...values, [field]: event.target.value });
    };

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        const found = validate(values, isNew);
        setErrors(found);
        if (Object.keys(found).length > 0) return;

        setSubmitting(true);
        setSubmitError(null);

        try {
            await onSubmit(values);
        } catch (caught) {
            if (caught instanceof AccountValidationError) {
                setSubmitError(caught.message);
            } else if (caught instanceof AccountNotFoundError) {
                setSubmitError('This account no longer exists.');
            } else {
                console.error('Saving the account failed:', caught);
                setSubmitError('The account could not be saved. Please try again later.');
            }
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className={styles.layout}>
            <form onSubmit={handleSubmit} noValidate>
                <Card
                    title="Information"
                    subtitle="Required fields are marked with an asterisk (*)"
                    footer={
                        <div className={styles.buttons}>
                            <Button variant="secondary" onClick={onCancel} disabled={submitting}>
                                Cancel
                            </Button>
                            <Button type="submit" disabled={submitting}>
                                {submitting ? 'Saving…' : submitLabel}
                            </Button>
                        </div>
                    }
                >
                    <div className={styles.fields}>
                        <div className={styles.row}>
                            <TextField
                                label="Username"
                                required
                                value={values.username}
                                onChange={update('username')}
                                error={errors.username}
                                placeholder="e.g. anna.berger"
                            />
                            <TextField
                                label="Email"
                                required
                                type="email"
                                value={values.email}
                                onChange={update('email')}
                                error={errors.email}
                                placeholder="name@company.com"
                            />
                        </div>

                        {isNew && (
                            <div className={styles.row}>
                                <TextField
                                    label="Password"
                                    required
                                    type="password"
                                    value={values.password}
                                    onChange={update('password')}
                                    error={errors.password}
                                    hint="At least 8 characters."
                                />
                                <div className={styles.field}>
                                    <label htmlFor="role" className={styles.label}>
                                        Role *
                                    </label>
                                    <select
                                        id="role"
                                        className={errors.roleId ? `${styles.select} ${styles.invalid}` : styles.select}
                                        value={values.roleId}
                                        onChange={update('roleId')}
                                    >
                                        <option value="">Select a role</option>
                                        {ROLES.map((role) => (
                                            <option key={role.id} value={role.id}>
                                                {role.name}
                                            </option>
                                        ))}
                                    </select>
                                    {errors.roleId && <p className={styles.error}>{errors.roleId}</p>}
                                </div>
                            </div>
                        )}

                        {submitError && (
                            <p className={styles.submitError} role="alert">
                                {submitError}
                            </p>
                        )}
                    </div>
                </Card>
            </form>

            <div className={styles.side}>{side}</div>
        </div>
    );
}
