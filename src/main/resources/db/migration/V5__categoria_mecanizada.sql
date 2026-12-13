ALTER TABLE inmuebles.categoria
    DROP CONSTRAINT IF EXISTS ck_categoria_tipo;

ALTER TABLE inmuebles.categoria
    ADD CONSTRAINT ck_categoria_tipo CHECK (tipo IN ('CASA', 'PASTURA', 'BOSQUE', 'MECANIZADA'));

ALTER TABLE inmuebles.inmueble
    ADD COLUMN IF NOT EXISTS id_categoria_mecanizada BIGINT REFERENCES inmuebles.categoria (id_categoria);
