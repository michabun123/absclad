-- "Qty / load" is gone.
--
-- It pre-filled every count cell of a line with one fixed number, but loads of the same package type
-- genuinely differ: one pallet holds 32 cartons, the next 34. The clerk now types each count column
-- by hand, so neither the per-line quantity nor the per-package-type default has a purpose any more.
--
-- Counts themselves are untouched: tally_line.counts already holds the real number of each load.

ALTER TABLE tally_line DROP COLUMN IF EXISTS qty_per_load;

ALTER TABLE package_type DROP CONSTRAINT IF EXISTS ck_package_type_qty;
ALTER TABLE package_type DROP COLUMN IF EXISTS default_qty;
