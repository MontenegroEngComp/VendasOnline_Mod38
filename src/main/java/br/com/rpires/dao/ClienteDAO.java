package br.com.rpires.dao;

import br.com.rpires.domain.Cliente;

public class ClienteDAO extends GenericDAO<Cliente> implements IClienteDAO {

    public ClienteDAO() {
        super(Cliente.class);
    }

    @Override
    public Cliente buscarPorCpf(String cpf) {
        return entityManager.createQuery("SELECT c FROM Cliente c WHERE c.cpf = :cpf", Cliente.class)
                .setParameter("cpf", cpf)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
