package br.lab.acar.credenciamento;

import java.util.EnumSet;
import java.util.Set;

/**
 * Máquina de estados do credenciamento. As transições permitidas ficam aqui, no domínio,
 * e não espalhadas por controllers: é o único lugar que precisa mudar se a regra mudar.
 */
public enum StatusCredenciamento {
    EM_CREDENCIAMENTO,
    CREDENCIADA,
    SUSPENSA,
    DESCREDENCIADA,
    EXTINTA;

    public Set<StatusCredenciamento> proximosPermitidos() {
        return switch (this) {
            case EM_CREDENCIAMENTO -> EnumSet.of(CREDENCIADA, DESCREDENCIADA);
            case CREDENCIADA -> EnumSet.of(SUSPENSA, DESCREDENCIADA, EXTINTA);
            case SUSPENSA -> EnumSet.of(CREDENCIADA, DESCREDENCIADA, EXTINTA);
            case DESCREDENCIADA, EXTINTA -> EnumSet.noneOf(StatusCredenciamento.class);
        };
    }

    public boolean podeIrPara(StatusCredenciamento novo) {
        return proximosPermitidos().contains(novo);
    }

    public boolean terminal() {
        return this == DESCREDENCIADA || this == EXTINTA;
    }

    /** Status em que a entidade ainda opera ou pode voltar a operar. */
    public boolean ativo() {
        return this == CREDENCIADA || this == SUSPENSA;
    }
}
