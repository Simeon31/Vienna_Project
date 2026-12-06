import Table from '../../../components/ui/Table';
import Badge from '../../../components/ui/Badge';
import Button from '../../../components/ui/Button';
import ButtonLink from '../../../components/ui/ButtonLink';
import type { Product } from '../types';
import styles from './ProductTable.module.css';

interface ProductTableProps {
    /** Products to show, in the given order. */
    products: Product[];
    /** Called when the user clicks Activate or Deactivate in a row. */
    onToggleActive: (product: Product) => void;
    /** False hides Edit, Activate and Deactivate, e.g. for employees. */
    canEdit: boolean;
}

const numberFormat = new Intl.NumberFormat('en-US', { maximumFractionDigits: 2 });

export default function ProductTable({ products, onToggleActive, canEdit }: ProductTableProps) {
    return (
        <Table>
            <thead>
            <tr>
                <th scope="col">Product</th>
                <th scope="col">Category</th>
                <th scope="col">Dimensions (L × W × H)</th>
                <th scope="col" className={styles.number}>Weight</th>
                <th scope="col" className={styles.number}>Volume</th>
                <th scope="col">Status</th>
                <th scope="col">
                    <span className="visually-hidden">Actions</span>
                </th>
            </tr>
            </thead>
            <tbody>
            {products.map((product) => (
                <tr key={product.id} className={product.active ? undefined : styles.inactive}>
                    <td>
                        <span className={styles.name}>{product.name}</span>
                        <span className={styles.sku}>{product.sku}</span>
                    </td>
                    <td>{product.category ?? '—'}</td>
                    <td className={styles.nowrap}>
                        {numberFormat.format(product.lengthCm)} × {numberFormat.format(product.widthCm)} ×{' '}
                        {numberFormat.format(product.heightCm)} cm
                    </td>
                    <td className={styles.number}>{numberFormat.format(product.weightKg)} kg</td>
                    <td className={styles.number}>{numberFormat.format(product.volumeM3 * 1000)} L</td>
                    <td>
                        <Badge variant={product.active ? 'success' : 'neutral'}>
                            {product.active ? 'Active' : 'Inactive'}
                        </Badge>
                    </td>
                    <td>
                        {canEdit && (
                            <div className={styles.actions}>
                                <ButtonLink
                                    to={`/products/${product.id}/edit`}
                                    variant="text"
                                    aria-label={`Edit ${product.name}`}
                                >
                                    Edit
                                </ButtonLink>
                                <Button
                                    variant="text"
                                    onClick={() => onToggleActive(product)}
                                    aria-label={`${product.active ? 'Deactivate' : 'Activate'} ${product.name}`}
                                >
                                    {product.active ? 'Deactivate' : 'Activate'}
                                </Button>
                            </div>
                        )}
                    </td>
                </tr>
            ))}
            </tbody>
        </Table>
    );
}