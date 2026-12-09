
package controller;

import exception.RegraNegocioException;
import model.Servico;
import model.ServicoInterno;
import model.ServicoExterno;
import repository.ServicoRepository;

import java.util.ArrayList;

/**
 * Camada de controle dos serviços.
 * Recebe o repository pelo construtor e repassa as solicitações da visão.
 */

public class ServicoController {

    private ServicoRepository repository;

    public ServicoController(ServicoRepository repository) {
        this.repository = repository;
    }

    // o código do serviço é gerado pelo banco (AUTO_INCREMENT); retorna o serviço criado
    public Servico adicionar(
            String descricao,
            double valor,
            int tipo,
            String responsavel,
            double valorTerceirizado
    ) {

        Servico servico;

        if (tipo == 1) {
            servico = new ServicoInterno(
                    0, descricao, valor, responsavel
            );

        } else if (tipo == 2) {
            servico = new ServicoExterno(
                    0, descricao, valor, valorTerceirizado
            );

        } else {
            throw new IllegalArgumentException("Tipo de serviço inválido!");
        }

        repository.adicionar(servico);
        return servico;
    }

    public Servico buscar(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<Servico> listar() {
        return repository.listar();
    }

    public boolean alterar(
            int id,
            String descricao,
            double valor,
            int tipo,
            String responsavel,
            double valorTerceirizado
    ) {

        Servico servico;

        if (tipo == 1) {
            servico = new ServicoInterno(
                    id, descricao, valor, responsavel
            );

        } else if (tipo == 2) {
            servico = new ServicoExterno(
                    id, descricao, valor, valorTerceirizado
            );

        } else {
            throw new RegraNegocioException("Tipo de serviço inválido. Escolha 1 para interno ou 2 para externo.");
        }

        return repository.alterar(id, servico);
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
