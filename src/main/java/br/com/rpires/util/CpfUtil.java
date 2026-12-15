package br.com.rpires.util;

public class CpfUtil {

    private CpfUtil() {
    }

    // Tira pontos, traços, parênteses e espaços.
    public static String somenteNumeros(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    public static boolean isValido(String cpf) {
        String numeros = somenteNumeros(cpf);
        // São 11 números, e não podem ser todos iguais.
        if (!numeros.matches("\\d{11}") || numeros.matches("(\\d)\\1{10}")) {
            return false;
        }
        return digito(numeros, 9) == numeros.charAt(9) - '0'
                && digito(numeros, 10) == numeros.charAt(10) - '0';
    }

    private static int digito(String numeros, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (numeros.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = soma * 10 % 11;
        return resto == 10 ? 0 : resto;
    }

    public static String formatar(String cpf) {
        String numeros = somenteNumeros(cpf);
        return numeros.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }
}
