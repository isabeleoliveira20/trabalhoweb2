package br.ufrrj.sgha.web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import br.ufrrj.sgha.dao.MandatoDAO;
import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.PerfilFuncional;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/comissao")
public class PainelComissaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MandatoDAO mandatoDAO = new MandatoDAO();
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long mandatoId = WebSupport.sessionId(request, "mandatoId");
        if (mandatoId == null) {
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }
        Mandato mandato = mandatoDAO.buscarVigentePorId(mandatoId, LocalDate.now()).orElse(null);
        if (mandato == null) {
            request.getSession(false).removeAttribute("mandatoId");
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }

        PerfilFuncional perfil = mandato.getPerfil();
        List<Solicitacao> solicitacoes;
        if (perfil.podeConsultarTudo()) {
            solicitacoes = solicitacaoDAO.listarTodasComDiscente();
        } else {
            solicitacoes = solicitacaoDAO.listarFilaDaComissao(perfil.getComissaoAtendida());
        }
        String nome = (String) request.getSession(false).getAttribute("servidorNome");
        StringBuilder body = new StringBuilder("<p>Olá, ")
                .append(WebSupport.escape(nome)).append(" — ")
                .append(WebSupport.escape(perfil.getDescricao())).append(".</p>");
        if (solicitacoes.isEmpty()) {
            body.append("<p>Nenhuma solicitação na fila.</p>");
        }
        for (Solicitacao solicitacao : solicitacoes) {
            body.append("<article><h3>").append(WebSupport.escape(solicitacao.getTituloDocumento()))
                    .append("</h3><p>Discente: ")
                    .append(WebSupport.escape(solicitacao.getDiscente().getNomeCompleto()))
                    .append(" (").append(WebSupport.escape(solicitacao.getDiscente().getMatricula()))
                    .append(") | Status: ").append(solicitacao.getStatus().getDescricao())
                    .append(" | Comissão: ").append(solicitacao.getComissaoDestino().getDescricao())
                    .append(" | Horas solicitadas: ").append(solicitacao.getHorasPretendidas())
                    .append("</p>");
            if (perfil.podeAvaliar(solicitacao.getComissaoDestino())
                    && solicitacao.getStatus().emAnalise()) {
                appendParecerForm(body, request, solicitacao);
            }
            body.append("</article>");
        }
        WebSupport.page(request, response, "Painel da comissão", body.toString());
    }

    private void appendParecerForm(StringBuilder body, HttpServletRequest request, Solicitacao solicitacao) {
        body.append("<form method=\"post\" action=\"")
                .append(WebSupport.escape(request.getContextPath()))
                .append("/comissao/parecer\"><input type=\"hidden\" name=\"solicitacaoId\" value=\"")
                .append(solicitacao.getId()).append("\"><label>Horas aprovadas")
                .append("<input type=\"number\" name=\"horasAprovadas\" min=\"0\" max=\"")
                .append(solicitacao.getHorasPretendidas()).append("\" required></label>")
                .append("<label>Observação para o discente<textarea name=\"observacaoPublica\" "
                        + "maxlength=\"2000\"></textarea></label>")
                .append("<label>Observação administrativa<textarea name=\"observacaoAdministrativa\" "
                        + "maxlength=\"2000\"></textarea></label>")
                .append("<button type=\"submit\">Registrar parecer</button></form>");
    }
}
