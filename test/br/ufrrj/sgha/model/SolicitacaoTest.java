package br.ufrrj.sgha.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;

class SolicitacaoTest {

    @Test
    void enviarTransicionaParaEnviadaERegistraHistorico() {
        Discente discente = new Discente("Ana da Silva", "20260001");
        Solicitacao solicitacao = discente.criarSolicitacao(
                "Certificado", "comprovante.pdf", ComissaoDestino.ESTAGIO, 20, "");

        solicitacao.enviar(discente);

        assertEquals(StatusSolicitacao.ENVIADA, solicitacao.getStatus());
        assertEquals(2, solicitacao.getHistorico().size());
        assertEquals(StatusSolicitacao.ENVIADA,
                solicitacao.getHistorico().get(1).getNovoStatus());
    }
}
