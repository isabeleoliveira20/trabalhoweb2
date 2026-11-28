CREATE DATABASE IF NOT EXISTS sgha
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sgha;

CREATE TABLE IF NOT EXISTS discentes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    matricula VARCHAR(30) NOT NULL,
    nome_completo VARCHAR(160) NOT NULL,
    data_cadastro DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_discente_matricula UNIQUE (matricula)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios_servidores (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome_completo VARCHAR(160) NOT NULL,
    login VARCHAR(80) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_login UNIQUE (login)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mandatos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    servidor_id BIGINT NOT NULL,
    perfil VARCHAR(40) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    INDEX ix_mandato_vigencia (servidor_id, ativo, data_inicio, data_fim),
    CONSTRAINT fk_mandato_servidor FOREIGN KEY (servidor_id)
        REFERENCES usuarios_servidores (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS solicitacoes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    discente_id BIGINT NOT NULL,
    titulo_documento VARCHAR(240) NOT NULL,
    caminho_arquivo_comprovante VARCHAR(500) NULL,
    comissao_destino VARCHAR(40) NOT NULL,
    horas_pretendidas INT NOT NULL,
    observacao_discente VARCHAR(2000) NULL,
    status VARCHAR(40) NOT NULL,
    status_anterior_ao_cancelamento VARCHAR(40) NULL,
    data_criacao DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX ix_solicitacao_discente_data (discente_id, data_criacao),
    INDEX ix_solicitacao_fila (comissao_destino, status, data_criacao),
    CONSTRAINT fk_solicitacao_discente FOREIGN KEY (discente_id)
        REFERENCES discentes (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pareceres (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitacao_id BIGINT NOT NULL,
    mandato_avaliador_id BIGINT NOT NULL,
    perfil_no_momento VARCHAR(40) NOT NULL,
    nome_avaliador VARCHAR(160) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    horas_aprovadas INT NOT NULL,
    observacao_publica VARCHAR(2000) NULL,
    observacao_administrativa VARCHAR(2000) NULL,
    data_hora DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX ix_parecer_solicitacao_data (solicitacao_id, data_hora),
    CONSTRAINT fk_parecer_solicitacao FOREIGN KEY (solicitacao_id)
        REFERENCES solicitacoes (id) ON DELETE CASCADE,
    CONSTRAINT fk_parecer_mandato FOREIGN KEY (mandato_avaliador_id)
        REFERENCES mandatos (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historico_status (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitacao_id BIGINT NOT NULL,
    data_hora DATETIME(6) NOT NULL,
    status_anterior VARCHAR(40) NULL,
    novo_status VARCHAR(40) NOT NULL,
    descricao VARCHAR(2000) NULL,
    tipo_autor VARCHAR(20) NOT NULL,
    discente_autor_id BIGINT NULL,
    mandato_autor_id BIGINT NULL,
    nome_autor VARCHAR(160) NOT NULL,
    perfil_autor_no_momento VARCHAR(40) NULL,
    PRIMARY KEY (id),
    INDEX ix_historico_solicitacao_data (solicitacao_id, data_hora),
    CONSTRAINT fk_historico_solicitacao FOREIGN KEY (solicitacao_id)
        REFERENCES solicitacoes (id) ON DELETE CASCADE,
    CONSTRAINT fk_historico_discente FOREIGN KEY (discente_autor_id)
        REFERENCES discentes (id),
    CONSTRAINT fk_historico_mandato FOREIGN KEY (mandato_autor_id)
        REFERENCES mandatos (id)
) ENGINE=InnoDB;

-- Credenciais locais de demonstração em texto plano, conforme o escopo acadêmico.
-- Execute este bloco uma única vez. Troque as senhas antes de qualquer uso real.
INSERT INTO usuarios_servidores (nome_completo, login, senha) VALUES
    ('Comissão de Extensão', 'comissao.extensao', 'sgha123'),
    ('Comissão de Atividades Complementares', 'comissao.complementares', 'sgha123'),
    ('Comissão de Estágio', 'comissao.estagio', 'sgha123'),
    ('Coordenador do Curso', 'coordenador', 'sgha123'),
    ('Secretário do Curso', 'secretario', 'sgha123');

INSERT INTO mandatos (servidor_id, perfil, data_inicio, data_fim, ativo)
SELECT id, 'COMISSAO_EXTENSAO', CURRENT_DATE, NULL, TRUE
FROM usuarios_servidores WHERE login = 'comissao.extensao';

INSERT INTO mandatos (servidor_id, perfil, data_inicio, data_fim, ativo)
SELECT id, 'COMISSAO_COMPLEMENTARES', CURRENT_DATE, NULL, TRUE
FROM usuarios_servidores WHERE login = 'comissao.complementares';

INSERT INTO mandatos (servidor_id, perfil, data_inicio, data_fim, ativo)
SELECT id, 'COMISSAO_ESTAGIO', CURRENT_DATE, NULL, TRUE
FROM usuarios_servidores WHERE login = 'comissao.estagio';

INSERT INTO mandatos (servidor_id, perfil, data_inicio, data_fim, ativo)
SELECT id, 'COORDENADOR', CURRENT_DATE, NULL, TRUE
FROM usuarios_servidores WHERE login = 'coordenador';

INSERT INTO mandatos (servidor_id, perfil, data_inicio, data_fim, ativo)
SELECT id, 'SECRETARIO', CURRENT_DATE, NULL, TRUE
FROM usuarios_servidores WHERE login = 'secretario';
