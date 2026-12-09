package service;

import exception.RegraNegocioException;
import model.Cliente;
import model.Pet;
import model.ServicoPrestado;
import repository.ServicoPrestadoRepository;

import java.time.LocalDate;
import java.util.ArrayList;

public class ServicoPrestadoService {
    private ServicoPrestadoRepository repository;

    public ServicoPrestadoService(ServicoPrestadoRepository repository) {
        this.repository = repository;
    }
    // aplica as regras de negócio antes de persistir
    public void adicionar(ServicoPrestado servicoPrestado) {
        if (servicoPrestado.getData() == null
                || servicoPrestado.getData().isBefore(LocalDate.now())) {
            throw new RegraNegocioException(
                    "Não é permitido cadastrar um serviço prestado no passado.");
        }
        if (servicoPrestado.getValorCobrado() < 0) {
            throw new RegraNegocioException(
                    "O valor cobrado não pode ser negativo.");
        }
        repository.adicionar(servicoPrestado);
    }

    // os métodos abaixo não têm regra de negócio: apenas repassam ao repository

    public ServicoPrestado buscarPorId(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<ServicoPrestado> listar() {
        return repository.listar();
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }

    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return repository.buscarPorPeriodo(inicio, fim);
    }

    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return repository.buscarPorCliente(cliente);
    }

    public double maiorValorPorCliente(Cliente cliente) {
        return repository.maiorValorPorCliente(cliente);
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        return repository.buscarBichosPorNomeDono(nomeDono);
    }

}
