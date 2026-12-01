package br.ufrrj.sgha.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/discente/solicitacoes/nova")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 11 * 1024 * 1024)
public class NovaSolicitacaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (WebSupport.sessionId(request, "discenteId") == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }
        StringBuilder body = new StringBuilder("<form method=\"post\" enctype=\"multipart/form-data\">"
                + "<label>Título do comprovante<input name=\"titulo\" maxlength=\"240\" required></label>"
                + "<label>Comissão<select name=\"comissao\" required>");
        for (ComissaoDestino comissao : ComissaoDestino.values()) {
            body.append("<option value=\"").append(comissao.name()).append("\">")
                    .append(WebSupport.escape(comissao.getDescricao())).append("</option>");
        }
        body.append("</select></label><label>Horas pretendidas"
                + "<input type=\"number\" name=\"horas\" min=\"1\" required></label>"
                + "<label>Observação<textarea name=\"observacao\" maxlength=\"2000\"></textarea></label>"
                + "<label>Comprovante (PDF, PNG ou JPEG; até 10 MB)"
                + "<input type=\"file\" name=\"comprovante\" accept=\".pdf,.png,.jpg,.jpeg\" required></label>"
                + "<button type=\"submit\">Enviar solicitação</button></form>");
        WebSupport.page(request, response, "Enviar comprovante", body.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }
        request.setCharacterEncoding("UTF-8");

        Part comprovante;
        try {
            comprovante = request.getPart("comprovante");
        } catch (IllegalStateException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "O comprovante excede o limite de 10 MB.");
            return;
        }
        if (comprovante == null) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Anexe um comprovante.");
            return;
        }
        String extensao;
        try {
            extensao = extensaoPermitida(comprovante);
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        String titulo = request.getParameter("titulo");
        String horasInformadas = request.getParameter("horas");
        String comissaoInformada = request.getParameter("comissao");
        if (titulo == null || titulo.isBlank() || horasInformadas == null || comissaoInformada == null
                || comprovante.getSize() == 0) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Preencha os campos obrigatórios e anexe um comprovante.");
            return;
        }

        int horas;
        ComissaoDestino comissao;
        try {
            horas = Integer.parseInt(horasInformadas);
            comissao = ComissaoDestino.valueOf(comissaoInformada);
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Horas ou comissão inválidas.");
            return;
        }

        Path arquivo = diretorioUploads().resolve(UUID.randomUUID() + extensao).normalize();
        try {
            Files.createDirectories(arquivo.getParent());
            try (java.io.InputStream input = comprovante.getInputStream()) {
                Files.copy(input, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
            solicitacaoDAO.criarEEnviar(discenteId, titulo, arquivo.toString(), comissao,
                    horas, request.getParameter("observacao"));
            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
        } catch (OperacaoInvalidaException e) {
            Files.deleteIfExists(arquivo);
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(arquivo);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }

    private String extensaoPermitida(Part part) {
        String nome = part.getSubmittedFileName();
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Selecione um comprovante.");
        }
        int ponto = nome.lastIndexOf('.');
        String extensao = ponto < 0 ? "" : nome.substring(ponto).toLowerCase(Locale.ROOT);
        if (!".pdf".equals(extensao) && !".png".equals(extensao)
                && !".jpg".equals(extensao) && !".jpeg".equals(extensao)) {
            throw new IllegalArgumentException("Formato inválido. Use PDF, PNG ou JPEG.");
        }
        return extensao;
    }

    private Path diretorioUploads() {
        String configurado = System.getenv("SGHA_UPLOAD_DIR");
        return configurado == null || configurado.isBlank()
                ? Path.of(System.getProperty("user.home"), "sgha-uploads").toAbsolutePath().normalize()
                : Path.of(configurado).toAbsolutePath().normalize();
    }
}
