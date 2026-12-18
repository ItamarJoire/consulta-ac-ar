package br.lab.acar.credenciamento;

import static br.lab.acar.credenciamento.StatusCredenciamento.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StatusCredenciamentoTest {

    @Test
    void transicoesPermitidas() {
        assertThat(EM_CREDENCIAMENTO.podeIrPara(CREDENCIADA)).isTrue();
        assertThat(CREDENCIADA.podeIrPara(SUSPENSA)).isTrue();
        assertThat(SUSPENSA.podeIrPara(CREDENCIADA)).isTrue();
        assertThat(SUSPENSA.podeIrPara(DESCREDENCIADA)).isTrue();
    }

    @Test
    void transicoesProibidas() {
        assertThat(EM_CREDENCIAMENTO.podeIrPara(SUSPENSA)).isFalse();
        assertThat(CREDENCIADA.podeIrPara(EM_CREDENCIAMENTO)).isFalse();
        assertThat(CREDENCIADA.podeIrPara(CREDENCIADA)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = StatusCredenciamento.class, names = {"DESCREDENCIADA", "EXTINTA"})
    void statusTerminalNaoTemSaida(StatusCredenciamento terminal) {
        assertThat(terminal.terminal()).isTrue();
        assertThat(terminal.proximosPermitidos()).isEmpty();
    }
}
