package br.lab.acar.catalogo;

import br.lab.acar.compartilhado.Cnpj;
import br.lab.acar.compartilhado.RegraDeNegocioException;
import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "autoridade_certificadora")
public class AutoridadeCertificadora {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Nivel nivel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ac_superior_id")
    private AutoridadeCertificadora acSuperior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCredenciamento status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private Uf uf;

    @Column(length = 300)
    private String site;

    @Column(name = "data_credenciamento")
    private LocalDate dataCredenciamento;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Version
    private long versao;

    protected AutoridadeCertificadora() {
    }

    /**
     * Cria uma AC no status inicial. Valida a regra da cadeia: a Raiz não tem superior;
     * 1º nível aponta para a Raiz; 2º nível aponta para uma AC de 1º nível.
     */
    public static AutoridadeCertificadora nova(String nome, String cnpj, Nivel nivel,
            AutoridadeCertificadora superior, Uf uf, String site) {
        Nivel exigido = nivel.nivelDoSuperior();
        if (exigido == null && superior != null) {
            throw new RegraDeNegocioException("A AC Raiz não tem AC superior");
        }
        if (exigido != null) {
            if (superior == null) {
                throw new RegraDeNegocioException("AC de nível " + nivel + " exige AC superior");
            }
            if (superior.getNivel() != exigido) {
                throw new RegraDeNegocioException(
                        "AC de nível " + nivel + " deve ser subordinada a uma AC de nível " + exigido);
            }
            if (superior.getStatus().terminal()) {
                throw new RegraDeNegocioException("A AC superior está " + superior.getStatus());
            }
        }
        AutoridadeCertificadora ac = new AutoridadeCertificadora();
        ac.id = UUID.randomUUID();
        ac.nivel = nivel;
        ac.acSuperior = superior;
        ac.status = StatusCredenciamento.EM_CREDENCIAMENTO;
        ac.criadoEm = Instant.now();
        ac.atualizarDados(nome, cnpj, uf, site);
        return ac;
    }

    public void atualizarDados(String nome, String cnpj, Uf uf, String site) {
        if (status.terminal()) {
            throw new RegraDeNegocioException("Uma AC " + status + " não pode ser editada");
        }
        this.nome = nome.strip();
        this.cnpj = Cnpj.normalizar(cnpj);
        this.uf = uf;
        this.site = site;
        this.atualizadoEm = Instant.now();
    }

    // Atenção: acSuperior é LAZY (um proxy do Hibernate). Sempre acesse via getter, nunca pelo campo.

    /** Aplica a transição de status. As regras que dependem de outras entidades ficam no serviço. */
    public StatusCredenciamento mudarStatus(StatusCredenciamento novo) {
        if (!status.podeIrPara(novo)) {
            throw new RegraDeNegocioException("Transição de " + status + " para " + novo + " não é permitida");
        }
        if (novo == StatusCredenciamento.CREDENCIADA && acSuperior != null
                && acSuperior.getStatus() != StatusCredenciamento.CREDENCIADA) {
            throw new RegraDeNegocioException("A AC superior precisa estar CREDENCIADA");
        }
        StatusCredenciamento anterior = status;
        status = novo;
        if (novo == StatusCredenciamento.CREDENCIADA && dataCredenciamento == null) {
            dataCredenciamento = LocalDate.now();
        }
        atualizadoEm = Instant.now();
        return anterior;
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public Nivel getNivel() { return nivel; }
    public AutoridadeCertificadora getAcSuperior() { return acSuperior; }
    public StatusCredenciamento getStatus() { return status; }
    public Uf getUf() { return uf; }
    public String getSite() { return site; }
    public LocalDate getDataCredenciamento() { return dataCredenciamento; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public long getVersao() { return versao; }
}
