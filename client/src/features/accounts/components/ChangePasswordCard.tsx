import { useState, type FormEvent } from 'react';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import { AccountNotFoundError, AccountValidationError, changePassword } from '../api/accountsApi';
import styles from './AccountForm.module.css';

interface ChangePasswordCardProps {
    accountId: number;
    username: string;
}

const MIN_PASSWORD_LENGTH = 8;

/** Lets an admin set a new password for an account, e.g. when someone forgot theirs. */
export default function ChangePasswordCard({ accountId, username }: ChangePasswordCardProps) {
    const [password, setPassword] = useState('');
    const [confirmation, setConfirmation] = useState('');
    const [errors, setErrors] = useState<{ password?: string; confirmation?: string }>({});
    const [saving, setSaving] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [notice, setNotice] = useState<string | null>(null);

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        const found: { password?: string; confirmation?: string } = {};
        if (password.length < MIN_PASSWORD_LENGTH) {
            found.password = `Password must have at least ${MIN_PASSWORD_LENGTH} characters.`;
        } else if (confirmation !== password) {
            found.confirmation = 'The passwords do not match.';
        }
        setErrors(found);
        if (Object.keys(found).length > 0) return;

        setSaving(true);
        setSubmitError(null);
        setNotice(null);

        try {
            await changePassword(accountId, password);
            setPassword('');
            setConfirmation('');
            setNotice(`The password of ${username} was changed.`);
        } catch (caught) {
            if (caught instanceof AccountValidationError) {
                setSubmitError(caught.message);
            } else if (caught instanceof AccountNotFoundError) {
                setSubmitError('This account no longer exists.');
            } else {
                console.error('Changing the password failed:', caught);
                setSubmitError('The password could not be changed. Please try again later.');
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <form className={styles.form} onSubmit={handleSubmit} noValidate>
            <Card
                title="Reset Password"
                subtitle="Set a new password, e.g. when someone forgot theirs."
                footer={
                    <>
                        <span>The old password stops working right away.</span>
                        <div className={styles.buttons}>
                            <Button type="submit" disabled={saving}>
                                {saving ? 'Saving…' : 'Change Password'}
                            </Button>
                        </div>
                    </>
                }
            >
                <div className={styles.fields}>
                    <TextField
                        label="New Password"
                        required
                        type="password"
                        autoComplete="new-password"
                        value={password}
                        onChange={(event) => {
                            setPassword(event.target.value);
                            setErrors((current) => ({ ...current, password: undefined }));
                        }}
                        error={errors.password}
                        hint="At least 8 characters."
                    />
                    <TextField
                        label="Confirm Password"
                        required
                        type="password"
                        autoComplete="new-password"
                        value={confirmation}
                        onChange={(event) => {
                            setConfirmation(event.target.value);
                            setErrors((current) => ({ ...current, confirmation: undefined }));
                        }}
                        error={errors.confirmation}
                    />

                    {notice && (
                        <p className={styles.notice} role="status">
                            {notice}
                        </p>
                    )}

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