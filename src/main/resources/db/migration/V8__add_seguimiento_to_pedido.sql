ALTER TABLE pedido
    ADD COLUMN codigo_seguimiento VARCHAR(60) NULL AFTER direccion_despacho,
    ADD COLUMN fecha_actualizacion TIMESTAMP NULL AFTER fecha_creacion;