package br.ufrrj.sgha.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
import br.ufrrj.sgha.model.enums.StatusSolicitacao;
import br.ufrrj.sgha.model.enums.TipoAutor;

/**
 * Trilha de auditoria IMUTÁVEL: cada transição, alteração ou parecer gera uma linha.
 * Não possui setters nem métodos de alteração; só é criada por Solicitacao (construtor de pacote).
 *
 * Guarda o Mandato do autor (para rastreabilidade) e também um "retrato" (snapshot) do nome e
 * do perfil que ele exercia NAQUELE momento, para o histórico nunca mudar, mesmo se o
 * servidor trocar de cargo depois.
 *
 * JPA (Etapa 2): @Entity; @ManyToOne Solicitacao, Discente (opcional) e Mandato (opcional).
 */
@Entity
@Immutable
@Table(name = "historico_status")
public class HistoricoStatus {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false, updatable = false)
    private Solicitacao solicitacao;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    /** null apenas na criação da solicitação. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 40, updatable = false)
    private StatusSolicitacao statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "novo_status", nullable = false, length = 40, updatable = false)
    private StatusSolicitacao novoStatus;

    @Column(length = 2000, updatable = false)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_autor", nullable = false, length = 20, updatable = false)
    private TipoAutor tipoAutor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discente_autor_id", updatable = false)
    private Discente discenteAutor;     // preenchido se tipoAutor == DISCENTE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mandato_autor_id", updatable = false)
    private Mandato mandatoAutor;       // preenchido se tipoAutor == SERVIDOR

    @Column(name = "nome_autor", nullable = false, length = 160, updatable = false)
    private String nomeAutor;           // snapshot

    @Enumerated(EnumType.STRING)
    @Column(name = "perfil_autor_no_momento", length = 40, updatable = false)
    private PerfilFuncional perfilAutorNoMomento; // snapshot (null para discente/sistema)

    protected HistoricoStatus() {
        // exigido pelo JPA
    }

    HistoricoStatus(Solicitacao solicitacao, LocalDateTime dataHora, StatusSolicitacao statusAnterior,
            StatusSolicitacao novoStatus, String descricao, TipoAutor tipoAutor,
            Discente discenteAutor, Mandato mandatoAutor) {
        this.solicitacao = solicitacao;
        this.dataHora = dataHora;
        this.statusAnterior = statusAnterior;
        this.novoStatus = novoStatus;
        this.descricao = descricao;
        this.tipoAutor = tipoAutor;
        switch (tipoAutor) {
            case DISCENTE:
                this.discenteAutor = discenteAutor;
                this.nomeAutor = discenteAutor.getNomeCompleto();
                break;
            case SERVIDOR:
                this.mandatoAutor = mandatoAutor;
                this.nomeAutor = mandatoAutor.getServidor().getNomeCompleto();
                this.perfilAutorNoMomento = mandatoAutor.getPerfil();
                break;
            default:
                this.nomeAutor = "SISTEMA";
        }
    }

    public Long getId() { return id; }
    public Solicitacao getSolicitacao() { return solicitacao; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusSolicitacao getStatusAnterior() { return statusAnterior; }
    public StatusSolicitacao getNovoStatus() { return novoStatus; }
    public String getDescricao() { return descricao; }
    public TipoAutor getTipoAutor() { return tipoAutor; }
    public Discente getDiscenteAutor() { return discenteAutor; }
    public Mandato getMandatoAutor() { return mandatoAutor; }
    public String getNomeAutor() { return nomeAutor; }
    public PerfilFuncional getPerfilAutorNoMomento() { return perfilAutorNoMomento; }

    @Override
    public String toString() {
        String funcao = (perfilAutorNoMomento != null) ? " como " + perfilAutorNoMomento
                : (tipoAutor == TipoAutor.DISCENTE ? " (discente)" : "");
        return "[" + dataHora.format(FORMATO) + "] "
                + (statusAnterior == null ? "-" : statusAnterior) + " -> " + novoStatus
                + " | " + nomeAutor + funcao + " | " + descricao;
    }
}
