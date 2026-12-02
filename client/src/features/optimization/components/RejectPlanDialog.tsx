import { useEffect, useState } from 'react';
import Modal from '../../../components/ui/Modal';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import DetailList from '../../../components/ui/DetailList';
import type { OptimizationRun } from '../types';
import styles from './PlanDialogs.module.css';

interface RejectPlanDialogProps {
    run: OptimizationRun;
    open: boolean;
    saving: boolean;
    error: string | null;
    onCancel: () => void;
    onConfirm: (reason: string) => void;
}

export default function RejectPlanDialog({ run, open, saving, error, onCancel, onConfirm }: RejectPlanDialogProps) {
    const [reason, setReason] = useState('');
    const [reasonError, setReasonError] = useState('');

    useEffect(() => {
        if (open) {
            setReason('');
            setReasonError('');
        }
    }, [open]);

    const handleReject = () => {
        if (reason.trim() === '') {
            setReasonError('Please enter a reason for the rejection.');
            return;
        }
        setReasonError('');
        onConfirm(reason.trim());
    };

    return (
        <Modal
            open={open}
            onClose={onCancel}
            title="Reject optimization plan?"
            description="The proposed warehouse assignments will not be applied. You may revise the wave and rerun the optimization."
            actions={
                <>
                    <Button variant="secondary" onClick={onCancel} disabled={saving}>
                        Go Back
                    </Button>
                    <Button variant="danger" onClick={handleReject} disabled={saving}>
                        {saving ? 'Rejecting…' : 'Reject Plan'}
                    </Button>
                </>
            }
        >
            <DetailList
                items={[
                    { label: 'Optimization Run', value: run.id },
                    { label: 'Decision', value: 'Rejected' },
                    { label: 'Suggested Next Action', value: 'Edit wave / rerun' },
                ]}
            />

            <div className={styles.field}>
                <TextField
                    label="Reason"
                    required
                    value={reason}
                    onChange={(e) => setReason(e.target.value)}
                    error={reasonError || undefined}
                    placeholder="Why is this plan rejected?"
                />
            </div>

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}
        </Modal>
    );
}
