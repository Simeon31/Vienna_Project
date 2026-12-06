import { useState, type ChangeEvent, type FormEvent } from 'react';
import Card from '../../../components/ui/Card';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import { ProductNotFoundError, ProductSkuConflictError, ProductValidationError } from '../api/productsApi';
import type { ProductFormValues, ProductInput } from '../types';
import styles from './ProductForm.module.css';

type FormErrors = Partial<Record<keyof ProductFormValues, string>>;

interface ProductStatusInfo {
    title: string;
    label: string;
    hint: string;
    note: string;
}

interface ProductFormProps {
    /** Values the form starts with: empty for "add", the current product for "edit". */
    initialValues: ProductFormValues;
    /** Text of the submit button, e.g. "Add Product". */
    submitLabel: string;
    /** Read-only status box under the fields. */
    status: ProductStatusInfo;
    /** Called with validated values. Throw an Error to show its message in the form. */
    onSubmit: (input: ProductInput) => Promise<void>;
    onCancel: () => void;
}

// Column lengths in the product table; longer text would make the database reject the row
const MAX_SKU_LENGTH = 64;
const MAX_NAME_LENGTH = 128;
const MAX_CATEGORY_LENGTH = 64;

// Accepts "1,05" as well as "1.05", because people type both
function parseNumber(value: string): number {
    return Number(value.trim().replace(',', '.'));
}

function isPositiveNumber(value: string): boolean {
    const parsed = parseNumber(value);
    return value.trim() !== '' && !Number.isNaN(parsed) && parsed > 0;
}

// Same rules as the Product domain class in the backend, plus the column lengths
function validate(values: ProductFormValues): FormErrors {
    const errors: FormErrors = {};

    if (!values.sku.trim()) {
        errors.sku = 'SKU is required.';
    } else if (values.sku.trim().length > MAX_SKU_LENGTH) {
        errors.sku = `SKU can have at most ${MAX_SKU_LENGTH} characters.`;
    }
    if (!values.name.trim()) {
        errors.name = 'Product name is required.';
    } else if (values.name.trim().length > MAX_NAME_LENGTH) {
        errors.name = `Product name can have at most ${MAX_NAME_LENGTH} characters.`;
    }
    if (values.category.trim().length > MAX_CATEGORY_LENGTH) {
        errors.category = `Category can have at most ${MAX_CATEGORY_LENGTH} characters.`;
    }
    if (!isPositiveNumber(values.lengthCm)) {
        errors.lengthCm = 'Length must be a number greater than 0.';
    }
    if (!isPositiveNumber(values.widthCm)) {
        errors.widthCm = 'Width must be a number greater than 0.';
    }
    if (!isPositiveNumber(values.heightCm)) {
        errors.heightCm = 'Height must be a number greater than 0.';
    }
    if (!isPositiveNumber(values.weightKg)) {
        errors.weightKg = 'Weight must be a number greater than 0.';
    }

    return errors;
}

function toInput(values: ProductFormValues): ProductInput {
    const category = values.category.trim();

    return {
        sku: values.sku.trim(),
        name: values.name.trim(),
        category: category === '' ? null : category,
        lengthCm: parseNumber(values.lengthCm),
        widthCm: parseNumber(values.widthCm),
        heightCm: parseNumber(values.heightCm),
        weightKg: parseNumber(values.weightKg),
    };
}

export default function ProductForm({ initialValues, submitLabel, status, onSubmit, onCancel }: ProductFormProps) {
    const [values, setValues] = useState(initialValues);
    const [errors, setErrors] = useState<FormErrors>({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState<string | null>(null);

    const update = (field: keyof ProductFormValues) => (event: ChangeEvent<HTMLInputElement>) => {
        setValues((current) => ({ ...current, [field]: event.target.value }));
        // The user is fixing this field, so its old error no longer applies
        setErrors((current) => ({ ...current, [field]: undefined }));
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
            if (caught instanceof ProductSkuConflictError) {
                // Shown at the field it belongs to, not in the general error box
                setErrors({ sku: caught.message });
            } else if (caught instanceof ProductValidationError) {
                setSubmitError(caught.message);
            } else if (caught instanceof ProductNotFoundError) {
                setSubmitError('This product no longer exists.');
            } else {
                // Technical details only for developers, not for the user
                console.error('Saving the product failed:', caught);
                setSubmitError('The product could not be saved. Please try again later.');
            }
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <form className={styles.form} onSubmit={handleSubmit} noValidate>
            <Card
                title="Product Information"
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
                        label="SKU"
                        required
                        maxLength={MAX_SKU_LENGTH}
                        value={values.sku}
                        onChange={update('sku')}
                        error={errors.sku}
                        placeholder="e.g. MLK-VOLL-1L"
                        hint="Unique article number of the product."
                    />
                    <TextField
                        label="Product Name"
                        required
                        maxLength={MAX_NAME_LENGTH}
                        value={values.name}
                        onChange={update('name')}
                        error={errors.name}
                        placeholder="Enter product name"
                    />
                    <TextField
                        label="Category"
                        maxLength={MAX_CATEGORY_LENGTH}
                        value={values.category}
                        onChange={update('category')}
                        error={errors.category}
                        placeholder="e.g. Dairy"
                    />
                    <div className={styles.row}>
                        <TextField
                            label="Length (cm)"
                            required
                            inputMode="decimal"
                            value={values.lengthCm}
                            onChange={update('lengthCm')}
                            error={errors.lengthCm}
                        />
                        <TextField
                            label="Width (cm)"
                            required
                            inputMode="decimal"
                            value={values.widthCm}
                            onChange={update('widthCm')}
                            error={errors.widthCm}
                        />
                        <TextField
                            label="Height (cm)"
                            required
                            inputMode="decimal"
                            value={values.heightCm}
                            onChange={update('heightCm')}
                            error={errors.heightCm}
                        />
                    </div>
                    <TextField
                        label="Weight per Unit (kg)"
                        required
                        inputMode="decimal"
                        value={values.weightKg}
                        onChange={update('weightKg')}
                        error={errors.weightKg}
                        hint="Used to calculate transport costs."
                    />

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