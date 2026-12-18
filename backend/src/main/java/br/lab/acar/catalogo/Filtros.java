package br.lab.acar.catalogo;

import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import org.springframework.data.jpa.domain.Specification;

/**
 * Filtros de busca como Specifications. Todo valor vira parâmetro de consulta (bind),
 * nunca texto concatenado no SQL: é isso que impede SQL injection.
 * Filtro vazio vira Specification.unrestricted() (não restringe nada).
 */
final class Filtros {

    private Filtros() {
    }

    static <T> Specification<T> nomeContem(String termo) {
        if (termo == null || termo.isBlank()) {
            return Specification.unrestricted();
        }
        String padrao = "%" + escaparLike(termo.strip().toLowerCase()) + "%";
        return (raiz, consulta, cb) -> cb.like(cb.lower(raiz.get("nome")), padrao, '\\');
    }

    static <T> Specification<T> cnpjIgual(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            return Specification.unrestricted();
        }
        String valor = cnpj.replaceAll("[.\\-/\\s]", "").toUpperCase();
        return (raiz, consulta, cb) -> cb.equal(raiz.get("cnpj"), valor);
    }

    static <T> Specification<T> ufIgual(Uf uf) {
        return uf == null ? Specification.unrestricted() : (raiz, consulta, cb) -> cb.equal(raiz.get("uf"), uf);
    }

    static <T> Specification<T> statusIgual(StatusCredenciamento status) {
        return status == null ? Specification.unrestricted() : (raiz, consulta, cb) -> cb.equal(raiz.get("status"), status);
    }

    static Specification<AutoridadeCertificadora> nivelIgual(Nivel nivel) {
        return nivel == null ? Specification.unrestricted() : (raiz, consulta, cb) -> cb.equal(raiz.get("nivel"), nivel);
    }

    /** Impede que % e _ digitados pelo usuário virem curingas (consulta lenta e resultado errado). */
    private static String escaparLike(String termo) {
        return termo.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
