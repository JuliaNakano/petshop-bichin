-- =========================================================
-- Migração: faz o banco gerar o código de pet, servico e
-- servico_prestado (AUTO_INCREMENT), como já acontece com cliente.
--
-- Só precisa rodar UMA vez, em um banco criado com a versão
-- antiga do petshop_bichin.sql. Os dados existentes são mantidos.
-- =========================================================

USE petshop_bichin;

-- as chaves estrangeiras apontam para essas colunas, então as
-- verificações são desligadas só durante a alteração
SET FOREIGN_KEY_CHECKS = 0;

ALTER TABLE pet              MODIFY id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE servico          MODIFY id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE servico_prestado MODIFY id INT NOT NULL AUTO_INCREMENT;

SET FOREIGN_KEY_CHECKS = 1;
