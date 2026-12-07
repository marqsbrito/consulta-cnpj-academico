package br.dirpap;

import java.text.Normalizer;
import java.util.Locale;

public class AnalisadorCertidao {

    public String identificarSituacao(String texto) {
        if (texto == null || texto.isBlank()) return "NÃO IDENTIFICADA";

        // Procura principalmente no começo do PDF, onde costuma estar o título.
        //
        String inicio = texto.substring(0, Math.min(texto.length(), 1200));
        String titulo = Normalizer.normalize(inicio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\p{Z}\\s]+", " ");

        if (titulo.matches("(?s).*CERTIDAO POSITIVA.{0,100}EFEITOS? DE NEGATIVA.*")
                || titulo.contains("POSITIVA COM EFEITOS DE NEGATIVA")) {
            return "POSITIVA COM EFEITOS DE NEGATIVA";
        }
        if (titulo.contains("CERTIDAO POSITIVA")
                || titulo.matches("(?s).*CERTIDAO DE DEBITO.{0,100} - POSITIVA.*")) {
            return "POSITIVA";
        }
        if (titulo.contains("CERTIDAO NEGATIVA")
                || titulo.matches("(?s).*CERTIDAO DE DEBITO.{0,100} - NEGATIVA.*")) {
            return "NEGATIVA";
        }
        return "NÃO IDENTIFICADA";
    }
}
