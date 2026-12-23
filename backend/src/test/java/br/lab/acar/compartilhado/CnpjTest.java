package br.lab.acar.compartilhado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjTest {

    @Test
    void aceitaCnpjNumericoComMascara() {
        assertThat(Cnpj.normalizar("11.111.111/0001-91")).isEqualTo("11111111000191");
    }

    @Test
    void aceitaCnpjAlfanumericoDoExemploDaReceita() {
        assertThat(Cnpj.normalizar("12.ABC.345/01DE-35")).isEqualTo("12ABC34501DE35");
        assertThat(Cnpj.normalizar("12abc34501de35")).isEqualTo("12ABC34501DE35");
    }

    @ParameterizedTest
    @ValueSource(strings = {"11111111000192", "00000000000000", "123", "12ABC34501DE36", "12ABC34501DEA5", "' OR 1=1 --"})
    void rejeitaCnpjInvalido(String entrada) {
        assertThatThrownBy(() -> Cnpj.normalizar(entrada)).isInstanceOf(RegraDeNegocioException.class);
    }
}
