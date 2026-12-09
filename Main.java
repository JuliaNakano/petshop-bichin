
import controller.ClienteController;
import controller.PetController;
import controller.ServicoController;
import controller.ServicoPrestadoController;

import repository.ClienteRepository;
import repository.Conexao;
import repository.PetRepository;
import repository.ServicoRepository;
import repository.ServicoPrestadoRepository;

import repository.mysql.ServicoPrestadoRepositoryMySql;
import repository.mysql.ServicoRepositoryMySql;

import java.sql.Connection;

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
         * Primeiro verificamos se o MySQL está disponível.
         * ========================================
         */
        if (!Conexao.testarConexao()) {
            System.out.println("Não foi possível iniciar o sistema. Verifique o MySQL e o db.properties.");
            return;
        }

        // Mantém uma conexão aberta enquanto o menu estiver em execução.
        try (Connection conexao = Conexao.conectar()) {

            /*
             * ========================================
             * REPOSITORIES (camada de persistência)
             * Os dados de cliente e pet ficam nos repositórios MySQL da colega.
             * Os serviços e serviços prestados usam os repositórios MySQL criados na Parte B.
             * ========================================
             */
            ClienteRepository clienteRepository = new ClienteRepository();
            PetRepository petRepository = new PetRepository();

            ServicoRepository servicoRepository =
                    new ServicoRepositoryMySql(conexao);

            ServicoPrestadoRepository servicoPrestadoRepository =
                    new ServicoPrestadoRepositoryMySql(conexao);

            /*
             * ========================================
             * CONTROLLERS (intermediam a visão e os repositories)
             * ========================================
             */
            ClienteController clienteController =
                    new ClienteController(clienteRepository);

            PetController petController =
                    new PetController(petRepository, clienteRepository);

            ServicoController servicoController =
                    new ServicoController(servicoRepository);

            // Camada de serviço: aplica as regras de negócio do serviço prestado.
            ServicoPrestadoService servicoPrestadoService =
                    new ServicoPrestadoService(servicoPrestadoRepository);

            ServicoPrestadoController servicoPrestadoController =
                    new ServicoPrestadoController(
                            servicoPrestadoService,
                            petRepository,
                            servicoRepository
                    );

            /*
             * ========================================
             * TELAS (uma classe de interface para cada opção do menu)
             * ========================================
             */
            UiCmdCliente uiCmdCliente =
                    new UiCmdCliente(clienteController);

            UiCmdPet uiCmdPet =
                    new UiCmdPet(petController, clienteController);

            UiCmdServico uiCmdServico =
                    new UiCmdServico(servicoController);

            UiCmdServicoPrestado menuServicoPrestado =
                    new UiCmdServicoPrestado(
                            servicoPrestadoController,
                            clienteController,
                            servicoController,
                            petController
                    );

            /*
             * ========================================
             * MENU PRINCIPAL
             * ========================================
             */
            UI_Cmd uiCmd = new UI_Cmd(
                    uiCmdCliente,
                    uiCmdPet,
                    uiCmdServico,
                    menuServicoPrestado
            );

            uiCmd.iniciar();

        } catch (Exception e) {
            System.out.println(
                    "Erro ao iniciar ou executar o sistema: " + e.getMessage()
            );
        }
    }
}
