import type { OptimizationRun } from '../types';
import { apiFetch } from '../../../api/apiFetch';

/** Thrown when a decision is made on a run that was already accepted or rejected. */
export class OptimizationRunNotPendingError extends Error {}

/** The plan as the backend returns it (POST /api/optimization/plan). */
interface PlanResponse {
    runId: string;
    strategy: 'BASELINE' | 'MILP';
    baselineCost: number;
    optimizedCost: number;
    costPerKm: number;
    costPerTonneKm: number;
    assignments: {
        orderId: number;
        storeName: string;
        warehouseId: number;
        warehouseName: string;
        distanceKm: number;
        weightKg: number;
        distanceCost: number;
        weightCost: number;
        transportCost: number;
    }[];
    unmetOrders: { orderId: number; storeName: string; reason: string }[];
}

function formatOrderId(id: number): string {
    return `#${id}`;
}

// A freshly calculated plan always waits for a decision
function toRun(plan: PlanResponse): OptimizationRun {
    return {
        id: plan.runId,
        strategy: plan.strategy,
        baselineCost: plan.baselineCost,
        optimizedCost: plan.optimizedCost,
        costPerKm: plan.costPerKm,
        costPerTonneKm: plan.costPerTonneKm,
        status: 'PENDING',
        decidedAt: null,
        rejectionReason: null,
        assignments: plan.assignments.map((assignment) => ({
            ...assignment,
            orderId: formatOrderId(assignment.orderId),
        })),
        unmetOrders: plan.unmetOrders.map((unmet) => ({ ...unmet, orderId: formatOrderId(unmet.orderId) })),
    };
}

// The backend does not store plans yet, so the latest plan and its decision are kept here
// while the app is open (gone after a page reload)
let currentRun: OptimizationRun | null = null;

/** Calculates a new plan for all orders that wait for a warehouse (US 5.1). */
export async function createOptimizationPlan(): Promise<OptimizationRun> {
    const response = await apiFetch('/api/optimization/plan', { method: 'POST' });

    if (!response.ok) {
        throw new Error(`Failed to calculate the plan (${response.status})`);
    }

    currentRun = toRun(await response.json());
    return structuredClone(currentRun);
}

/** The latest calculated plan, or null if none was calculated yet. */
export async function getLatestOptimizationRun(): Promise<OptimizationRun | null> {
    return currentRun ? structuredClone(currentRun) : null;
}

/** Accepts the run, so its assignments become active (US 6.2). */
export async function acceptOptimizationRun(id: string): Promise<OptimizationRun> {
    if (!currentRun || id !== currentRun.id) {
        throw new Error(`Optimization run ${id} not found`);
    }
    if (currentRun.status !== 'PENDING') {
        throw new OptimizationRunNotPendingError(`Optimization run ${id} was already decided`);
    }

    currentRun = { ...currentRun, status: 'ACCEPTED', decidedAt: new Date().toISOString() };
    return structuredClone(currentRun);
}