package br.lab.acar.compartilhado;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/** Envelope estável de paginação, para não expor a estrutura interna do Spring Data na API. */
public record Pagina<T>(List<T> itens, int pagina, int tamanho, long total, int totalPaginas) {

    public static <E, T> Pagina<T> de(Page<E> page, Function<E, T> conversor) {
        return new Pagina<>(page.map(conversor).getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
