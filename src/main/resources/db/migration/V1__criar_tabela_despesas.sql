CREATE TABLE despesas (
                          id          UUID           PRIMARY KEY,
                          descricao   VARCHAR(150)   NOT NULL,
                          valor       DECIMAL(12, 2) NOT NULL,
                          categoria   VARCHAR(20)    NOT NULL,
                          data        DATE           NOT NULL,
                          fornecedor  VARCHAR(100)
);

CREATE INDEX idx_despesas_categoria ON despesas (categoria);
CREATE INDEX idx_despesas_data ON despesas (data);