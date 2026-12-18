package br.lab.acar.credenciamento;

import br.lab.acar.auditoria.AuditoriaService;
import br.lab.acar.catalogo.AcRepository;
import br.lab.acar.catalogo.ArRepository;
import br.lab.acar.catalogo.AutoridadeCertificadora;
import br.lab.acar.catalogo.AutoridadeRegistro;
import br.lab.acar.compartilhado.RecursoNaoEncontradoException;
import br.lab.acar.compartilhado.RegraDeNegocioException;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mudança de status. Decisão provisória da F1 (a virar ADR na F2): uma AC só pode ser
 * suspensa, descredenciada ou extinta depois que nenhuma subordinada (AC ou AR) estiver
 * CREDENCIADA. A alternativa, propagar automaticamente, é o exercício de decisão da F2.
 */
@Service
@Transactional
public class CredenciamentoService {

    private static final Set<StatusCredenciamento> SAIDA_DE_OPERACAO = EnumSet.of(
            StatusCredenciamento.SUSPENSA, StatusCredenciamento.DESCREDENCIADA, StatusCredenciamento.EXTINTA);
    private static final Set<StatusCredenciamento> OPERANDO = EnumSet.of(StatusCredenciamento.CREDENCIADA);

    private final AcRepository acs;
    private final ArRepository ars;
    private final AuditoriaService auditoria;

    CredenciamentoService(AcRepository acs, ArRepository ars, AuditoriaService auditoria) {
        this.acs = acs;
        this.ars = ars;
        this.auditoria = auditoria;
    }

    public void mudarStatusAc(UUID id, StatusCredenciamento novo, String motivo) {
        AutoridadeCertificadora ac = acs.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("AC não encontrada"));
        if (SAIDA_DE_OPERACAO.contains(novo)
                && (acs.existsByAcSuperiorIdAndStatusIn(id, OPERANDO) || ars.existsByAcIdAndStatusIn(id, OPERANDO))) {
            throw new RegraDeNegocioException(
                    "A AC ainda tem ACs ou ARs subordinadas CREDENCIADAS. Trate as subordinadas primeiro.");
        }
        StatusCredenciamento anterior = ac.mudarStatus(novo);
        auditoria.registrar("AC", id, "MUDANCA_STATUS", anterior, novo, motivo);
    }

    public void mudarStatusAr(UUID id, StatusCredenciamento novo, String motivo) {
        AutoridadeRegistro ar = ars.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("AR não encontrada"));
        StatusCredenciamento anterior = ar.mudarStatus(novo);
        auditoria.registrar("AR", id, "MUDANCA_STATUS", anterior, novo, motivo);
    }
}
