package br.com.rpires.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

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

    @Test
    public void naoAlteraParaOCpfDeOutroCliente() throws NegocioException {
        service.cadastrar(criarCliente("529.982.247-25"));
        service.cadastrar(criarCliente("111.444.777-35"));

        Cliente alterado = criarCliente("529.982.247-25");
        alterado.setId(2L);

        assertThrows(NegocioException.class, () -> service.alterar(alterado));
    }

    @Test
    public void naoAceitaCampoSoComEspacos() {
        assertRecusa(cliente -> cliente.setNome("   "));
        assertRecusa(cliente -> cliente.setEmail(" "));
        assertRecusa(cliente -> cliente.setEndereco(" "));
        assertRecusa(cliente -> cliente.setCidade(" "));
        assertRecusa(cliente -> cliente.setEstado(null));
    }

    @Test
    public void tiraEspacosDasPontas() throws NegocioException {
        Cliente cliente = criarCliente("529.982.247-25");
        cliente.setNome("  Rodrigo Pires ");
        service.cadastrar(cliente);

        assertEquals("Rodrigo Pires", service.buscarTodos().get(0).getNome());
    }

    @Test
    public void aceitaTelefoneFixoERecusaIncompleto() throws NegocioException {
        assertRecusa(cliente -> cliente.setTelefone("(11) 3333-444"));
        assertRecusa(cliente -> cliente.setTelefone("(11) 99999-88887"));

        Cliente cliente = criarCliente("529.982.247-25");
        cliente.setTelefone("(11) 3333-4444");
        service.cadastrar(cliente);

        assertEquals("1133334444", service.buscarTodos().get(0).getTelefone());
    }

    @Test
    public void naoAceitaNumeroZeroOuNegativo() {
        assertRecusa(cliente -> cliente.setNumero(0));
        assertRecusa(cliente -> cliente.setNumero(-5));
        assertRecusa(cliente -> cliente.setNumero(null));
    }

    // Estraga um dado de um cliente certo e confere que ele não é gravado.
    private void assertRecusa(Consumer<Cliente> estragar) {
        Cliente cliente = criarCliente("529.982.247-25");
        estragar.accept(cliente);

        assertThrows(NegocioException.class, () -> service.cadastrar(cliente));
        assertEquals(0, service.buscarTodos().size());
    }

    private Cliente criarCliente(String cpf) {
        Cliente cliente = new Cliente();
        cliente.setNome("Rodrigo");
        cliente.setCpf(cpf);
        cliente.setTelefone("(11) 99999-8888");
        cliente.setEmail("rodrigo@exemplo.com");
        cliente.setEndereco("Rua das Flores");
        cliente.setNumero(100);
        cliente.setCidade("São Paulo");
        cliente.setEstado("SP");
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
