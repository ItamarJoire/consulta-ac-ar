package br.lab.acar.catalogo;

import br.lab.acar.credenciamento.StatusCredenciamento;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AcRepository extends JpaRepository<AutoridadeCertificadora, UUID>,
        JpaSpecificationExecutor<AutoridadeCertificadora> {

    List<AutoridadeCertificadora> findByAcSuperiorIdOrderByNome(UUID acSuperiorId);

    boolean existsByAcSuperiorIdAndStatusIn(UUID acSuperiorId, Collection<StatusCredenciamento> status);
}
