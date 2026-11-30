
package repository;

import model.Servico;
import model.ServicoInterno;
import model.ServicoExterno;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Camada de persistência dos serviços.
 * Os serviços são armazenados em um ArrayList.
 * Aceita serviços internos e externos por meio de herança.
 */
public class ServicoRepository {

    private ArrayList<Servico> servicos;

    public ServicoRepository() {
        this.servicos = new ArrayList<>();
    }

    // Adiciona um serviço (interno ou externo).
    public void adicionar(Servico servico) {
        servicos.add(servico);
    }

    // Busca um serviço pelo seu código.
    public Servico buscarPorId(int id) {
        for (Servico servico : servicos) {
            if (servico.getId() == id) {
                return servico;
            }
        }
        return null;
    }

    // Retorna a lista de serviços.
    public ArrayList<Servico> listar() {
        return servicos;
    }

    // Altera um serviço existente.
    public boolean alterar(int id, Servico novo) {
        for (int i = 0; i < servicos.size(); i++) {

            if (servicos.get(i).getId() == id) {
                novo.setId(id);
                servicos.set(i, novo);
                return true;
            }
        }
        return false;
    }

    // Remove um serviço pelo código.
    public boolean remover(int id) {
        Servico servico = buscarPorId(id);

        if (servico == null) {
            return false;
        }

        return servicos.remove(servico);
    }

    /**
     * Carrega os serviços de um arquivo texto.
     *
     * Formato:
     * 1;id;descricao;valor;crmv
     * 2;id;descricao;valor;valorTerceirizado
     *
     * Tipo 1 = Serviço Interno
     * Tipo 2 = Serviço Externo
     */
    public void carregarDados(String caminho) {

        InputStream entrada = getClass()
                .getClassLoader()
                .getResourceAsStream(caminho);

        try {
            if (entrada == null) {
                entrada = new FileInputStream(caminho);
            }
        } catch (FileNotFoundException e) {
            System.out.println(
                    "Arquivo de serviços não encontrado: " + caminho
            );
            return;
        }

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(
                        entrada,
                        StandardCharsets.UTF_8))) {

            String linha = leitor.readLine(); // Ignora o cabeçalho.

            while ((linha = leitor.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                try {
                    String[] campos = linha.split(";", -1);

                    int tipo = Integer.parseInt(campos[0].trim());
                    int id = Integer.parseInt(campos[1].trim());

                    String descricao = campos[2].trim();

                    double valor = Double.parseDouble(
                            campos[3].trim().replace(",", ".")
                    );

                    Servico servico;

                    if (tipo == 1) {

                        String crmv = campos[4].trim();

                        servico = new ServicoInterno(
                                id,
                                descricao,
                                valor,
                                crmv
                        );

                    } else if (tipo == 2) {

                        double valorTerceirizado = Double.parseDouble(
                                campos[4].trim().replace(",", ".")
                        );

                        servico = new ServicoExterno(
                                id,
                                descricao,
                                valor,
                                valorTerceirizado
                        );

                    } else {
                        System.out.println(
                                "Tipo de serviço inválido: " + linha
                        );
                        continue;
                    }

                    servicos.add(servico);

                } catch (NumberFormatException |
                         ArrayIndexOutOfBoundsException e) {

                    System.out.println(
                            "Linha inválida ignorada: " + linha
                    );
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Erro ao ler o arquivo de serviços: "
                            + e.getMessage()
            );
        }
    }
}
