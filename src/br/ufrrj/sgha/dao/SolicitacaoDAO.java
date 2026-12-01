package br.ufrrj.sgha.dao;

import java.util.List;
import java.util.function.BiConsumer;

import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;

public class SolicitacaoDAO extends DAOGenerico<Solicitacao> {

    public SolicitacaoDAO() {
        super(Solicitacao.class);
    }

    public List<Solicitacao> listarPorMatriculaDiscente(String matricula) {
        return emAberto(em -> em.createQuery(
                "SELECT solicitacao FROM Solicitacao solicitacao "
                        + "JOIN FETCH solicitacao.discente discente "
                        + "WHERE discente.matricula = :matricula "
                        + "ORDER BY solicitacao.dataCriacao DESC",
                Solicitacao.class)
                .setParameter("matricula", matricula)
                .getResultList());
    }

    public List<Solicitacao> listarTodasComDiscente() {
        return emAberto(em -> em.createQuery(
                "SELECT solicitacao FROM Solicitacao solicitacao "
                        + "JOIN FETCH solicitacao.discente "
                        + "ORDER BY solicitacao.dataCriacao DESC",
                Solicitacao.class)
                .getResultList());
    }

    public List<Solicitacao> listarFilaDaComissao(ComissaoDestino comissao) {
        return emAberto(em -> em.createQuery(
                "SELECT solicitacao FROM Solicitacao solicitacao "
                        + "JOIN FETCH solicitacao.discente "
                        + "WHERE solicitacao.comissaoDestino = :comissao "
                        + "AND solicitacao.status IN :status "
                        + "ORDER BY solicitacao.dataCriacao ASC",
                Solicitacao.class)
                .setParameter("comissao", comissao)
                .setParameter("status", List.of(StatusSolicitacao.ENVIADA, StatusSolicitacao.RECURSO))
                .getResultList());
    }

    public List<Solicitacao> listarRecursosColegiados() {
        return emAberto(em -> em.createQuery(
                "SELECT solicitacao FROM Solicitacao solicitacao "
                        + "JOIN FETCH solicitacao.discente "
                        + "WHERE solicitacao.status = :status ORDER BY solicitacao.dataCriacao ASC",
                Solicitacao.class)
                .setParameter("status", StatusSolicitacao.RECURSO_COLEGIADO)
                .getResultList());
    }

    public Long criarEEnviar(Long discenteId, String titulo, String caminhoComprovante,
            ComissaoDestino comissao, int horas, String observacao) {
        return emTransacional(em -> {
            Discente discente = em.find(Discente.class, discenteId);
            if (discente == null) {
                throw new IllegalArgumentException("Discente não encontrado: " + discenteId);
            }
            Solicitacao solicitacao = discente.criarSolicitacao(
                    titulo, caminhoComprovante, comissao, horas, observacao);
            solicitacao.enviar(discente);
            em.persist(solicitacao);
            return solicitacao.getId();
        });
    }

    public void operarComoDiscente(Long solicitacaoId, Long discenteId,
            BiConsumer<Solicitacao, Discente> operacao) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, solicitacaoId);
            Discente discente = em.find(Discente.class, discenteId);
            if (solicitacao == null || discente == null) {
                throw new IllegalArgumentException("Solicitação ou discente não encontrado.");
            }
            operacao.accept(solicitacao, discente);
            return null;
        });
    }

    public void operarComoMandato(Long solicitacaoId, Long mandatoId,
            BiConsumer<Solicitacao, Mandato> operacao) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, solicitacaoId);
            Mandato mandato = em.find(Mandato.class, mandatoId);
            if (solicitacao == null || mandato == null) {
                throw new IllegalArgumentException("Solicitação ou mandato não encontrado.");
            }
            operacao.accept(solicitacao, mandato);
            return null;
        });
    }

    /** Exclusão física protegida pela regra de domínio: somente solicitações ainda CRIADA. */
    public void excluirRascunho(Long id) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, id);
            if (solicitacao == null) {
                throw new IllegalArgumentException("Solicitação não encontrada: " + id);
            }
            solicitacao.validarExclusao();
            em.remove(solicitacao);
            return null;
        });
    }
}
