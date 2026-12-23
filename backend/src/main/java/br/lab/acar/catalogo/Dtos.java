package br.lab.acar.catalogo;

import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Contratos da API. Entidades JPA nunca saem do back-end: só estes records. */
public final class Dtos {

    private Dtos() {
    }

    public record AcResumo(UUID id, String nome, String cnpj, Nivel nivel, StatusCredenciamento status, Uf uf) {
        static AcResumo de(AutoridadeCertificadora ac) {
            return new AcResumo(ac.getId(), ac.getNome(), ac.getCnpj(), ac.getNivel(), ac.getStatus(), ac.getUf());
        }
    }

    public record AcDetalhe(UUID id, String nome, String cnpj, Nivel nivel, StatusCredenciamento status, Uf uf,
            String site, LocalDate dataCredenciamento, Instant atualizadoEm, long versao, List<AcResumo> cadeia,
            List<AcResumo> subordinadas, List<ArResumo> ars) {
    }

    public record ArResumo(UUID id, String nome, String cnpj, StatusCredenciamento status, Uf uf, String municipio,
            UUID acId, String acNome) {
        static ArResumo de(AutoridadeRegistro ar) {
            return new ArResumo(ar.getId(), ar.getNome(), ar.getCnpj(), ar.getStatus(), ar.getUf(),
                    ar.getMunicipio(), ar.getAc().getId(), ar.getAc().getNome());
        }
    }

    private static final String SITE_HTTPS = "^https://[^\\s]{1,290}$";

    public record NovaAc(
            @NotBlank @Size(max = 200) String nome,
            @NotBlank @Size(max = 18) String cnpj,
            @NotNull Nivel nivel,
            UUID acSuperiorId,
            @NotNull Uf uf,
            @Pattern(regexp = SITE_HTTPS, message = "o site deve usar https://") String site) {
    }

    public record EdicaoAc(
            @NotBlank @Size(max = 200) String nome,
            @NotBlank @Size(max = 18) String cnpj,
            @NotNull Uf uf,
            @Pattern(regexp = SITE_HTTPS, message = "o site deve usar https://") String site,
            long versao) {
    }

    public record NovaAr(
            @NotBlank @Size(max = 200) String nome,
            @NotBlank @Size(max = 18) String cnpj,
            @NotNull UUID acId,
            @NotNull Uf uf,
            @NotBlank @Size(max = 120) String municipio) {
    }

    public record EdicaoAr(
            @NotBlank @Size(max = 200) String nome,
            @NotBlank @Size(max = 18) String cnpj,
            @NotNull Uf uf,
            @NotBlank @Size(max = 120) String municipio,
            long versao) {
    }
}
