package br.lab.acar.catalogo;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Escrita de cadastro: só o papel OPERADOR. A checagem fica no método, não só na rota. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('OPERADOR')")
class CadastroController {

    private final CadastroService cadastro;

    CadastroController(CadastroService cadastro) {
        this.cadastro = cadastro;
    }

    @PostMapping("/acs")
    ResponseEntity<Void> criarAc(@Valid @RequestBody Dtos.NovaAc dados) {
        UUID id = cadastro.criarAc(dados);
        return ResponseEntity.created(URI.create("/api/public/acs/" + id)).build();
    }

    @PutMapping("/acs/{id}")
    ResponseEntity<Void> editarAc(@PathVariable UUID id, @Valid @RequestBody Dtos.EdicaoAc dados) {
        cadastro.editarAc(id, dados);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ars")
    ResponseEntity<Void> criarAr(@Valid @RequestBody Dtos.NovaAr dados) {
        UUID id = cadastro.criarAr(dados);
        return ResponseEntity.created(URI.create("/api/public/ars/" + id)).build();
    }

    @PutMapping("/ars/{id}")
    ResponseEntity<Void> editarAr(@PathVariable UUID id, @Valid @RequestBody Dtos.EdicaoAr dados) {
        cadastro.editarAr(id, dados);
        return ResponseEntity.noContent().build();
    }
}
