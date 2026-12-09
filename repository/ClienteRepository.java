package repository;

import exception.PersistenciaException;

import model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Camada de persistência dos clientes.
 * Os dados ficam salvos na tabela "cliente" do MySQL.
 */
public class ClienteRepository {

    private static final String SELECT_CLIENTE =
            "SELECT id AS cliente_id, nome AS cliente_nome, telefone AS cliente_telefone FROM cliente";

    // insere o cliente; o código é gerado pelo banco (AUTO_INCREMENT) e gravado no objeto
    public void adicionar(Cliente cliente) {
        String sql = "INSERT INTO cliente (nome, telefone) VALUES (?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNome());
            ps.setString(2, cliente.getTelefone());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    cliente.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao adicionar cliente: " + e.getMessage(), e);
        }
    }

    // retorna o cliente com o id informado ou null caso não exista
    public Cliente buscarPorId(int id) {
        String sql = SELECT_CLIENTE + " WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarCliente(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cliente: " + e.getMessage(), e);
        }
        return null;
    }

    public ArrayList<Cliente> listar() {
        String sql = SELECT_CLIENTE + " ORDER BY id";
        ArrayList<Cliente> clientes = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(montarCliente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    // altera o cliente de id informado. Retorna false se não encontrou
    public boolean alterar(int id, Cliente novo) {
        String sql = "UPDATE cliente SET nome = ?, telefone = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, novo.getNome());
            ps.setString(2, novo.getTelefone());
            ps.setInt(3, id);
            novo.setId(id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar cliente: " + e.getMessage(), e);
        }
    }

    // remove o cliente de id informado. Retorna false se não encontrou.
    // o banco não deixa apagar um cliente que ainda tem pets (chave estrangeira)
    public boolean remover(int id) {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Não é possível apagar: o cliente possui pets cadastrados.");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover cliente: " + e.getMessage(), e);
        }
    }

    // monta um Cliente a partir da linha atual do ResultSet
    // (usado também pelos outros repositories, por isso as colunas têm apelidos)
    static Cliente montarCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("cliente_id"),
                rs.getString("cliente_nome"),
                rs.getString("cliente_telefone"));
    }
}
