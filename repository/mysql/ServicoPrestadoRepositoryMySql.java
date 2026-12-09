package repository.mysql;

import exception.PersistenciaException;
import model.*;
import repository.ServicoPrestadoRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

// Aqui ficam as consultas de serviços prestados usando o banco de dados.
// Os nomes das tabelas e colunas seguem um padrão; precisam ser conferidos com o SQL final da equipe.
public class ServicoPrestadoRepositoryMySql extends ServicoPrestadoRepository {

    private final Connection conexao;
    private static final String SELECT_COMPLETO =
            "SELECT sp.id AS sp_id, sp.valor_cobrado, sp.data, " +
            "p.id AS pet_id, p.nome AS pet_nome, p.especie, p.raca, p.nascimento, " +
            "c.id AS cliente_id, c.nome AS cliente_nome, c.telefone, " +
            "s.id AS servico_id, s.descricao, s.valor, s.tipo, s.crmv, s.valor_terceirizado " +
            "FROM servico_prestado sp " +
            "JOIN pet p ON p.id = sp.id_pet " +
            "JOIN cliente c ON c.id = p.id_cliente " +
            "JOIN servico s ON s.id = sp.id_servico ";

    public ServicoPrestadoRepositoryMySql(Connection conexao) {
        this.conexao = conexao;
    }

    @Override
    public void adicionar(ServicoPrestado sp) {
        String sql = "INSERT INTO servico_prestado (id, id_pet, id_servico, valor_cobrado, data) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, sp.getId());
            stmt.setInt(2, sp.getPet().getId());
            stmt.setInt(3, sp.getServico().getId());
            stmt.setDouble(4, sp.getValorCobrado());
            stmt.setDate(5, Date.valueOf(sp.getData()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível cadastrar o serviço prestado.", e);
        }
    }

    @Override
    public ServicoPrestado buscarPorId(int id) {
        ArrayList<ServicoPrestado> resultado = consultar(SELECT_COMPLETO + " WHERE sp.id = ?", id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    @Override
    public ArrayList<ServicoPrestado> listar() {
        return consultar(SELECT_COMPLETO + " ORDER BY sp.id");
    }

    @Override
    public boolean alterar(int id, ServicoPrestado sp) {
        String sql = "UPDATE servico_prestado SET id_pet=?, id_servico=?, valor_cobrado=?, data=? WHERE id=?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, sp.getPet().getId());
            stmt.setInt(2, sp.getServico().getId());
            stmt.setDouble(3, sp.getValorCobrado());
            stmt.setDate(4, Date.valueOf(sp.getData()));
            stmt.setInt(5, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível alterar o serviço prestado.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        try (PreparedStatement stmt = conexao.prepareStatement("DELETE FROM servico_prestado WHERE id=?")) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível remover o serviço prestado.", e);
        }
    }

    // Busca os registros dentro do período informado, incluindo as duas datas.
    @Override
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(SELECT_COMPLETO + " WHERE sp.data BETWEEN ? AND ? ORDER BY sp.data", inicio, fim);
    }

    // Busca os serviços prestados aos pets de um cliente específico.
    @Override
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return consultar(SELECT_COMPLETO + " WHERE c.id = ? ORDER BY sp.data", cliente.getId());
    }

    // Retorna o maior valor cobrado para os pets do cliente (zero se não houver registros).
    @Override
    public double maiorValorPorCliente(Cliente cliente) {
        String sql = "SELECT MAX(sp.valor_cobrado) FROM servico_prestado sp " +
                "JOIN pet p ON p.id = sp.id_pet WHERE p.id_cliente = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, cliente.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
                return 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar o maior valor do cliente.", e);
        }
    }

    // Retorna sem repetição os pets atendidos cujo tutor tenha parte do nome informado.
    @Override
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        ArrayList<Pet> pets = new ArrayList<>();
        String sql = "SELECT DISTINCT p.id, p.nome, p.especie, p.raca, p.nascimento, " +
                "c.id AS cliente_id, c.nome AS cliente_nome, c.telefone " +
                "FROM servico_prestado sp JOIN pet p ON p.id=sp.id_pet " +
                "JOIN cliente c ON c.id=p.id_cliente WHERE LOWER(c.nome) LIKE ? ORDER BY p.id";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, "%" + nomeDono.trim().toLowerCase() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(rs.getInt("cliente_id"), rs.getString("cliente_nome"), rs.getString("telefone"));
                    pets.add(new Pet(rs.getInt("id"), rs.getString("nome"),
                            Especie.valueOf(rs.getString("especie").toUpperCase()), rs.getString("raca"),
                            cliente, rs.getDate("nascimento") == null ? null : rs.getDate("nascimento").toLocalDate()));
                }
            }
            return pets;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Não foi possível buscar os pets pelo nome do tutor.", e);
        }
    }

    // Centraliza as consultas que retornam serviços prestados completos.
    private ArrayList<ServicoPrestado> consultar(String sql, Object... parametros) {
        ArrayList<ServicoPrestado> lista = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                Object valor = parametros[i];
                if (valor instanceof LocalDate data) stmt.setDate(i + 1, Date.valueOf(data));
                else stmt.setObject(i + 1, valor);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) lista.add(montarServicoPrestado(rs));
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Não foi possível consultar os serviços prestados.", e);
        }
    }

    // Monta os objetos relacionados para que a aplicação continue usando os mesmos modelos.
    private ServicoPrestado montarServicoPrestado(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("cliente_id"), rs.getString("cliente_nome"), rs.getString("telefone"));
        Date nascimentoSql = rs.getDate("nascimento");
        Pet pet = new Pet(rs.getInt("pet_id"), rs.getString("pet_nome"),
                Especie.valueOf(rs.getString("especie").toUpperCase()), rs.getString("raca"), cliente,
                nascimentoSql == null ? null : nascimentoSql.toLocalDate());

        int tipo = rs.getInt("tipo");
        int idServico = rs.getInt("servico_id");
        String descricao = rs.getString("descricao");
        double valor = rs.getDouble("valor");
        Servico servico;
        if (tipo == 1) servico = new ServicoInterno(idServico, descricao, valor, rs.getString("crmv"));
        else if (tipo == 2) servico = new ServicoExterno(idServico, descricao, valor, rs.getDouble("valor_terceirizado"));
        else throw new PersistenciaException("Tipo de serviço inválido no banco.");

        return new ServicoPrestado(rs.getInt("sp_id"), pet, servico,
                rs.getDouble("valor_cobrado"), rs.getDate("data").toLocalDate());
    }
}
