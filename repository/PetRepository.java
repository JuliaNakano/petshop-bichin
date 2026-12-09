package repository;

import exception.PersistenciaException;

import model.Especie;
import model.Pet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Camada de persistência dos pets.
 * Os dados ficam salvos na tabela "pet" do MySQL.
 * As consultas fazem JOIN com "cliente" para já montar o dono do pet.
 */
public class PetRepository {

    // colunas do pet e do seu cliente, com apelidos (reaproveitado em ServicoPrestadoRepository)
    static final String COLUNAS_PET =
            "p.id AS pet_id, p.nome AS pet_nome, p.especie, p.raca, p.nascimento, "
            + "c.id AS cliente_id, c.nome AS cliente_nome, c.telefone AS cliente_telefone";

    private static final String SELECT_PET =
            "SELECT " + COLUNAS_PET + " FROM pet p JOIN cliente c ON c.id = p.id_cliente";

    // insere o pet; o código é gerado pelo banco (AUTO_INCREMENT) e gravado no objeto
    public void adicionar(Pet pet) {
        String sql = "INSERT INTO pet (nome, especie, raca, nascimento, id_cliente) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherCampos(ps, pet, 1);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    pet.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao adicionar pet: " + e.getMessage(), e);
        }
    }

    // retorna o pet com o id informado ou null caso não exista
    public Pet buscarPorId(int id) {
        String sql = SELECT_PET + " WHERE p.id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarPet(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pet: " + e.getMessage(), e);
        }
        return null;
    }

    public ArrayList<Pet> listar() {
        String sql = SELECT_PET + " ORDER BY p.id";
        ArrayList<Pet> pets = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pets.add(montarPet(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pets: " + e.getMessage(), e);
        }
        return pets;
    }

    // altera o pet de id informado. Retorna false se não encontrou
    public boolean alterar(int id, Pet novo) {
        String sql = "UPDATE pet SET nome = ?, especie = ?, raca = ?, nascimento = ?, id_cliente = ? "
                + "WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherCampos(ps, novo, 1);
            ps.setInt(6, id);
            novo.setId(id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar pet: " + e.getMessage(), e);
        }
    }

    // remove o pet de id informado. Retorna false se não encontrou.
    // o banco não deixa apagar um pet que já tem serviços prestados (chave estrangeira)
    public boolean remover(int id) {
        String sql = "DELETE FROM pet WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Não é possível apagar: o pet possui serviços prestados.");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover pet: " + e.getMessage(), e);
        }
    }

    // preenche nome, especie, raca, nascimento e id_cliente a partir da posição inicial
    private void preencherCampos(PreparedStatement ps, Pet pet, int inicio) throws SQLException {
        ps.setString(inicio, pet.getNome());
        ps.setString(inicio + 1, pet.getEspecie().name());
        ps.setString(inicio + 2, pet.getRaca());
        ps.setObject(inicio + 3, pet.getNascimento());
        ps.setInt(inicio + 4, pet.getCliente().getId());
    }

    // monta um Pet (com o seu cliente) a partir da linha atual do ResultSet
    static Pet montarPet(ResultSet rs) throws SQLException {
        return new Pet(
                rs.getInt("pet_id"),
                rs.getString("pet_nome"),
                Especie.valueOf(rs.getString("especie")),
                rs.getString("raca"),
                ClienteRepository.montarCliente(rs),
                rs.getObject("nascimento", LocalDate.class));
    }
}
