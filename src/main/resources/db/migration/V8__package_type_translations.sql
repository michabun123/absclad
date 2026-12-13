-- Package type names in every screen language: "name" stays Hebrew, name_en / name_ru are shown on English / Russian
-- screens (empty = fall back to the Hebrew name). Existing starting types get their translations.
ALTER TABLE package_type ADD COLUMN name_en VARCHAR(60);
ALTER TABLE package_type ADD COLUMN name_ru VARCHAR(60);

UPDATE package_type SET name_en = 'Case',   name_ru = 'Ящик'     WHERE UPPER(code) = 'CASE'   AND name_en IS NULL;
UPDATE package_type SET name_en = 'Carton', name_ru = 'Коробка'  WHERE UPPER(code) = 'CTN'    AND name_en IS NULL;
UPDATE package_type SET name_en = 'Pallet', name_ru = 'Паллета'  WHERE UPPER(code) = 'PAL'    AND name_en IS NULL;
UPDATE package_type SET name_en = 'Cage',   name_ru = 'Клетка'   WHERE UPPER(code) = 'CAGE'   AND name_en IS NULL;
UPDATE package_type SET name_en = 'Cradle', name_ru = 'Ложемент' WHERE UPPER(code) = 'CRADLE' AND name_en IS NULL;
UPDATE package_type SET name_en = 'Drum',   name_ru = 'Бочка'    WHERE UPPER(code) = 'DRUM'   AND name_en IS NULL;
