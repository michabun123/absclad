-- CTN = carton ("קרטון"), the usual marking on bills of lading; added to the starting package types.
-- Skipped when an admin already created it in the app.
INSERT INTO package_type (code, name, icon, sort_order)
SELECT 'CTN', 'קרטון', 'package_2', 15
WHERE NOT EXISTS (SELECT 1 FROM package_type WHERE UPPER(code) = 'CTN');
