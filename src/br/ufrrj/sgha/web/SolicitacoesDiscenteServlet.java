package br.ufrrj.sgha.web;

import java.io.IOException;
import java.util.List;

import br.ufrrj.sgha.dao.DiscenteDAO;
import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/discente/solicitacoes")
public class SolicitacoesDiscenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DiscenteDAO discenteDAO = new DiscenteDAO();
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        Discente discente = discenteDAO.buscarPorId(discenteId);
        if (discente == null) {
            request.getSession(false).removeAttribute("discenteId");
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        List<Solicitacao> solicitacoes = solicitacaoDAO.listarPorMatriculaDiscente(discente.getMatricula());
        StringBuilder body = new StringBuilder("<p>Olá, ")
                .append(WebSupport.escape(discente.getNomeCompleto()))
                .append(".</p><p><a href=\"").append(WebSupport.escape(request.getContextPath()))
                .append("/discente/solicitacoes/nova\">Enviar comprovante</a></p>");
        if (solicitacoes.isEmpty()) {
            body.append("<p>Nenhuma solicitação cadastrada.</p>");
        }
        for (Solicitacao solicitacao : solicitacoes) {
            body.append("<article><h3>").append(WebSupport.escape(solicitacao.getTituloDocumento()))
                    .append("</h3><p>Status: ").append(solicitacao.getStatus().getDescricao())
                    .append(" | Comissão: ").append(solicitacao.getComissaoDestino().getDescricao())
                    .append(" | Horas: ").append(solicitacao.getHorasPretendidas())
                    .append("</p><p class=\"muted\">Criada em ")
                    .append(WebSupport.escape(solicitacao.getDataCriacao().toString())).append("</p>");
            appendActions(body, request, solicitacao);
            body.append("</article>");
        }
        WebSupport.page(request, response, "Solicitações do discente", body.toString());
    }

    private void appendActions(StringBuilder body, HttpServletRequest request, Solicitacao solicitacao) {
        if (solicitacao.getStatus() == StatusSolicitacao.ENVIADA) {
            appendAction(body, request, solicitacao, "cancelar", "Cancelar solicitação");
        } else if (solicitacao.getStatus() == StatusSolicitacao.AVALIADA) {
            appendAction(body, request, solicitacao, "aceitar", "Aceitar parecer");
            appendAction(body, request, solicitacao, "recurso", "Abrir recurso");
        } else if (solicitacao.getStatus() == StatusSolicitacao.AVALIADA_APOS_RECURSO) {
            appendAction(body, request, solicitacao, "aceitar", "Aceitar parecer");
            appendAction(body, request, solicitacao, "recurso-colegiado", "Acionar recurso colegiado");
        }
    }

    private void appendAction(StringBuilder body, HttpServletRequest request, Solicitacao solicitacao,
            String action, String label) {
        body.append("<form method=\"post\" action=\"")
                .append(WebSupport.escape(request.getContextPath()))
                .append("/discente/solicitacoes/acao\"><input type=\"hidden\" name=\"solicitacaoId\" value=\"")
                .append(solicitacao.getId()).append("\"><input type=\"hidden\" name=\"acao\" value=\"")
                .append(WebSupport.escape(action)).append("\">");
        if ("recurso".equals(action) || "recurso-colegiado".equals(action)) {
            body.append("<label>Justificativa<textarea name=\"justificativa\" maxlength=\"1800\" required>")
                    .append("</textarea></label>");
        }
        body.append("<button type=\"submit\">").append(WebSupport.escape(label)).append("</button></form>");
    }
}
