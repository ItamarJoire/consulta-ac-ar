package br.lab.acar.credenciamento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Credenciar, suspender, descredenciar: só o papel GESTOR, sempre com motivo. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('GESTOR')")
class CredenciamentoController {

    private final CredenciamentoService credenciamento;

    CredenciamentoController(CredenciamentoService credenciamento) {
        this.credenciamento = credenciamento;
    }

    record MudancaDeStatus(@NotNull StatusCredenciamento status, @NotBlank @Size(min = 10, max = 1000) String motivo) {
    }

    @PostMapping("/acs/{id}/status")
    ResponseEntity<Void> mudarStatusAc(@PathVariable UUID id, @Valid @RequestBody MudancaDeStatus pedido) {
        credenciamento.mudarStatusAc(id, pedido.status(), pedido.motivo());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ars/{id}/status")
    ResponseEntity<Void> mudarStatusAr(@PathVariable UUID id, @Valid @RequestBody MudancaDeStatus pedido) {
        credenciamento.mudarStatusAr(id, pedido.status(), pedido.motivo());
        return ResponseEntity.noContent().build();
    }
}
