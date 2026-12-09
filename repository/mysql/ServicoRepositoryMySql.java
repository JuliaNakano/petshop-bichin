package repository.mysql;

import exception.PersistenciaException;
import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import repository.ServicoRepository;

import java.sql.*;
import java.util.ArrayList;

// Aqui fica a versão do repositório de serviços que conversa com o MySQL.
// A conexão é recebida pronta para esta classe não depender de como ela foi criada.
public class ServicoRepositoryMySql extends ServicoRepository {

    private final Connection conexao;

    public ServicoRepositoryMySql(Connection conexao) {
        this.conexao = conexao;
    }

    @Override
    public void adicionar(Servico servico) {
        String sql = "INSERT INTO servico (id, descricao, valor, tipo, crmv, valor_terceirizado) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, servico);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível cadastrar o serviço.", e);
        }
    }

    @Override
    public Servico buscarPorId(int id) {
        String sql = "SELECT * FROM servico WHERE id = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montarServico(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o serviço.", e);
        }
    }

    @Override
    public ArrayList<Servico> listar() {
        ArrayList<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM servico ORDER BY id";
        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) lista.add(montarServico(rs));
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os serviços.", e);
        }
    }

    @Override
    public boolean alterar(int id, Servico servico) {
        String sql = "UPDATE servico SET descricao=?, valor=?, tipo=?, crmv=?, valor_terceirizado=? WHERE id=?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, servico);
            stmt.setInt(6, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível alterar o serviço.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        String sql = "DELETE FROM servico WHERE id=?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível remover o serviço. Verifique se ele já foi utilizado.", e);
        }
    }

    // Salva os campos comuns e também os campos específicos de cada tipo.
    private void preencher(PreparedStatement stmt, Servico servico) throws SQLException {
        stmt.setInt(1, servico.getId());
        stmt.setString(2, servico.getDescricao());
        stmt.setDouble(3, servico.getValor());
        if (servico instanceof ServicoInterno interno) {
            stmt.setInt(4, 1);
            stmt.setString(5, interno.getCrmv());
            stmt.setNull(6, Types.DECIMAL);
        } else if (servico instanceof ServicoExterno externo) {
            stmt.setInt(4, 2);
            stmt.setNull(5, Types.VARCHAR);
            stmt.setDouble(6, externo.getValorTerceirizado());
        } else {
            throw new PersistenciaException("Tipo de serviço não reconhecido.");
        }
    }

    // Lê o tipo salvo e recria a classe correta (interna ou externa).
    private Servico montarServico(ResultSet rs) throws SQLException {
        int tipo = rs.getInt("tipo");
        int id = rs.getInt("id");
        String descricao = rs.getString("descricao");
        double valor = rs.getDouble("valor");
        if (tipo == 1) return new ServicoInterno(id, descricao, valor, rs.getString("crmv"));
        if (tipo == 2) return new ServicoExterno(id, descricao, valor, rs.getDouble("valor_terceirizado"));
        throw new PersistenciaException("O banco possui um tipo de serviço inválido para o código " + id + ".");
    }
}
