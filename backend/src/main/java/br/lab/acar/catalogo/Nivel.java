package br.lab.acar.catalogo;

/** Posição da AC na cadeia da ICP-Brasil. */
public enum Nivel {
    RAIZ,
    PRIMEIRO,
    SEGUNDO;

    /** Nível exigido da AC superior, ou null para a Raiz. */
    public Nivel nivelDoSuperior() {
        return switch (this) {
            case RAIZ -> null;
            case PRIMEIRO -> RAIZ;
            case SEGUNDO -> PRIMEIRO;
        };
    }
}
