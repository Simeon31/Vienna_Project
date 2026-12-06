import { useState, type FormEvent } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import { InvalidCredentialsError } from '../api/authApi';
import { useAuth } from '../useAuth';
import styles from './LoginPage.module.css';

export default function LoginPage() {
    const { user, login } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();
    // Back to the page the user wanted to open before being sent to the login
    const from = (location.state as { from?: string } | null)?.from ?? '/';

    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    if (user) {
        return <Navigate to={from} replace />;
    }

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        if (!username.trim() || !password) {
            setError('Please enter your username and password.');
            return;
        }

        setSubmitting(true);
        setError(null);

        try {
            await login(username.trim(), password);
            navigate(from, { replace: true });
        } catch (caught) {
            if (caught instanceof InvalidCredentialsError) {
                setError('Invalid username or password.');
            } else {
                console.error('Login failed:', caught);
                setError('Login is not possible right now. Please try again later.');
            }
            setSubmitting(false);
        }
    };

    return (
        <main className={styles.page}>
            <div className={styles.box}>
                <div className={styles.brand}>
                    <strong>DNO</strong>
                    <span>Distribution Network Optimizer</span>
                </div>

                <form onSubmit={handleSubmit} noValidate>
                    <Card
                        title="Sign in"
                        subtitle="Use the account your admin created for you."
                        footer={
                            <div className={styles.actions}>
                                <Button type="submit" disabled={submitting}>
                                    {submitting ? 'Signing in…' : 'Sign in'}
                                </Button>
                            </div>
                        }
                    >
                        <div className={styles.fields}>
                            <TextField
                                label="Username"
                                required
                                autoComplete="username"
                                value={username}
                                onChange={(event) => setUsername(event.target.value)}
                            />
                            <TextField
                                label="Password"
                                required
                                type="password"
                                autoComplete="current-password"
                                value={password}
                                onChange={(event) => setPassword(event.target.value)}
                            />
                            {error && (
                                <p className={styles.error} role="alert">
                                    {error}
                                </p>
                            )}
                        </div>
                    </Card>
                </form>
            </div>
        </main>
    );
}