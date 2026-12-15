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
        cliente.setNome(obrigatorio("Nome", cliente.getNome()));
        cliente.setEmail(obrigatorio("E-mail", cliente.getEmail()));
        cliente.setEndereco(obrigatorio("Endereço", cliente.getEndereco()));
        cliente.setCidade(obrigatorio("Cidade", cliente.getCidade()));
        cliente.setEstado(obrigatorio("Estado", cliente.getEstado()));

        if (!cliente.getTelefone().matches("\\d{10,11}")) {
            throw new NegocioException("Telefone inválido: digite o DDD e o número");
        }
        if (cliente.getNumero() == null || cliente.getNumero() <= 0) {
            throw new NegocioException("O número precisa ser maior que zero");
        }
        if (!CpfUtil.isValido(cliente.getCpf())) {
            throw new NegocioException("CPF inválido");
        }
        Cliente existente = clienteDao.buscarPorCpf(cliente.getCpf());
        if (existente != null && !existente.getId().equals(cliente.getId())) {
            throw new NegocioException("Já existe um cliente com esse CPF");
        }
    }

    // Tira os espaços das pontas. Um campo só com espaços conta como vazio.
    private String obrigatorio(String campo, String valor) throws NegocioException {
        if (valor == null || valor.isBlank()) {
            throw new NegocioException(campo + ": preencha este campo");
        }
        return valor.strip();
    }
}
