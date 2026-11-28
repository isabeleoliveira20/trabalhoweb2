package br.ufrrj.sgha.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import br.ufrrj.sgha.model.enums.PerfilFuncional;
import br.ufrrj.sgha.model.enums.TipoParecer;

/**
 * Parecer emitido sobre uma solicitação. Imutável.
 * Guarda quem avaliou E qual função exercia na data (snapshot do perfil).
 *
 * Parecer Duplo:
 *  - observacaoPublica: o discente e todos os perfis internos veem.
 *  - observacaoAdministrativa: somente perfis internos (comissões, coordenador, secretário).
 *
 * JPA (Etapa 2): @Entity; @ManyToOne Solicitacao e Mandato; colunas de texto com @Column(length = 2000).
 */
@Entity
@Immutable
@Table(name = "pareceres")
public class Parecer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false, updatable = false)
    private Solicitacao solicitacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandato_avaliador_id", nullable = false, updatable = false)
    private Mandato mandatoAvaliador;

    @Enumerated(EnumType.STRING)
    @Column(name = "perfil_no_momento", nullable = false, length = 40, updatable = false)
    private PerfilFuncional perfilNoMomento;

    @Column(name = "nome_avaliador", nullable = false, length = 160, updatable = false)
    private String nomeAvaliador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, updatable = false)
    private TipoParecer tipo;

    @Column(name = "horas_aprovadas", nullable = false, updatable = false)
    private int horasAprovadas;

    @Column(name = "observacao_publica", length = 2000, updatable = false)
    private String observacaoPublica;

    @Column(name = "observacao_administrativa", length = 2000, updatable = false)
    private String observacaoAdministrativa;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    protected Parecer() {
        // exigido pelo JPA
    }

    Parecer(Solicitacao solicitacao, Mandato mandatoAvaliador, TipoParecer tipo, int horasAprovadas,
            String observacaoPublica, String observacaoAdministrativa, LocalDateTime dataHora) {
        this.solicitacao = solicitacao;
        this.mandatoAvaliador = mandatoAvaliador;
        this.perfilNoMomento = mandatoAvaliador.getPerfil();
        this.nomeAvaliador = mandatoAvaliador.getServidor().getNomeCompleto();
        this.tipo = tipo;
        this.horasAprovadas = horasAprovadas;
        this.observacaoPublica = observacaoPublica;
        this.observacaoAdministrativa = observacaoAdministrativa;
        this.dataHora = dataHora;
    }

    /** O discente nunca vê a observação administrativa; perfis internos sempre veem. */
    public boolean observacaoAdministrativaVisivelPara(PerfilFuncional perfil) {
        return perfil != null && perfil.veObservacaoAdministrativa();
    }

    public Long getId() { return id; }
    public Solicitacao getSolicitacao() { return solicitacao; }
    public Mandato getMandatoAvaliador() { return mandatoAvaliador; }
    public PerfilFuncional getPerfilNoMomento() { return perfilNoMomento; }
    public String getNomeAvaliador() { return nomeAvaliador; }
    public TipoParecer getTipo() { return tipo; }
    public int getHorasAprovadas() { return horasAprovadas; }
    public String getObservacaoPublica() { return observacaoPublica; }
    public String getObservacaoAdministrativa() { return observacaoAdministrativa; }
    public LocalDateTime getDataHora() { return dataHora; }

    @Override
    public String toString() {
        return tipo + " por " + nomeAvaliador + " como " + perfilNoMomento + " | " + horasAprovadas + "h";
    }
}
