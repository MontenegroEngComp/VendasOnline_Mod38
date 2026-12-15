package br.com.rpires.controller;

import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.com.rpires.domain.Cliente;
import br.com.rpires.exceptions.NegocioException;
import br.com.rpires.service.IClienteService;

// Na página, esta classe se chama clienteController.
@Named
@ViewScoped
public class ClienteController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private IClienteService clienteService;

    private Cliente cliente;
    private List<Cliente> clientes;

    // Roda uma vez, quando a página é aberta.
    @PostConstruct
    public void init() {
        cliente = new Cliente();
        clientes = clienteService.buscarTodos();
    }

    public void cadastrar() {
        boolean salvou = salvar(() -> clienteService.cadastrar(cliente), "Cliente cadastrado");
        if (!salvou) {
            // O id é preenchido antes da gravação. Se ela falha, o cliente continua sendo novo.
            cliente.setId(null);
        }
    }

    public void atualizar() {
        salvar(() -> clienteService.alterar(cliente), "Cliente atualizado");
    }

    public void excluir(Cliente selecionado) {
        salvar(() -> clienteService.excluir(selecionado.getId()), "Cliente excluído");
    }

    // Busca de novo no banco, para não alterar a linha da tabela antes de salvar.
    public void editar(Cliente selecionado) {
        cliente = clienteService.consultar(selecionado.getId());
        if (cliente == null) {
            init();
            avisar(FacesMessage.SEVERITY_WARN, "Este cliente já foi excluído");
        }
    }

    public void cancelar() {
        cliente = new Cliente();
    }

    // Decide qual botão aparece: Cadastrar ou Atualizar.
    public boolean isEditando() {
        return cliente.getId() != null;
    }

    private boolean salvar(Operacao operacao, String mensagem) {
        try {
            operacao.executar();
            init();
            avisar(FacesMessage.SEVERITY_INFO, mensagem);
            return true;
        } catch (NegocioException e) {
            avisar(FacesMessage.SEVERITY_WARN, e.getMessage());
        } catch (RuntimeException e) {
            avisar(FacesMessage.SEVERITY_ERROR, "Não foi possível concluir. Tente novamente");
        }
        return false;
    }

    private void avisar(FacesMessage.Severity tipo, String texto) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(tipo, texto, null));
    }

    @FunctionalInterface
    private interface Operacao {
        void executar() throws NegocioException;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Cliente> getClientes() {
        return clientes;
    }
}
