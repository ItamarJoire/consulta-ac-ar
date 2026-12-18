package br.lab.acar.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.lab.acar.compartilhado.RegraDeNegocioException;
import br.lab.acar.compartilhado.Uf;
import br.lab.acar.credenciamento.StatusCredenciamento;
import org.junit.jupiter.api.Test;

class AutoridadeCertificadoraTest {

    private final AutoridadeCertificadora raiz = credenciada(
            AutoridadeCertificadora.nova("Raiz", "00000000000191", Nivel.RAIZ, null, Uf.DF, null));

    @Test
    void novaAcComecaEmCredenciamento() {
        AutoridadeCertificadora ac = AutoridadeCertificadora.nova("AC 1", "11111111000191", Nivel.PRIMEIRO, raiz,
                Uf.SP, null);
        assertThat(ac.getStatus()).isEqualTo(StatusCredenciamento.EM_CREDENCIAMENTO);
    }

    @Test
    void segundoNivelNaoPodeApontarParaRaiz() {
        assertThatThrownBy(() -> AutoridadeCertificadora.nova("AC 2", "11111111000191", Nivel.SEGUNDO, raiz,
                Uf.SP, null)).isInstanceOf(RegraDeNegocioException.class).hasMessageContaining("PRIMEIRO");
    }

    @Test
    void raizNaoTemSuperior() {
        assertThatThrownBy(() -> AutoridadeCertificadora.nova("Outra raiz", "11111111000191", Nivel.RAIZ, raiz,
                Uf.SP, null)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void naoCredenciaSeASuperiorNaoEstiverCredenciada() {
        AutoridadeCertificadora primeiro = AutoridadeCertificadora.nova("AC 1", "11111111000191", Nivel.PRIMEIRO,
                raiz, Uf.SP, null);
        AutoridadeCertificadora segundo = AutoridadeCertificadora.nova("AC 2", "22222222000191", Nivel.SEGUNDO,
                primeiro, Uf.SP, null);
        assertThatThrownBy(() -> segundo.mudarStatus(StatusCredenciamento.CREDENCIADA))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void credenciarPreencheDataDeCredenciamento() {
        AutoridadeCertificadora ac = AutoridadeCertificadora.nova("AC 1", "11111111000191", Nivel.PRIMEIRO, raiz,
                Uf.SP, null);
        ac.mudarStatus(StatusCredenciamento.CREDENCIADA);
        assertThat(ac.getDataCredenciamento()).isNotNull();
    }

    @Test
    void acTerminalNaoPodeSerEditada() {
        AutoridadeCertificadora ac = AutoridadeCertificadora.nova("AC 1", "11111111000191", Nivel.PRIMEIRO, raiz,
                Uf.SP, null);
        ac.mudarStatus(StatusCredenciamento.DESCREDENCIADA);
        assertThatThrownBy(() -> ac.atualizarDados("Novo", "11111111000191", Uf.SP, null))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    private static AutoridadeCertificadora credenciada(AutoridadeCertificadora ac) {
        ac.mudarStatus(StatusCredenciamento.CREDENCIADA);
        return ac;
    }
}
