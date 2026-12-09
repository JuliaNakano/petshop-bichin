package controller;

import model.Cliente;
import model.Especie;
import model.Pet;
import repository.ClienteRepository;
import repository.PetRepository;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Camada de controle dos pets.
 * Recebe os repositories pelo construtor e repassa as solicitações da visão.
 */
public class PetController {

    private PetRepository repository;
    private ClienteRepository repositoryCliente;

    public PetController(PetRepository repository, ClienteRepository repositoryCliente) {
        this.repository = repository;
        this.repositoryCliente = repositoryCliente;
    }

    // um pet só existe com um cliente (composição): o cliente precisa já estar cadastrado.
    // o código do pet é gerado pelo banco (AUTO_INCREMENT); retorna o pet criado
    public Pet adicionar(String nome, Especie especie, String raca,
                         LocalDate nascimento, int idCliente) {
        Cliente cliente = repositoryCliente.buscarPorId(idCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }

        Pet pet = new Pet(0, nome, especie, raca, cliente, nascimento);
        repository.adicionar(pet);
        return pet;
    }

    public Pet buscar(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<Pet> listar() {
        return repository.listar();
    }

    public boolean alterar(int id, String nome, Especie especie, String raca,
                           LocalDate nascimento, int idCliente) {
        Cliente cliente = repositoryCliente.buscarPorId(idCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        return repository.alterar(
                id, new Pet(id, nome, especie, raca, cliente, nascimento)
        );
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
