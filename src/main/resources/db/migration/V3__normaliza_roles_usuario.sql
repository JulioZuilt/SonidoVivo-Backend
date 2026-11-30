UPDATE usuario
SET rol = 'USER'
WHERE rol IS NULL
   OR TRIM(rol) = ''
   OR UPPER(rol) IN ('CLIENTE', 'USUARIO');

UPDATE usuario
SET rol = UPPER(rol)
WHERE rol IS NOT NULL;
