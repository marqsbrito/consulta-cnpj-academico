package br.dirpap;

import java.text.Normalizer;
import java.util.Locale;

public class AnalisadorCertidao {

    public String identificarSituacao(String texto) {
        if (texto == null || texto.isBlank()) {
            return "NÃO IDENTIFICADA";
        }

        // Normaliza o texto extraído
        String normalizado = Normalizer
            .normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toUpperCase(Locale.ROOT)
            .replaceAll("\\s+", " ");

        // Classificação preliminar da certidão
        if (normalizado.contains("POSITIVA COM EFEITOS DE NEGATIVA")
            || normalizado.contains("POSITIVA COM EFEITO DE NEGATIVA")) {

            return "POSITIVA COM EFEITOS DE NEGATIVA";

        } else if (normalizado.contains("CERTIDAO POSITIVA")) {

            return "POSITIVA";

        } else if (normalizado.contains("CERTIDAO NEGATIVA")) {

            return "NEGATIVA";

        } else {
            return "NÃO IDENTIFICADA";
        }
    }
}