
package br.dirpap;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VerificadorValidade {

    public String verificar(String texto) {

        if (texto == null || texto.isBlank()) {
            return "DATA NÃO IDENTIFICADA";
        }

        // Procura uma data depois de "Data de validade:"
        Pattern padrao = Pattern.compile(
            "(?i)DATA\\s+DE\\s+VALIDADE\\s*:\\s*(\\d{2}/\\d{2}/\\d{4})"
        );

        Matcher resultado = padrao.matcher(texto);

        if (!resultado.find()) {
            return "DATA NÃO IDENTIFICADA";
        }

        String dataEncontrada = resultado.group(1);

        try {
            DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(
                        java.time.format.ResolverStyle.STRICT
                    );

            LocalDate vencimento =
                LocalDate.parse(dataEncontrada, formato);

            LocalDate hoje = LocalDate.now();

            if (vencimento.isBefore(hoje)) {
                return "VENCIDA EM " + dataEncontrada;
            }

            return "NO PRAZO ATÉ " + dataEncontrada;

        } catch (DateTimeParseException e) {
            return "DATA INVÁLIDA: " + dataEncontrada;
        }
    }
}
