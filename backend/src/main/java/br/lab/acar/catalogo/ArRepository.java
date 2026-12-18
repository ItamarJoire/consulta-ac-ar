package br.lab.acar.catalogo;

import br.lab.acar.credenciamento.StatusCredenciamento;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ArRepository extends JpaRepository<AutoridadeRegistro, UUID>,
        JpaSpecificationExecutor<AutoridadeRegistro> {

    List<AutoridadeRegistro> findByAcIdOrderByNome(UUID acId);

    boolean existsByAcIdAndStatusIn(UUID acId, Collection<StatusCredenciamento> status);
}
