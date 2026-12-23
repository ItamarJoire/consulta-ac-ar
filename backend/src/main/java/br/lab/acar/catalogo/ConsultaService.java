package br.lab.acar.catalogo;

import br.lab.acar.compartilhado.Pagina;
import br.lab.acar.compartilhado.RecursoNaoEncontradoException;
import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de leitura pública. Somente leitura: nenhuma escrita passa por aqui. */
@Service
@Transactional(readOnly = true)
public class ConsultaService {

    private final AcRepository acs;
    private final ArRepository ars;

    ConsultaService(AcRepository acs, ArRepository ars) {
        this.acs = acs;
        this.ars = ars;
    }

    public Pagina<Dtos.AcResumo> buscarAcs(String nome, String cnpj, Uf uf, StatusCredenciamento status,
            Nivel nivel, Pageable pagina) {
        Specification<AutoridadeCertificadora> filtro = Specification.allOf(
                Filtros.nomeContem(nome), Filtros.cnpjIgual(cnpj), Filtros.ufIgual(uf),
                Filtros.statusIgual(status), Filtros.nivelIgual(nivel));
        return Pagina.de(acs.findAll(filtro, pagina), Dtos.AcResumo::de);
    }

    public Pagina<Dtos.ArResumo> buscarArs(String nome, String cnpj, Uf uf, StatusCredenciamento status,
            Pageable pagina) {
        Specification<AutoridadeRegistro> filtro = Specification.allOf(
                Filtros.nomeContem(nome), Filtros.cnpjIgual(cnpj), Filtros.ufIgual(uf), Filtros.statusIgual(status));
        return Pagina.de(ars.findAll(filtro, pagina), Dtos.ArResumo::de);
    }

    public Dtos.AcDetalhe detalharAc(UUID id) {
        AutoridadeCertificadora ac = acs.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("AC não encontrada"));
        List<Dtos.AcResumo> cadeia = new ArrayList<>();
        for (AutoridadeCertificadora s = ac.getAcSuperior(); s != null; s = s.getAcSuperior()) {
            cadeia.add(Dtos.AcResumo.de(s));
        }
        Collections.reverse(cadeia);
        return new Dtos.AcDetalhe(ac.getId(), ac.getNome(), ac.getCnpj(), ac.getNivel(), ac.getStatus(), ac.getUf(),
                ac.getSite(), ac.getDataCredenciamento(), ac.getAtualizadoEm(), ac.getVersao(), cadeia,
                acs.findByAcSuperiorIdOrderByNome(id).stream().map(Dtos.AcResumo::de).toList(),
                ars.findByAcIdOrderByNome(id).stream().map(Dtos.ArResumo::de).toList());
    }

    public Dtos.ArResumo detalharAr(UUID id) {
        return ars.findById(id).map(Dtos.ArResumo::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("AR não encontrada"));
    }
}
