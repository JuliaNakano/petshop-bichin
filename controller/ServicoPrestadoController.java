package controller;

import exception.RegraNegocioException;

import model.Cliente;
import model.Pet;
import model.Servico;
import model.ServicoPrestado;
import repository.PetRepository;
import service.ServicoPrestadoService;
import repository.ServicoRepository;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Camada de controle dos serviços prestados.
 * Recebe os repositories pelo construtor e repassa as solicitações da visão.
 */
public class ServicoPrestadoController {

    private ServicoPrestadoService service;
    private PetRepository repositoryPet;
    private ServicoRepository repositoryServico;

    public ServicoPrestadoController(ServicoPrestadoService service, PetRepository repositoryPet,ServicoRepository repositoryServico) {
        this.service = service;
        this.repositoryPet = repositoryPet;
        this.repositoryServico = repositoryServico;
    }

    // monta o serviço prestado a partir dos ids informados e o adiciona
    public void adicionar(int id, int idPet, int idServico, double valorCobrado, LocalDate data) {
        if (service.buscarPorId(id) != null) {
            throw new RegraNegocioException("Já existe um serviço prestado com esse código.");
        }

        Pet pet = repositoryPet.buscarPorId(idPet);
        if (pet == null) {
            throw new RegraNegocioException("Pet não encontrado.");
        }

        Servico servico = repositoryServico.buscarPorId(idServico);
        if (servico == null) {
            throw new RegraNegocioException("Serviço não encontrado.");
        }

        service.adicionar(new ServicoPrestado(id, pet, servico, valorCobrado, data));
    }

    public ServicoPrestado buscar(int id) {
        return service.buscarPorId(id);
    }

    public ArrayList<ServicoPrestado> listar() {
        return service.listar();
    }

    public boolean removerServicoPrestado(int id) {
        return service.remover(id);
    }

    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return service.buscarPorPeriodo(inicio, fim);
    }

    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return service.buscarPorCliente(cliente);
    }

    public double maiorValorPorCliente(Cliente cliente) {
        return service.maiorValorPorCliente(cliente);
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        return service.buscarBichosPorNomeDono(nomeDono);
    }
}