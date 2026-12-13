-- CRADLE ("עריסה"): a wooden / steel frame that carries one heavy or round item (coil, pipe, engine, machine part).
-- Skipped when an admin already created it in the app.
INSERT INTO package_type (code, name, icon, sort_order)
SELECT 'CRADLE', 'עריסה', 'crib', 40
WHERE NOT EXISTS (SELECT 1 FROM package_type WHERE UPPER(code) = 'CRADLE');
