package br.com.rpires.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import br.com.rpires.dao.IClienteDAO;
import br.com.rpires.domain.Cliente;
import br.com.rpires.exceptions.NegocioException;

public class ClienteServiceTest {

    private final IClienteService service = new ClienteService(new ClienteDaoFalso());

    @Test
    public void cadastraGuardandoSoOsNumeros() throws NegocioException {
        service.cadastrar(criarCliente("529.982.247-25"));

        Cliente salvo = service.buscarTodos().get(0);
        assertEquals("52998224725", salvo.getCpf());
        assertEquals("11999998888", salvo.getTelefone());
    }

    @Test
    public void naoCadastraCpfInvalido() {
        assertThrows(NegocioException.class, () -> service.cadastrar(criarCliente("529.982.247-26")));
        assertEquals(0, service.buscarTodos().size());
    }

    @Test
    public void naoCadastraCpfRepetido() throws NegocioException {
        service.cadastrar(criarCliente("529.982.247-25"));

        assertThrows(NegocioException.class, () -> service.cadastrar(criarCliente("52998224725")));
        assertEquals(1, service.buscarTodos().size());
    }

    @Test
    public void alteraMantendoOMesmoCpf() throws NegocioException {
        service.cadastrar(criarCliente("529.982.247-25"));
        Cliente cliente = service.buscarTodos().get(0);

        cliente.setNome("Rodrigo Pires");
        service.alterar(cliente);

        assertEquals("Rodrigo Pires", service.consultar(cliente.getId()).getNome());
    }

    @Test
    public void naoAlteraClienteJaExcluido() throws NegocioException {
        service.cadastrar(criarCliente("529.982.247-25"));
        Cliente cliente = service.buscarTodos().get(0);
        service.excluir(cliente.getId());

        assertThrows(NegocioException.class, () -> service.alterar(cliente));
        assertEquals(0, service.buscarTodos().size());
    }

    private Cliente criarCliente(String cpf) {
        Cliente cliente = new Cliente();
        cliente.setNome("Rodrigo");
        cliente.setCpf(cpf);
        cliente.setTelefone("(11) 99999-8888");
        return cliente;
    }

    private static class ClienteDaoFalso implements IClienteDAO {

        private final List<Cliente> clientes = new ArrayList<>();

        @Override
        public Cliente cadastrar(Cliente cliente) {
            cliente.setId(clientes.size() + 1L);
            clientes.add(cliente);
            return cliente;
        }

        @Override
        public Cliente alterar(Cliente cliente) {
            // Como o merge da JPA: se não existe, cadastra.
            return consultar(cliente.getId()) == null ? cadastrar(cliente) : cliente;
        }

        @Override
        public void excluir(Long id) {
            clientes.removeIf(c -> c.getId().equals(id));
        }

        @Override
        public Cliente consultar(Long id) {
            return clientes.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
        }

        @Override
        public List<Cliente> buscarTodos() {
            return clientes;
        }

        @Override
        public Cliente buscarPorCpf(String cpf) {
            return clientes.stream().filter(c -> c.getCpf().equals(cpf)).findFirst().orElse(null);
        }
    }
}
