import { useState, type ChangeEvent, type FormEvent } from 'react';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import SelectField from '../../../components/ui/SelectField';
import { AccountNotFoundError, AccountValidationError } from '../api/accountsApi';
import { ROLES } from '../types';
import type { AccountFormValues } from '../types';
import styles from './AccountForm.module.css';

type FormErrors = Partial<Record<keyof AccountFormValues, string>>;

interface AccountStatusInfo {
    title: string;
    label: string;
    hint: string;
    note: string;
}

interface AccountFormProps {
    initialValues: AccountFormValues;
    /** New accounts also need a password and a role. */
    isNew: boolean;
    submitLabel: string;
    /** Read-only status box under the fields. */
    status: AccountStatusInfo;
    onSubmit: (values: AccountFormValues) => Promise<void>;
    onCancel: () => void;
}

const ROLE_OPTIONS = [
    { value: '', label: 'Select a role' },
    ...ROLES.map((role) => ({ value: String(role.id), label: role.name })),
];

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

export default function AccountForm({ initialValues, isNew, submitLabel, status, onSubmit, onCancel }: AccountFormProps) {
    const [values, setValues] = useState(initialValues);
    const [errors, setErrors] = useState<FormErrors>({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);

    const setField = (field: keyof AccountFormValues, value: string) => {
        setValues((current) => ({ ...current, [field]: value }));
        // The user is fixing this field, so its old error no longer applies
        setErrors((current) => ({ ...current, [field]: undefined }));
    };

    const update = (field: keyof AccountFormValues) => (event: ChangeEvent<HTMLInputElement>) =>
        setField(field, event.target.value);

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
        <form className={styles.form} onSubmit={handleSubmit} noValidate>
            <Card
                title="Account Information"
                footer={
                    <>
                        <span>Fields marked with * are required.</span>
                        <div className={styles.buttons}>
                            <Button variant="secondary" onClick={onCancel} disabled={submitting}>
                                Cancel
                            </Button>
                            <Button type="submit" disabled={submitting}>
                                {submitting ? 'Saving…' : submitLabel}
                            </Button>
                        </div>
                    </>
                }
            >
                <div className={styles.fields}>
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

                    {isNew && (
                        <>
                            <TextField
                                label="Password"
                                required
                                type="password"
                                autoComplete="new-password"
                                value={values.password}
                                onChange={update('password')}
                                error={errors.password}
                                hint="At least 8 characters."
                            />
                            <SelectField
                                label="Role"
                                required
                                options={ROLE_OPTIONS}
                                value={values.roleId}
                                onChange={(value) => setField('roleId', value)}
                                error={errors.roleId}
                            />
                        </>
                    )}

                    <div>
                        <p className={styles.statusTitle}>{status.title}</p>
                        <div className={styles.statusBox}>
                            <span className={styles.statusValue}>{status.label}</span>
                            <span className={styles.statusHint}>{status.hint}</span>
                        </div>
                        <p className={styles.statusNote}>{status.note}</p>
                    </div>

                    {submitError && (
                        <p className={styles.submitError} role="alert">
                            {submitError}
                        </p>
                    )}
                </div>
            </Card>
        </form>
    );
}