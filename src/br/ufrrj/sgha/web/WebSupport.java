package br.ufrrj.sgha.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class WebSupport {

    private WebSupport() {
    }

    static Long sessionId(HttpServletRequest request, String attribute) {
        Object value = request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute(attribute);
        return value instanceof Number ? ((Number) value).longValue() : null;
    }

    static void page(HttpServletRequest request, HttpServletResponse response, String title, String body)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String context = escape(request.getContextPath());
        out.print("<!doctype html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + escape(title) + " - SGHA</title>"
                + "<style>body{font:16px system-ui,sans-serif;max-width:980px;margin:2rem auto;padding:0 1rem}"
                + "nav,article{padding:1rem;border:1px solid #ddd;border-radius:.5rem;margin:.75rem 0}"
                + "nav a{margin-right:1rem}label{display:block;margin:.75rem 0}input,select,textarea{"
                + "display:block;max-width:100%;padding:.4rem}button{padding:.45rem .8rem;margin:.25rem}"
                + ".muted{color:#555}</style></head><body><header><h1>SGHA</h1><nav>"
                + "<a href=\"" + context + "/discente\">Identificação discente</a>"
                + "<a href=\"" + context + "/comissao/login\">Acesso da comissão</a>"
                + "</nav></header><main><h2>" + escape(title) + "</h2>" + body
                + "</main></body></html>");
    }

    static void error(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        page(request, response, "Não foi possível concluir", "<p role=\"alert\">" + escape(message) + "</p>"
                + "<p><a href=\"" + escape(request.getContextPath()) + "/\">Voltar</a></p>");
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length());
        for (char character : value.toCharArray()) {
            switch (character) {
                case '&':
                    escaped.append("&amp;");
                    break;
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#39;");
                    break;
                default:
                    escaped.append(character);
            }
        }
        return escaped.toString();
    }
}
