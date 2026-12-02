import Card from '../../../components/ui/Card';
import DetailList from '../../../components/ui/DetailList';
import type { DetailItem } from '../../../components/ui/DetailList';
import styles from './AccountForm.module.css';

interface AccountSideInfoProps {
    details: DetailItem[];
    guidance: string;
}

export default function AccountSideInfo({ details, guidance }: AccountSideInfoProps) {
    return (
        <>
            <Card title="Context & permissions" subtitle="Details for the current workflow">
                <DetailList items={details} />
            </Card>
            <Card title="Form guidance" subtitle="The UI follows the approved workflow">
                <p className={styles.guidance}>{guidance}</p>
            </Card>
        </>
    );
}
