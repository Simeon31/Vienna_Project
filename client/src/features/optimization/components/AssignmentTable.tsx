import Table from '../../../components/ui/Table';
import { formatEuro, formatKg, formatKm } from '../plan';
import type { Assignment } from '../types';
import styles from './AssignmentTable.module.css';

interface AssignmentTableProps {
    /** Plan lines to show, one per order. */
    assignments: Assignment[];
    /** Rates the costs were calculated with; explained under the table. */
    costPerKm: number;
    costPerTonneKm: number;
}

const rateFormat = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'EUR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 4,
});

export default function AssignmentTable({ assignments, costPerKm, costPerTonneKm }: AssignmentTableProps) {
    return (
        <>
            <Table>
                <thead>
                <tr>
                    <th scope="col">Order</th>
                    <th scope="col">Store</th>
                    <th scope="col">Warehouse</th>
                    <th scope="col" className={styles.number}>Distance</th>
                    <th scope="col" className={styles.number}>Weight</th>
                    <th scope="col" className={styles.number}>Transport Cost</th>
                </tr>
                </thead>
                <tbody>
                {assignments.map((assignment) => (
                    <tr key={assignment.orderId}>
                        <td className={styles.order}>{assignment.orderId}</td>
                        <td>{assignment.storeName}</td>
                        <td>{assignment.warehouseName}</td>
                        <td className={styles.number}>{formatKm(assignment.distanceKm)}</td>
                        <td className={styles.number}>{formatKg(assignment.weightKg)}</td>
                        <td className={styles.number}>
                            <span
                                className={styles.breakdown}
                                title="Distance cost + weight cost"
                            >
                                {formatEuro(assignment.distanceCost)} + {formatEuro(assignment.weightCost)} ={' '}
                            </span>
                            <strong>{formatEuro(assignment.transportCost)}</strong>
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>
            <p className={styles.note}>
                Transport cost = distance × {rateFormat.format(costPerKm)} per km + distance × weight in tonnes
                × {rateFormat.format(costPerTonneKm)} per tonne-km
            </p>
        </>
    );
}
