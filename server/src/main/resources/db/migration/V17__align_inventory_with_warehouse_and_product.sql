-- Remove obsolete seed records if the legacy SKU column exists
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'inventory_item'
          AND column_name = 'sku'
    ) THEN
DELETE FROM public.inventory_item
WHERE warehouse_id = 'WH-AMS'
  AND sku IN ('SKU-001', 'SKU-002');
END IF;
END $$;

-- Remove the legacy constraint and redundant column
ALTER TABLE public.inventory_item
DROP CONSTRAINT IF EXISTS inventory_item_sku_warehouse_key;

ALTER TABLE public.inventory_item
DROP COLUMN IF EXISTS sku;

-- Align warehouse identifier types
ALTER TABLE public.inventory_item
ALTER COLUMN warehouse_id TYPE BIGINT
    USING warehouse_id::BIGINT;

-- Establish product relationship
ALTER TABLE public.inventory_item
    ADD CONSTRAINT inventory_item_product_fk
        FOREIGN KEY (product_id) REFERENCES public.product(id);

-- Establish warehouse relationship
ALTER TABLE public.inventory_item
    ADD CONSTRAINT inventory_item_warehouse_fk
        FOREIGN KEY (warehouse_id) REFERENCES public.warehouse(id);