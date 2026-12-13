-- Count columns become open-ended ("15,15,,12") and each line remembers its quantity per load.
ALTER TABLE tally_line ADD COLUMN counts VARCHAR(1000);
ALTER TABLE tally_line ADD COLUMN qty_per_load INTEGER;

UPDATE tally_line SET counts =
       COALESCE(CAST(c1 AS VARCHAR(10)), '') || ',' || COALESCE(CAST(c2 AS VARCHAR(10)), '') || ','
    || COALESCE(CAST(c3 AS VARCHAR(10)), '') || ',' || COALESCE(CAST(c4 AS VARCHAR(10)), '') || ','
    || COALESCE(CAST(c5 AS VARCHAR(10)), '') || ',' || COALESCE(CAST(c6 AS VARCHAR(10)), '') || ','
    || COALESCE(CAST(c7 AS VARCHAR(10)), '') || ',' || COALESCE(CAST(c8 AS VARCHAR(10)), '') || ','
    || COALESCE(CAST(c9 AS VARCHAR(10)), '') || ',' || COALESCE(CAST(c10 AS VARCHAR(10)), '');

ALTER TABLE tally_line DROP COLUMN c1;
ALTER TABLE tally_line DROP COLUMN c2;
ALTER TABLE tally_line DROP COLUMN c3;
ALTER TABLE tally_line DROP COLUMN c4;
ALTER TABLE tally_line DROP COLUMN c5;
ALTER TABLE tally_line DROP COLUMN c6;
ALTER TABLE tally_line DROP COLUMN c7;
ALTER TABLE tally_line DROP COLUMN c8;
ALTER TABLE tally_line DROP COLUMN c9;
ALTER TABLE tally_line DROP COLUMN c10;
