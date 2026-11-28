package br.ufrrj.sgha.dao;

import java.util.List;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import br.ufrrj.sgha.persistencia.JPAUtil;

/**
 * Operações comuns de persistência. Cada chamada abre e fecha seu EntityManager;
 * operações de escrita são executadas em uma transação explícita.
 */
public abstract class DAOGenerico<T> {

    private final Class<T> tipoEntidade;

    protected DAOGenerico(Class<T> tipoEntidade) {
        this.tipoEntidade = tipoEntidade;
    }

    public T salvar(T entidade) {
        return emTransacional(em -> {
            if (em.contains(entidade)) {
                return entidade;
            }
            return em.merge(entidade);
        });
    }

    public T buscarPorId(Long id) {
        return emAberto(em -> em.find(tipoEntidade, id));
    }

    public List<T> listarTodos() {
        return emAberto(em -> em.createQuery(
                "SELECT entidade FROM " + tipoEntidade.getSimpleName() + " entidade", tipoEntidade)
                .getResultList());
    }

    protected <R> R emAberto(Function<EntityManager, R> operacao) {
        EntityManager em = obterFabrica().createEntityManager();
        try {
            return operacao.apply(em);
        } finally {
            em.close();
        }
    }

    protected <R> R emTransacional(Function<EntityManager, R> operacao) {
        EntityManager em = obterFabrica().createEntityManager();
        EntityTransaction transacao = em.getTransaction();
        try {
            transacao.begin();
            R resultado = operacao.apply(em);
            transacao.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (transacao.isActive()) {
                transacao.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private EntityManagerFactory obterFabrica() {
        return JPAUtil.obterFabrica();
    }
}
