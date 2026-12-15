package br.com.rpires.dao;

import java.util.List;

import br.com.rpires.domain.Cliente;

public interface IClienteDAO {

    Cliente cadastrar(Cliente cliente);

    Cliente alterar(Cliente cliente);

    void excluir(Long id);

    Cliente consultar(Long id);

    List<Cliente> buscarTodos();

    // Devolve null quando não encontra.
    Cliente buscarPorCpf(String cpf);
}
