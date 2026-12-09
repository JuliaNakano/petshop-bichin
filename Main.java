import controller.ClienteController;
import controller.PetController;
import controller.ServicoController;
import controller.ServicoPrestadoController;
import repository.ClienteRepository;
import repository.Conexao;
import repository.PetRepository;
import repository.ServicoPrestadoRepository;
import repository.ServicoRepository;
import service.ServicoPrestadoService;
import view.UI_Cmd;
import view.UiCmdCliente;
import view.UiCmdPet;
import view.UiCmdServico;
import view.UiCmdServicoPrestado;

public class Main {

    public static void main(String[] args) {

        /*
         * ========================================
         * BANCO DE DADOS
         * Sem conexão com o MySQL o sistema não tem onde salvar, então encerra.
         * ========================================
         */
        if (!Conexao.testarConexao()) {
            System.out.println("Verifique se o MySQL está ligado, se o banco foi criado "
                    + "(sql/petshop_bichin.sql) e se o db.properties está correto.");
            return;
        }

        /*
         * ========================================
         * REPOSITORIES (camada de persistência)
         * Salvam e leem os dados no MySQL e serão injetados nos controllers.
         * ========================================
         */
        ClienteRepository clienteRepository = new ClienteRepository();
        PetRepository petRepository = new PetRepository();
        ServicoRepository servicoRepository = new ServicoRepository();
        ServicoPrestadoRepository servicoPrestadoRepository = new ServicoPrestadoRepository();

        /*
         * ========================================
         * CONTROLLERS (intermediam a visão e os repositories)
         * ========================================
         */
        ClienteController clienteController = new ClienteController(clienteRepository);
        PetController petController = new PetController(petRepository, clienteRepository);
        ServicoController servicoController = new ServicoController(servicoRepository);
        // camada de serviço: regras de negócio do ServicoPrestado
        ServicoPrestadoService servicoPrestadoService =
                new ServicoPrestadoService(servicoPrestadoRepository);
        ServicoPrestadoController servicoPrestadoController = new ServicoPrestadoController(
                servicoPrestadoService, petRepository, servicoRepository);

        /*
         * ========================================
         * TELAS (uma classe de interface para cada opção do menu)
         * ========================================
         */
        UiCmdCliente uiCmdCliente = new UiCmdCliente(clienteController);
        UiCmdPet uiCmdPet = new UiCmdPet(petController, clienteController);
        UiCmdServico uiCmdServico = new UiCmdServico(servicoController);
        UiCmdServicoPrestado menuServicoPrestado = new UiCmdServicoPrestado(
                servicoPrestadoController, clienteController, servicoController, petController);

        /*
         * ========================================
         * MENU PRINCIPAL
         * ========================================
         */
        UI_Cmd uiCmd = new UI_Cmd(uiCmdCliente, uiCmdPet, uiCmdServico, menuServicoPrestado);
        uiCmd.iniciar();
    }
}
