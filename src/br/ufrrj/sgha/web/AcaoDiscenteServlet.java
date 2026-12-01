package br.ufrrj.sgha.web;

import java.io.IOException;

import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/discente/solicitacoes/acao")
public class AcaoDiscenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        try {
            Long solicitacaoId = Long.valueOf(request.getParameter("solicitacaoId"));
            String action = request.getParameter("acao");
            solicitacaoDAO.operarComoDiscente(solicitacaoId, discenteId, (solicitacao, discente) -> {
                if ("cancelar".equals(action)) {
                    solicitacao.cancelar(discente);
                } else if ("aceitar".equals(action)) {
                    solicitacao.aceitar(discente);
                } else if ("recurso".equals(action)) {
                    solicitacao.abrirRecurso(discente, request.getParameter("justificativa"));
                } else if ("recurso-colegiado".equals(action)) {
                    solicitacao.acionarRecursoColegiado(discente, request.getParameter("justificativa"));
                } else {
                    throw new IllegalArgumentException("Ação inválida.");
                }
            });
            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Solicitação ou ação inválida.");
        } catch (OperacaoInvalidaException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}
