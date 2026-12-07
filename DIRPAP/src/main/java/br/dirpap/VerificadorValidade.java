package br.dirpap;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VerificadorValidade {
    private static final DateTimeFormatter DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern PADRAO = Pattern.compile(
            "(?:DATA\\s+DE\\s+VALIDADE|VALIDA\\s+ATE|VALIDADE\\s+ATE|VALIDADE)\\s*:?\\s*(\\d{2}/\\d{2}/\\d{4})");

    public String verificar(String texto) {
        if (texto == null || texto.isBlank()) return "DATA NÃO IDENTIFICADA";

        // Tira acentos e espaços duplicados.
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\p{Z}\\s]+", " ");

        Matcher achado = PADRAO.matcher(normalizado);
        if (!achado.find()) return "DATA NÃO IDENTIFICADA";

        String data = achado.group(1);
        try {
            LocalDate vencimento = LocalDate.parse(data, DATA);
            // Se ainda não venceu, o documento ainda está no prazo.
            return vencimento.isBefore(LocalDate.now())
                    ? "VENCIDA EM " + data : "NO PRAZO ATÉ " + data;
        } catch (DateTimeParseException e) {
            return "DATA INVÁLIDA: " + data;
        }
    }
}
