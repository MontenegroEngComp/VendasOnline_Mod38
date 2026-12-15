package br.com.rpires.service;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.com.rpires.dao.IClienteDAO;
import br.com.rpires.domain.Cliente;
import br.com.rpires.exceptions.NegocioException;
import br.com.rpires.util.CpfUtil;

// Com @Stateless, cada método roda dentro de uma transação aberta pelo servidor.
@Stateless
public class ClienteService implements IClienteService {

    @Inject
    private IClienteDAO clienteDao;

    public ClienteService() {
    }

    // Usado nos testes, sem o servidor.
    ClienteService(IClienteDAO clienteDao) {
        this.clienteDao = clienteDao;
    }

    @Override
    public void cadastrar(Cliente cliente) throws NegocioException {
        validar(cliente);
        clienteDao.cadastrar(cliente);
    }

    @Override
    public void alterar(Cliente cliente) throws NegocioException {
        // Sem esta conferência, o merge cadastraria de novo um cliente já excluído.
        if (clienteDao.consultar(cliente.getId()) == null) {
            throw new NegocioException("Este cliente já foi excluído");
        }
        validar(cliente);
        clienteDao.alterar(cliente);
    }

    @Override
    public void excluir(Long id) {
        clienteDao.excluir(id);
    }

    @Override
    public Cliente consultar(Long id) {
        return clienteDao.consultar(id);
    }

    @Override
    public List<Cliente> buscarTodos() {
        return clienteDao.buscarTodos();
    }

    private void validar(Cliente cliente) throws NegocioException {
        // A tela envia com máscara; o banco guarda só os números.
        cliente.setCpf(CpfUtil.somenteNumeros(cliente.getCpf()));
        cliente.setTelefone(CpfUtil.somenteNumeros(cliente.getTelefone()));

        if (!CpfUtil.isValido(cliente.getCpf())) {
            throw new NegocioException("CPF inválido");
        }
        Cliente existente = clienteDao.buscarPorCpf(cliente.getCpf());
        if (existente != null && !existente.getId().equals(cliente.getId())) {
            throw new NegocioException("Já existe um cliente com esse CPF");
        }
    }
}
