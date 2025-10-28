ALTER TABLE pedido ADD COLUMN endereco_entrega_id BIGINT;

ALTER TABLE pedido ADD CONSTRAINT fk_pedido_endereco FOREIGN KEY (endereco_entrega_id) REFERENCES endereco(id);