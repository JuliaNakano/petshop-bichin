package repository;

import exception.PersistenciaException;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

/**
 * Camada de persistência dos serviços.
 * Os dados ficam salvos na tabela "servico" do MySQL.
 * A coluna "tipo" diz se o serviço é interno (1) ou externo (2).
 */
public class ServicoRepository {

    private static final int TIPO_INTERNO = 1;
    private static final int TIPO_EXTERNO = 2;

    // colunas do serviço, com apelidos (reaproveitado em ServicoPrestadoRepository)
    static final String COLUNAS_SERVICO =
            "s.id AS servico_id, s.tipo, s.descricao, s.valor, s.crmv, s.valor_terceirizado";

    private static final String SELECT_SERVICO = "SELECT " + COLUNAS_SERVICO + " FROM servico s";

    // adiciona um serviço (interno ou externo); o código é gerado pelo banco e gravado no objeto
    public void adicionar(Servico servico) {
        String sql = "INSERT INTO servico (tipo, descricao, valor, crmv, valor_terceirizado) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherCampos(ps, servico, 1);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    servico.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao adicionar serviço: " + e.getMessage(), e);
        }
    }

    // busca um serviço pelo seu código; null se não existir
    public Servico buscarPorId(int id) {
        String sql = SELECT_SERVICO + " WHERE s.id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarServico(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar serviço: " + e.getMessage(), e);
        }
        return null;
    }

    public ArrayList<Servico> listar() {
        String sql = SELECT_SERVICO + " ORDER BY s.id";
        ArrayList<Servico> servicos = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                servicos.add(montarServico(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar serviços: " + e.getMessage(), e);
        }
        return servicos;
    }

    // altera um serviço existente (pode inclusive trocar o tipo). Retorna false se não encontrou
    public boolean alterar(int id, Servico novo) {
        String sql = "UPDATE servico SET tipo = ?, descricao = ?, valor = ?, crmv = ?, "
                + "valor_terceirizado = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherCampos(ps, novo, 1);
            ps.setInt(6, id);
            novo.setId(id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar serviço: " + e.getMessage(), e);
        }
    }

    // remove um serviço pelo código. Retorna false se não encontrou.
    // o banco não deixa apagar um serviço que já foi prestado (chave estrangeira)
    public boolean remover(int id) {
        String sql = "DELETE FROM servico WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Não é possível apagar: o serviço já foi prestado a algum pet.");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover serviço: " + e.getMessage(), e);
        }
    }

    // preenche tipo, descricao, valor, crmv e valor_terceirizado a partir da posição inicial
    private void preencherCampos(PreparedStatement ps, Servico servico, int inicio) throws SQLException {
        ps.setString(inicio + 1, servico.getDescricao());
        ps.setDouble(inicio + 2, servico.getValor());

        if (servico instanceof ServicoInterno) {
            ps.setInt(inicio, TIPO_INTERNO);
            ps.setString(inicio + 3, ((ServicoInterno) servico).getCrmv());
            ps.setNull(inicio + 4, Types.DECIMAL);
        } else if (servico instanceof ServicoExterno) {
            ps.setInt(inicio, TIPO_EXTERNO);
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setDouble(inicio + 4, ((ServicoExterno) servico).getValorTerceirizado());
        } else {
            throw new IllegalArgumentException("Tipo de serviço desconhecido.");
        }
    }

    // monta um ServicoInterno ou ServicoExterno a partir da linha atual do ResultSet
    static Servico montarServico(ResultSet rs) throws SQLException {
        int id = rs.getInt("servico_id");
        String descricao = rs.getString("descricao");
        double valor = rs.getDouble("valor");

        if (rs.getInt("tipo") == TIPO_INTERNO) {
            return new ServicoInterno(id, descricao, valor, rs.getString("crmv"));
        }
        return new ServicoExterno(id, descricao, valor, rs.getDouble("valor_terceirizado"));
    }
}
