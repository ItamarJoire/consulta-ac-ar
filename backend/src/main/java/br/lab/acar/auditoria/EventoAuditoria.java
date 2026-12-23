package br.lab.acar.auditoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

/**
 * Registro imutável de uma escrita. Sem setters, marcado @Immutable para o Hibernate,
 * e protegido no banco por trigger e por permissão (o usuário da aplicação só faz INSERT e SELECT).
 */
@Entity
@Immutable
@Table(name = "evento_auditoria")
public class EventoAuditoria {

    @Id
    private UUID id;

    @Column(name = "tipo_entidade", nullable = false, length = 10)
    private String tipoEntidade;

    @Column(name = "entidade_id", nullable = false)
    private UUID entidadeId;

    @Column(nullable = false, length = 30)
    private String acao;

    @Column(name = "status_anterior", length = 20)
    private String statusAnterior;

    @Column(name = "status_novo", length = 20)
    private String statusNovo;

    @Column(length = 1000)
    private String motivo;

    @Column(nullable = false, length = 200)
    private String autor;

    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    protected EventoAuditoria() {
    }

    EventoAuditoria(String tipoEntidade, UUID entidadeId, String acao, String statusAnterior, String statusNovo,
            String motivo, String autor) {
        this.id = UUID.randomUUID();
        this.tipoEntidade = tipoEntidade;
        this.entidadeId = entidadeId;
        this.acao = acao;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.motivo = motivo;
        this.autor = autor;
        this.ocorridoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getTipoEntidade() { return tipoEntidade; }
    public UUID getEntidadeId() { return entidadeId; }
    public String getAcao() { return acao; }
    public String getStatusAnterior() { return statusAnterior; }
    public String getStatusNovo() { return statusNovo; }
    public String getMotivo() { return motivo; }
    public String getAutor() { return autor; }
    public Instant getOcorridoEm() { return ocorridoEm; }
}
