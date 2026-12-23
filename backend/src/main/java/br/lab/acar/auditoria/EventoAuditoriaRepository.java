package br.lab.acar.auditoria;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Repositório sem delete nem update: a interface só expõe o que a regra permite. */
public interface EventoAuditoriaRepository extends Repository<EventoAuditoria, UUID> {

    EventoAuditoria save(EventoAuditoria evento);

    Page<EventoAuditoria> findAllByOrderByOcorridoEmDesc(Pageable pagina);

    List<EventoAuditoria> findByEntidadeIdOrderByOcorridoEmDesc(UUID entidadeId);

    long count();
}
