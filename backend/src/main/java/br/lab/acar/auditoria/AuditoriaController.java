package br.lab.acar.auditoria;

import br.lab.acar.compartilhado.Pagina;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auditoria")
class AuditoriaController {

    private final AuditoriaService auditoria;

    AuditoriaController(AuditoriaService auditoria) {
        this.auditoria = auditoria;
    }

    @GetMapping
    @PreAuthorize("hasRole('AUDITOR')")
    Pagina<AuditoriaService.EventoCompleto> listar(@PageableDefault(size = 20) Pageable pagina) {
        return auditoria.listar(pagina);
    }
}
