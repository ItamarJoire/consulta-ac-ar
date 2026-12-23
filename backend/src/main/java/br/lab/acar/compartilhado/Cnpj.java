package br.lab.acar.compartilhado;

import java.util.regex.Pattern;

/**
 * Validação de CNPJ, já no formato alfanumérico (letras nas 12 primeiras posições),
 * que a Receita Federal passou a emitir em 2026. Os dois dígitos verificadores
 * continuam numéricos e são calculados pelo módulo 11, usando o valor
 * (código ASCII - 48) de cada caractere. Para CNPJs só com números o resultado
 * é o mesmo do algoritmo antigo.
 */
public final class Cnpj {

    private static final Pattern FORMATO = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");
    private static final Pattern REPETIDO = Pattern.compile("(.)\\1{13}");
    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private Cnpj() {
    }

    /** Remove a máscara, valida e devolve os 14 caracteres em maiúsculas. */
    public static String normalizar(String entrada) {
        if (entrada == null) {
            throw new RegraDeNegocioException("CNPJ é obrigatório");
        }
        String valor = entrada.replaceAll("[.\\-/\\s]", "").toUpperCase();
        if (!FORMATO.matcher(valor).matches() || REPETIDO.matcher(valor).matches()) {
            throw new RegraDeNegocioException("CNPJ inválido");
        }
        int dv1 = digito(valor, PESOS_DV1);
        int dv2 = digito(valor, PESOS_DV2);
        if (valor.charAt(12) - '0' != dv1 || valor.charAt(13) - '0' != dv2) {
            throw new RegraDeNegocioException("CNPJ inválido");
        }
        return valor;
    }

    public static boolean valido(String entrada) {
        try {
            normalizar(entrada);
            return true;
        } catch (RegraDeNegocioException e) {
            return false;
        }
    }

    private static int digito(String valor, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (valor.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
