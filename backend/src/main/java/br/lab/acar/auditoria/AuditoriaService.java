package br.lab.acar.auditoria;

import br.lab.acar.compartilhado.Pagina;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    private final EventoAuditoriaRepository eventos;

    AuditoriaService(EventoAuditoriaRepository eventos) {
        this.eventos = eventos;
    }

    /**
     * MANDATORY: falha se for chamado fora de uma transação. Assim o evento é gravado
     * na mesma transação da alteração: ou os dois vão para o banco, ou nenhum vai.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(String tipoEntidade, UUID entidadeId, String acao, Enum<?> statusAnterior,
            Enum<?> statusNovo, String motivo) {
        eventos.save(new EventoAuditoria(tipoEntidade, entidadeId, acao,
                statusAnterior == null ? null : statusAnterior.name(),
                statusNovo == null ? null : statusNovo.name(), motivo, autorAtual()));
    }

    /** Histórico público de status de uma entidade. O autor não é exposto ao público. */
    @Transactional(readOnly = true)
    public List<HistoricoPublico> historico(UUID entidadeId) {
        return eventos.findByEntidadeIdOrderByOcorridoEmDesc(entidadeId).stream()
                .filter(e -> e.getStatusNovo() != null)
                .map(e -> new HistoricoPublico(e.getStatusAnterior(), e.getStatusNovo(), e.getMotivo(),
                        e.getOcorridoEm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Pagina<EventoCompleto> listar(Pageable pagina) {
        return Pagina.de(eventos.findAllByOrderByOcorridoEmDesc(pagina), EventoCompleto::de);
    }

    private static String autorAtual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Escrita sem usuário autenticado");
        }
        if (auth.getPrincipal() instanceof OidcUser oidc) {
            return oidc.getPreferredUsername() + " (" + oidc.getSubject() + ")";
        }
        return auth.getName();
    }

    public record HistoricoPublico(String statusAnterior, String statusNovo, String motivo, Instant ocorridoEm) {
    }

    public record EventoCompleto(UUID id, String tipoEntidade, UUID entidadeId, String acao, String statusAnterior,
            String statusNovo, String motivo, String autor, Instant ocorridoEm) {
        static EventoCompleto de(EventoAuditoria e) {
            return new EventoCompleto(e.getId(), e.getTipoEntidade(), e.getEntidadeId(), e.getAcao(),
                    e.getStatusAnterior(), e.getStatusNovo(), e.getMotivo(), e.getAutor(), e.getOcorridoEm());
        }
    }
}
