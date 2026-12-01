import Button from './Button';
import styles from './Pagination.module.css';

interface PaginationProps {
    /** Zero-based index of the current page. */
    page: number;
    totalPages: number;
    totalItems: number;
    /** Called with the zero-based page to show. */
    onPageChange: (page: number) => void;
}

/** Previous/next navigation for paginated lists. Hidden when everything fits on one page. */
export default function Pagination({ page, totalPages, totalItems, onPageChange }: PaginationProps) {
    if (totalPages <= 1) return null;

    return (
        <nav className={styles.pagination} aria-label="Pagination">
            <span className={styles.info} aria-live="polite">
                Page {page + 1} of {totalPages} · {totalItems} results
            </span>
            <div className={styles.buttons}>
                <Button variant="secondary" onClick={() => onPageChange(page - 1)} disabled={page === 0}>
                    Previous
                </Button>
                <Button
                    variant="secondary"
                    onClick={() => onPageChange(page + 1)}
                    disabled={page >= totalPages - 1}
                >
                    Next
                </Button>
            </div>
        </nav>
    );
}