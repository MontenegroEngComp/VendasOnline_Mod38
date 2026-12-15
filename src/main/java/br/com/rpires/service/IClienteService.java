package br.com.rpires.service;

import java.util.List;

import br.com.rpires.domain.Cliente;
import br.com.rpires.exceptions.NegocioException;

public interface IClienteService {

    void cadastrar(Cliente cliente) throws NegocioException;

    void alterar(Cliente cliente) throws NegocioException;

    void excluir(Long id);

    Cliente consultar(Long id);

    List<Cliente> buscarTodos();
}
