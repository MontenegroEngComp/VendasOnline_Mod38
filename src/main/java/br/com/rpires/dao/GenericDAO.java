package br.com.rpires.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

// O servidor entrega o EntityManager pronto e controla a transação.
public abstract class GenericDAO<T> {

    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> classe;

    protected GenericDAO(Class<T> classe) {
        this.classe = classe;
    }

    public T cadastrar(T entidade) {
        entityManager.persist(entidade);
        return entidade;
    }

    public T alterar(T entidade) {
        return entityManager.merge(entidade);
    }

    public void excluir(Long id) {
        T entidade = entityManager.find(classe, id);
        if (entidade != null) {
            entityManager.remove(entidade);
        }
    }

    public T consultar(Long id) {
        return entityManager.find(classe, id);
    }

    public List<T> buscarTodos() {
        String jpql = "SELECT e FROM " + classe.getSimpleName() + " e ORDER BY e.id";
        return entityManager.createQuery(jpql, classe).getResultList();
    }
}
