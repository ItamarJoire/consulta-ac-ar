package br.lab.acar.catalogo;

import br.lab.acar.auditoria.AuditoriaService;
import br.lab.acar.compartilhado.Pagina;
import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API pública, somente leitura, sem autenticação. Tamanho de página limitado em application.yml. */
@RestController
@RequestMapping("/api/public")
class ConsultaPublicaController {

    private final ConsultaService consulta;
    private final AuditoriaService auditoria;

    ConsultaPublicaController(ConsultaService consulta, AuditoriaService auditoria) {
        this.consulta = consulta;
        this.auditoria = auditoria;
    }

    @GetMapping("/acs")
    Pagina<Dtos.AcResumo> buscarAcs(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String cnpj, @RequestParam(required = false) Uf uf,
            @RequestParam(required = false) StatusCredenciamento status, @RequestParam(required = false) Nivel nivel,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pagina) {
        return consulta.buscarAcs(nome, cnpj, uf, status, nivel, pagina);
    }

    @GetMapping("/acs/{id}")
    Dtos.AcDetalhe detalharAc(@PathVariable UUID id) {
        return consulta.detalharAc(id);
    }

    @GetMapping("/ars")
    Pagina<Dtos.ArResumo> buscarArs(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String cnpj, @RequestParam(required = false) Uf uf,
            @RequestParam(required = false) StatusCredenciamento status,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pagina) {
        return consulta.buscarArs(nome, cnpj, uf, status, pagina);
    }

    @GetMapping("/ars/{id}")
    Dtos.ArResumo detalharAr(@PathVariable UUID id) {
        return consulta.detalharAr(id);
    }

    @GetMapping({"/acs/{id}/historico", "/ars/{id}/historico"})
    List<AuditoriaService.HistoricoPublico> historico(@PathVariable UUID id) {
        return auditoria.historico(id);
    }
}
