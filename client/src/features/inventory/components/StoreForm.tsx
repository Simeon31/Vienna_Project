import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import SelectField from '../../../components/ui/SelectField';
import { getWarehouses } from '../../warehouses/api/warehousesApi';
import type { Warehouse } from '../../warehouses/types';
import { StoreNotFoundError, StoreValidationError } from '../api/storeAPI';
import type { StoreInput } from '../types';
import styles from './StoreForm.module.css';

/** Raw form input. Strings, because an empty field is not the same as 0. */
export interface StoreFormValues {
    name: string;
    address: string;
    city: string;
    warehouseId: string;
    capacityM3: string;
    latitude: string;
    longitude: string;
}

type FormErrors = Partial<Record<keyof StoreFormValues, string>>;

interface StoreFormProps {
    /** Values the form starts with: empty for "add", the current store for "edit". */
    initialValues: StoreFormValues;
    /** Text of the submit button, e.g. "Add Store". */
    submitLabel: string;
    /** Small note on the left of the buttons. */
    footerNote?: string;
    /** Called with validated values. Throw an Error to show its message in the form. */
    onSubmit: (input: StoreInput) => Promise<void>;
    onCancel: () => void;
}

// Accepts "48,21" as well as "48.21", because people type both
function parseNumber(value: string): number {
    return Number(value.trim().replace(',', '.'));
}

// Same rules as the Store domain class and the store table in the backend
function validate(values: StoreFormValues): FormErrors {
    const errors: FormErrors = {};
    const capacity = parseNumber(values.capacityM3);
    const latitude = parseNumber(values.latitude);
    const longitude = parseNumber(values.longitude);

    if (!values.name.trim()) errors.name = 'Store name is required.';
    else if (values.name.trim().length > 128) errors.name = 'Store name can be at most 128 characters.';

    if (!values.address.trim()) errors.address = 'Address is required.';
    else if (values.address.trim().length > 255) errors.address = 'Address can be at most 255 characters.';

    if (!values.city.trim()) errors.city = 'City is required.';
    else if (values.city.trim().length > 128) errors.city = 'City can be at most 128 characters.';

    if (!values.warehouseId) errors.warehouseId = 'Choose the warehouse that supplies this store.';

    if (!values.capacityM3.trim() || Number.isNaN(capacity) || capacity <= 0) {
        errors.capacityM3 = 'Capacity must be a number greater than 0.';
    }
    if (!values.latitude.trim() || Number.isNaN(latitude) || latitude < -90 || latitude > 90) {
        errors.latitude = 'Latitude must be a number between -90 and 90.';
    }
    if (!values.longitude.trim() || Number.isNaN(longitude) || longitude < -180 || longitude > 180) {
        errors.longitude = 'Longitude must be a number between -180 and 180.';
    }

    return errors;
}

function toInput(values: StoreFormValues): StoreInput {
    return {
        name: values.name.trim(),
        address: values.address.trim(),
        city: values.city.trim(),
        warehouseId: values.warehouseId,
        capacityM3: parseNumber(values.capacityM3),
        latitude: parseNumber(values.latitude),
        longitude: parseNumber(values.longitude),
    };
}

export default function StoreForm({ initialValues, submitLabel, footerNote, onSubmit, onCancel }: StoreFormProps) {
    const [values, setValues] = useState(initialValues);
    const [errors, setErrors] = useState<FormErrors>({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [warehouses, setWarehouses] = useState<Warehouse[] | null>(null);
    const [warehousesFailed, setWarehousesFailed] = useState(false);

    useEffect(() => {
        let ignore = false;

        getWarehouses()
            .then((loaded) => {
                if (!ignore) setWarehouses(loaded);
            })
            .catch((caught) => {
                console.error('Loading warehouses failed:', caught);
                if (!ignore) setWarehousesFailed(true);
            });

        return () => {
            ignore = true;
        };
    }, []);

    // Only active warehouses can be picked, but keep the one already assigned so editing doesn't drop it
    const warehouseOptions = [
        {
            value: '',
            label: warehousesFailed ? 'Warehouses unavailable' : warehouses === null ? 'Loading warehouses…' : 'Select warehouse',
        },
        ...(warehouses ?? [])
            .filter((warehouse) => warehouse.active || String(warehouse.id) === values.warehouseId)
            .map((warehouse) => ({
                value: String(warehouse.id),
                label: warehouse.active ? warehouse.name : `${warehouse.name} (inactive)`,
            })),
    ];

    const update = (field: keyof StoreFormValues) => (event: ChangeEvent<HTMLInputElement>) => {
        setValues((current) => ({ ...current, [field]: event.target.value }));
    };

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        const found = validate(values);
        setErrors(found);
        if (Object.keys(found).length > 0) return;

        setSubmitting(true);
        setSubmitError(null);

        try {
            await onSubmit(toInput(values));
        } catch (caught) {
            if (caught instanceof StoreValidationError) {
                setSubmitError(caught.message);
            } else if (caught instanceof StoreNotFoundError) {
                setSubmitError('This store no longer exists.');
            } else {
                // Technical details only for developers, not for the user
                console.error('Saving the store failed:', caught);
                setSubmitError('The store could not be saved. Please try again later.');
            }
            setSubmitting(false);
        }
    };

    return (
        <form className={styles.form} onSubmit={handleSubmit} noValidate>
            <Card
                title="Store Information"
                footer={
                    <>
                        <span>{footerNote}</span>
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
                        label="Store Name"
                        required
                        maxLength={128}
                        value={values.name}
                        onChange={update('name')}
                        error={errors.name}
                        placeholder="e.g. Central Market"
                    />
                    <div className={styles.row}>
                        <TextField
                            label="Address"
                            required
                            maxLength={255}
                            value={values.address}
                            onChange={update('address')}
                            error={errors.address}
                            placeholder="Street and number"
                        />
                        <TextField
                            label="City"
                            required
                            maxLength={128}
                            value={values.city}
                            onChange={update('city')}
                            error={errors.city}
                            placeholder="e.g. Vienna"
                        />
                    </div>
                    <div className={styles.row}>
                        <TextField
                            label="Latitude"
                            required
                            inputMode="decimal"
                            value={values.latitude}
                            onChange={update('latitude')}
                            error={errors.latitude}
                            placeholder="e.g. 48.2082"
                        />
                        <TextField
                            label="Longitude"
                            required
                            inputMode="decimal"
                            value={values.longitude}
                            onChange={update('longitude')}
                            error={errors.longitude}
                            placeholder="e.g. 16.3738"
                        />
                    </div>
                    <SelectField
                        label="Supplying Warehouse"
                        required
                        options={warehouseOptions}
                        value={values.warehouseId}
                        onChange={(warehouseId) => setValues((current) => ({ ...current, warehouseId }))}
                        disabled={warehouses === null}
                        error={
                            warehousesFailed ? 'The warehouses could not be loaded. Please try again later.' : errors.warehouseId
                        }
                    />
                    <TextField
                        label="Capacity (m³)"
                        required
                        inputMode="decimal"
                        value={values.capacityM3}
                        onChange={update('capacityM3')}
                        error={errors.capacityM3}
                        placeholder="Enter storage capacity"
                        hint="Enter the store's storage capacity in cubic meters."
                    />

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
