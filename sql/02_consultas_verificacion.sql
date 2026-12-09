USE verdeurbano_caso19;


SELECT o.codigo, o.tipo, s.codigo AS solicitante_codigo, s.nombre AS solicitante,
       o.descripcion, o.visitas, e.nombre AS estado,
       p.plantas, p.altura, r.sistema, r.sector,
       CASE
          WHEN o.tipo = 'PODA'
          THEN o.visitas * p.plantas * IF(p.altura='ALTA',150,50)
          WHEN o.tipo = 'RIEGO'
          THEN o.visitas * (IF(r.sistema='Goteo',2000,3500)
                             + IF(r.sector='Exterior',500,0))
       END AS valor_pesos
FROM solicitud o
JOIN solicitante s ON s.codigo=o.solicitante_codigo
JOIN estado e ON e.id=o.estado_id
LEFT JOIN poda p ON p.solicitud_codigo=o.codigo
LEFT JOIN riego r ON r.solicitud_codigo=o.codigo
ORDER BY o.codigo;


SELECT solicitante_codigo, COUNT(*) AS total
FROM solicitud
GROUP BY solicitante_codigo
ORDER BY total DESC;


SELECT codigo, nombre, correo FROM solicitante ORDER BY nombre;
