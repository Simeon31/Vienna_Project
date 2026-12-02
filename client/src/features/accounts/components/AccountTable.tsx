import Table from '../../../components/ui/Table';
import Badge from '../../../components/ui/Badge';
import Button from '../../../components/ui/Button';
import ButtonLink from '../../../components/ui/ButtonLink';
import { ADMIN_ROLE_ID, getRoleName } from '../types';
import type { Account } from '../types';
import styles from './AccountTable.module.css';

interface AccountTableProps {
    accounts: Account[];
    onToggleActive: (account: Account) => void;
}

export default function AccountTable({ accounts, onToggleActive }: AccountTableProps) {
    return (
        <Table>
            <thead>
            <tr>
                <th scope="col">Account</th>
                <th scope="col">Role</th>
                <th scope="col">Status</th>
                <th scope="col">
                    <span className="visually-hidden">Actions</span>
                </th>
            </tr>
            </thead>
            <tbody>
            {accounts.map((account) => (
                <tr key={account.id} className={account.active ? undefined : styles.inactive}>
                    <td>
                        <span className={styles.name}>{account.username}</span>
                        <span className={styles.email}>{account.email}</span>
                    </td>
                    <td>{getRoleName(account.roleId)}</td>
                    <td>
                        <Badge variant={account.active ? 'success' : 'neutral'}>
                            {account.active ? 'Active' : 'Inactive'}
                        </Badge>
                    </td>
                    <td>
                        <div className={styles.actions}>
                            <ButtonLink to={`/accounts/${account.id}/edit`} variant="text">
                                Edit
                            </ButtonLink>
                            <ButtonLink to={`/accounts/${account.id}/access`} variant="text">
                                Role & Access
                            </ButtonLink>
                            {account.roleId !== ADMIN_ROLE_ID && (
                                <ButtonLink to={`/accounts/${account.id}/warehouses`} variant="text">
                                    Warehouses
                                </ButtonLink>
                            )}
                            <Button variant="text" onClick={() => onToggleActive(account)}>
                                {account.active ? 'Deactivate' : 'Activate'}
                            </Button>
                        </div>
                    </td>
                </tr>
            ))}
            </tbody>
        </Table>
    );
}
