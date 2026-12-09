

    CREATE DATABASE IF NOT EXISTS petshop_bichin
        DEFAULT CHARACTER SET utf8mb4
        DEFAULT COLLATE utf8mb4_unicode_ci;

    USE petshop_bichin;


    CREATE TABLE IF NOT EXISTS cliente (
        id        INT          NOT NULL AUTO_INCREMENT,
        nome      VARCHAR(100) NOT NULL,
        telefone  VARCHAR(20)  NOT NULL,
        PRIMARY KEY (id)

    );


    CREATE TABLE IF NOT EXISTS pet (
        id          INT          NOT NULL,
        nome        VARCHAR(100) NOT NULL,
        especie     ENUM('CAO', 'GATO', 'PASSARO', 'PEIXE') NOT NULL,
        raca        VARCHAR(60),
        nascimento  DATE,
        id_cliente  INT          NOT NULL,
        PRIMARY KEY (id),
        CONSTRAINT fk_pet_cliente FOREIGN KEY (id_cliente)
            REFERENCES cliente (id)
            ON DELETE RESTRICT   -- não deixa apagar cliente que ainda tem pets
            ON UPDATE CASCADE
    );


    CREATE TABLE IF NOT EXISTS servico (
        id                  INT            NOT NULL,
        tipo                TINYINT        NOT NULL,
        descricao           VARCHAR(100)   NOT NULL,
        valor               DECIMAL(10, 2) NOT NULL,
        crmv                VARCHAR(20),
        valor_terceirizado  DECIMAL(10, 2),
        PRIMARY KEY (id),
        CONSTRAINT ck_servico_tipo CHECK (tipo IN (1, 2))
    );


    CREATE TABLE IF NOT EXISTS servico_prestado (
        id             INT            NOT NULL,
        id_pet         INT            NOT NULL,
        id_servico     INT            NOT NULL,
        valor_cobrado  DECIMAL(10, 2) NOT NULL,
        data           DATE           NOT NULL,
        PRIMARY KEY (id),
        CONSTRAINT fk_sp_pet FOREIGN KEY (id_pet)
            REFERENCES pet (id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE,
        CONSTRAINT fk_sp_servico FOREIGN KEY (id_servico)
            REFERENCES servico (id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE,
        CONSTRAINT ck_sp_valor CHECK (valor_cobrado >= 0)
    );


    INSERT IGNORE INTO cliente (id, nome, telefone) VALUES
        (1, 'João da Silva',  '(37) 99999-1111'),
        (2, 'Maria Oliveira', '(37) 99999-2222'),
        (3, 'Carlos Souza',   '(37) 99999-3333'),
        (4, 'Ana Paula',      '(37) 99999-4444'),
        (5, 'Pedro Santos',   '(37) 99999-5555');

    INSERT IGNORE INTO pet (id, nome, especie, raca, nascimento, id_cliente) VALUES
        (1, 'Rex', 'CAO',     'Labrador',  '2020-03-12', 1),
        (2, 'Mia', 'GATO',    'Siamês',    '2021-07-05', 2),
        (3, 'Piu', 'PASSARO', 'Calopsita', '2022-11-20', 3);

    INSERT IGNORE INTO servico (id, tipo, descricao, valor, crmv, valor_terceirizado) VALUES
        (1, 1, 'Consulta veterinária', 80.00,  'CRMV12345', NULL),
        (2, 1, 'Banho e tosa',         50.00,  'CRMV67890', NULL),
        (3, 2, 'Exame laboratorial',   60.00,  NULL,        25.00),
        (4, 2, 'Ultrassom',            100.00, NULL,        40.00);

    INSERT IGNORE INTO servico_prestado (id, id_pet, id_servico, valor_cobrado, data) VALUES
        (1, 1, 1, 50.00,  '2026-10-10'),
        (2, 2, 3, 105.00, '2026-10-15'),
        (3, 3, 4, 150.00, '2026-10-20'),
        (4, 1, 2, 50.00,  '2026-10-28');
