package br.ufrrj.sgha.dao;

import java.util.List;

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

    public List<Solicitacao> listarFilaDaComissao(ComissaoDestino comissao) {
        return emAberto(em -> em.createQuery(
                "SELECT solicitacao FROM Solicitacao solicitacao "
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
                        + "WHERE solicitacao.status = :status ORDER BY solicitacao.dataCriacao ASC",
                Solicitacao.class)
                .setParameter("status", StatusSolicitacao.RECURSO_COLEGIADO)
                .getResultList());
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
