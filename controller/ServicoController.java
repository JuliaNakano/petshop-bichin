
package controller;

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

    public void adicionar(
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
            System.out.println("Tipo de serviço inválido!");
            return;
        }

        repository.adicionar(servico);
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
            System.out.println("Tipo de serviço inválido!");
            return false;
        }

        return repository.alterar(id, servico);
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
