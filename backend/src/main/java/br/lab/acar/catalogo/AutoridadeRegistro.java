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
import java.util.UUID;

@Entity
@Table(name = "autoridade_registro")
public class AutoridadeRegistro {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ac_id", nullable = false)
    private AutoridadeCertificadora ac;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCredenciamento status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private Uf uf;

    @Column(nullable = false, length = 120)
    private String municipio;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Version
    private long versao;

    protected AutoridadeRegistro() {
    }

    public static AutoridadeRegistro nova(String nome, String cnpj, AutoridadeCertificadora ac, Uf uf,
            String municipio) {
        if (ac.getStatus().terminal()) {
            throw new RegraDeNegocioException("Não é possível vincular AR a uma AC " + ac.getStatus());
        }
        if (ac.getNivel() == Nivel.RAIZ) {
            throw new RegraDeNegocioException("A AC Raiz não tem ARs vinculadas");
        }
        AutoridadeRegistro ar = new AutoridadeRegistro();
        ar.id = UUID.randomUUID();
        ar.ac = ac;
        ar.status = StatusCredenciamento.EM_CREDENCIAMENTO;
        ar.criadoEm = Instant.now();
        ar.atualizarDados(nome, cnpj, uf, municipio);
        return ar;
    }

    public void atualizarDados(String nome, String cnpj, Uf uf, String municipio) {
        if (status.terminal()) {
            throw new RegraDeNegocioException("Uma AR " + status + " não pode ser editada");
        }
        this.nome = nome.strip();
        this.cnpj = Cnpj.normalizar(cnpj);
        this.uf = uf;
        this.municipio = municipio.strip();
        this.atualizadoEm = Instant.now();
    }

    public StatusCredenciamento mudarStatus(StatusCredenciamento novo) {
        if (!status.podeIrPara(novo)) {
            throw new RegraDeNegocioException("Transição de " + status + " para " + novo + " não é permitida");
        }
        if (novo == StatusCredenciamento.CREDENCIADA && ac.getStatus() != StatusCredenciamento.CREDENCIADA) {
            throw new RegraDeNegocioException("Uma AR só pode ser credenciada se a AC vinculada estiver CREDENCIADA");
        }
        StatusCredenciamento anterior = status;
        status = novo;
        atualizadoEm = Instant.now();
        return anterior;
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public AutoridadeCertificadora getAc() { return ac; }
    public StatusCredenciamento getStatus() { return status; }
    public Uf getUf() { return uf; }
    public String getMunicipio() { return municipio; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public long getVersao() { return versao; }
}
