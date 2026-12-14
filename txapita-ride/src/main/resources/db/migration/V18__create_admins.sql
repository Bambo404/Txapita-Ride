-- ============================================================
-- V18 - Tabela de administradores
-- ============================================================

CREATE TABLE admins (
    id              BIGSERIAL PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    ultimo_acesso   TIMESTAMP
);

CREATE INDEX idx_admins_email ON admins(email);

-- Admin inicial (senha: admin123)
-- Hash BCrypt gerado para 'admin123'
INSERT INTO admins (nome, email, senha_hash) VALUES
('Admin Txapita', 'admin@txapita.mz', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

COMMENT ON TABLE admins IS 'Administradores do painel Txapita Ride';
