-- =====================================================================
-- Datos de ejemplo. Solo se cargan si la tabla producto está VACÍA
-- (la primera vez que se ejecuta el programa).
-- Las fechas con date('now', ...) se calculan al momento de insertar, así
-- siempre hay un producto caducado y uno próximo a caducar para probar.
-- =====================================================================

INSERT INTO producto (codigo, nombre, precio, stock, tipo, lote, fecha_caducidad, es_antibiotico, unidades_empaque, precio_empaque) VALUES
 ('7501', 'Paracetamol 500 mg caja 20',  45.00, 40, 'LIBRE',      'PAR2401', date('now','+2 years'), 0, 1, 0),
 ('7502', 'Ibuprofeno 400 mg caja 10',   38.50, 30, 'LIBRE',      'IBU2402', date('now','+18 months'), 0, 1, 0),
 ('7503', 'Loratadina 10 mg caja 10',    55.00,  4, 'LIBRE',      'LOR2403', date('now','+15 days'), 0, 1, 0),
 ('7504', 'Omeprazol 20 mg caja 14',     62.00, 12, 'LIBRE',      'OME2301', date('now','-1 month'), 0, 1, 0),
 ('7601', 'Amoxicilina 500 mg caja 12', 120.00, 15, 'CONTROLADO', 'AMX2404', date('now','+1 year'), 1, 1, 0),
 ('7602', 'Clonazepam 2 mg caja 30',    210.00,  8, 'CONTROLADO', 'CLO2405', date('now','+1 year'), 0, 1, 0),
 ('7701', 'Gasas estériles 10x10',        6.00, 100, 'CURACION',  NULL, NULL, 0, 10, 50.00),
 ('7702', 'Alcohol etílico 70% 250 ml',  32.00, 25, 'CURACION',   NULL, NULL, 0, 1, 0),
 ('7703', 'Cubrebocas tricapa',           3.00, 200, 'CURACION',  NULL, NULL, 0, 50, 120.00),
 ('7704', 'Venda elástica 10 cm',        28.00,  3, 'CURACION',   NULL, NULL, 0, 1, 0);

INSERT INTO movimiento_inventario (codigo_producto, tipo, cantidad, fecha, motivo)
SELECT codigo, 'ENTRADA', stock, strftime('%Y-%m-%dT%H:%M:%S','now','localtime'), 'Inventario inicial'
FROM producto WHERE stock > 0;
