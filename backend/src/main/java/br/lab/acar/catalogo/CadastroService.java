package br.lab.acar.catalogo;

import br.lab.acar.auditoria.AuditoriaService;
import br.lab.acar.compartilhado.RecursoNaoEncontradoException;
import br.lab.acar.compartilhado.RegraDeNegocioException;
import java.util.UUID;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cadastro e edição de AC/AR. Toda escrita gera evento de auditoria na mesma transação. */
@Service
@Transactional
public class CadastroService {

    static final String AC = "AC";
    static final String AR = "AR";

    private final AcRepository acs;
    private final ArRepository ars;
    private final AuditoriaService auditoria;

    CadastroService(AcRepository acs, ArRepository ars, AuditoriaService auditoria) {
        this.acs = acs;
        this.ars = ars;
        this.auditoria = auditoria;
    }

    public UUID criarAc(Dtos.NovaAc dados) {
        AutoridadeCertificadora superior = dados.acSuperiorId() == null ? null : buscarAc(dados.acSuperiorId());
        AutoridadeCertificadora ac = AutoridadeCertificadora.nova(dados.nome(), dados.cnpj(), dados.nivel(),
                superior, dados.uf(), dados.site());
        acs.save(ac);
        auditoria.registrar(AC, ac.getId(), "CRIACAO", null, ac.getStatus(), null);
        return ac.getId();
    }

    public void editarAc(UUID id, Dtos.EdicaoAc dados) {
        AutoridadeCertificadora ac = buscarAc(id);
        verificarVersao(ac.getVersao(), dados.versao(), id);
        ac.atualizarDados(dados.nome(), dados.cnpj(), dados.uf(), dados.site());
        auditoria.registrar(AC, id, "EDICAO", null, null, null);
    }

    public UUID criarAr(Dtos.NovaAr dados) {
        AutoridadeRegistro ar = AutoridadeRegistro.nova(dados.nome(), dados.cnpj(), buscarAc(dados.acId()),
                dados.uf(), dados.municipio());
        ars.save(ar);
        auditoria.registrar(AR, ar.getId(), "CRIACAO", null, ar.getStatus(), null);
        return ar.getId();
    }

    public void editarAr(UUID id, Dtos.EdicaoAr dados) {
        AutoridadeRegistro ar = ars.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("AR não encontrada"));
        verificarVersao(ar.getVersao(), dados.versao(), id);
        ar.atualizarDados(dados.nome(), dados.cnpj(), dados.uf(), dados.municipio());
        auditoria.registrar(AR, id, "EDICAO", null, null, null);
    }

    private AutoridadeCertificadora buscarAc(UUID id) {
        return acs.findById(id).orElseThrow(() -> new RegraDeNegocioException("AC " + id + " não existe"));
    }

    /** Bloqueio otimista: quem editou a partir de uma versão velha recebe 409, em vez de sobrescrever. */
    private static void verificarVersao(long atual, long informada, UUID id) {
        if (atual != informada) {
            throw new ObjectOptimisticLockingFailureException("versão " + informada, id);
        }
    }
}
