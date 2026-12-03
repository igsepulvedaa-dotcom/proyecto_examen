USE verdeurbano;
SELECT COUNT(*) AS total FROM solicitud;
SELECT codigo, tipo, cliente, estado, valor FROM solicitud ORDER BY fecha DESC;
