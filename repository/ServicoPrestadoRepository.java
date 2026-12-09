package repository;

import exception.PersistenciaException;

import model.Cliente;
import model.Pet;
import model.ServicoPrestado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Camada de persistência dos serviços prestados.
 * Os dados ficam salvos na tabela "servico_prestado" do MySQL.
 * As consultas fazem JOIN com pet, cliente e servico para montar os objetos completos.
 */
public class ServicoPrestadoRepository {

    private static final String SELECT_SERVICO_PRESTADO =
            "SELECT sp.id AS sp_id, sp.valor_cobrado, sp.data, "
            + PetRepository.COLUNAS_PET + ", "
            + ServicoRepository.COLUNAS_SERVICO
            + " FROM servico_prestado sp"
            + " JOIN pet p ON p.id = sp.id_pet"
            + " JOIN cliente c ON c.id = p.id_cliente"
            + " JOIN servico s ON s.id = sp.id_servico";

    // insere o serviço prestado; o código é gerado pelo banco (AUTO_INCREMENT) e gravado no objeto
    public void adicionar(ServicoPrestado servicoPrestado) {
        String sql = "INSERT INTO servico_prestado (id_pet, id_servico, valor_cobrado, data) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherCampos(ps, servicoPrestado, 1);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    servicoPrestado.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Não foi possível salvar: pet ou serviço inexistente.");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao adicionar serviço prestado: " + e.getMessage(), e);
        }
    }

    public ArrayList<ServicoPrestado> listar() {
        return consultar(SELECT_SERVICO_PRESTADO + " ORDER BY sp.id");
    }

    // retorna o serviço prestado com o id informado ou null caso não exista
    public ServicoPrestado buscarPorId(int id) {
        ArrayList<ServicoPrestado> resultado =
                consultar(SELECT_SERVICO_PRESTADO + " WHERE sp.id = ?", id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    // altera o serviço prestado de id informado. Retorna false se não encontrou
    public boolean alterar(int id, ServicoPrestado novo) {
        String sql = "UPDATE servico_prestado SET id_pet = ?, id_servico = ?, valor_cobrado = ?, data = ? "
                + "WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherCampos(ps, novo, 1);
            ps.setInt(5, id);
            novo.setId(id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar serviço prestado: " + e.getMessage(), e);
        }
    }

    // remove o serviço prestado de id informado. Retorna false se não encontrou
    public boolean remover(int id) {
        String sql = "DELETE FROM servico_prestado WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover serviço prestado: " + e.getMessage(), e);
        }
    }

    // retorna os serviços prestados entre as duas datas (incluindo as extremidades)
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(SELECT_SERVICO_PRESTADO + " WHERE sp.data BETWEEN ? AND ? ORDER BY sp.data",
                inicio, fim);
    }

    // retorna os serviços prestados aos pets do cliente informado
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        if (cliente == null) {
            return new ArrayList<>();
        }
        return consultar(SELECT_SERVICO_PRESTADO + " WHERE c.id = ? ORDER BY sp.data",
                cliente.getId());
    }

    // retorna o maior valor cobrado em um serviço dos pets do cliente (0 se não houver)
    public double maiorValorPorCliente(Cliente cliente) {
        if (cliente == null) {
            return 0;
        }
        String sql = "SELECT COALESCE(MAX(sp.valor_cobrado), 0) FROM servico_prestado sp "
                + "JOIN pet p ON p.id = sp.id_pet WHERE p.id_cliente = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cliente.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar maior valor: " + e.getMessage(), e);
        }
    }

    // retorna os pets atendidos (sem repetição) cujo dono tem o nome informado
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        String sql = "SELECT DISTINCT " + PetRepository.COLUNAS_PET
                + " FROM servico_prestado sp"
                + " JOIN pet p ON p.id = sp.id_pet"
                + " JOIN cliente c ON c.id = p.id_cliente"
                + " WHERE c.nome LIKE ? ORDER BY p.id";
        ArrayList<Pet> bichos = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nomeDono.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bichos.add(PetRepository.montarPet(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar animais do dono: " + e.getMessage(), e);
        }
        return bichos;
    }

    // executa um SELECT de serviços prestados com os parâmetros informados
    private ArrayList<ServicoPrestado> consultar(String sql, Object... parametros) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(montarServicoPrestado(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar serviços prestados: " + e.getMessage(), e);
        }
        return resultado;
    }

    // preenche id_pet, id_servico, valor_cobrado e data a partir da posição inicial
    private void preencherCampos(PreparedStatement ps, ServicoPrestado sp, int inicio) throws SQLException {
        ps.setInt(inicio, sp.getPet().getId());
        ps.setInt(inicio + 1, sp.getServico().getId());
        ps.setDouble(inicio + 2, sp.getValorCobrado());
        ps.setObject(inicio + 3, sp.getData());
    }

    private ServicoPrestado montarServicoPrestado(ResultSet rs) throws SQLException {
        return new ServicoPrestado(
                rs.getInt("sp_id"),
                PetRepository.montarPet(rs),
                ServicoRepository.montarServico(rs),
                rs.getDouble("valor_cobrado"),
                rs.getObject("data", LocalDate.class));
    }
}
