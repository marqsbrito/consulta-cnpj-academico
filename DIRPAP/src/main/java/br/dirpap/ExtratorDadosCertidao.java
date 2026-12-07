package br.dirpap;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExtratorDadosCertidao {
    public static final String AUSENTE = "NÃO IDENTIFICADO";

    private String buscar(String texto, String expressao) {
        if (texto == null || texto.isBlank()) return AUSENTE;
        Matcher achado = Pattern.compile(expressao,
                Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.UNICODE_CASE)
                .matcher(texto);
        return achado.find() ? achado.group(1).trim() : AUSENTE;
    }

    public String extrairTitular(String texto) {
        return buscar(texto, "^\\s*(?:Nome|Raz[aã]o\\s+Social)\\s*:\\s*([^\\r\\n]+)");
    }

    public String extrairDocumento(String texto) {
        // Guarda  o tipo, para abrir depois o portal federal certo (PF ou PJ).
        if (texto == null) return AUSENTE;
        Matcher achado = Pattern.compile(
                "^\\s*(CPF|CNPJ)\\s*:\\s*([A-Z0-9./-]+)",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE).matcher(texto);
        return achado.find() ? achado.group(1).toUpperCase(Locale.ROOT)
                + ": " + achado.group(2) : AUSENTE;
    }

    public String extrairCodigo(String texto) {
        if (texto == null || texto.isBlank()) return AUSENTE;
        String limpo = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT)
                .replaceAll("[\\p{Z}\\s]+", " ");
        // Código da Receita e outros rótulos comuns. Outros modelos podem precisar de ajuste.
        Matcher achado = Pattern.compile(
                "(?:CODIGO DE CONTROLE DA CERTIDAO|CODIGO DE AUTENTICIDADE|"
                + "CODIGO DE VALIDACAO|NUMERO DA CERTIDAO)\\s*:\\s*([A-Z0-9.-]{6,45})")
                .matcher(limpo);
        return achado.find() ? achado.group(1) : AUSENTE;
    }

    public String identificarOrgao(String texto) {
        if (texto == null || texto.isBlank()) return AUSENTE;
        String comeco = texto.substring(0, Math.min(texto.length(), 1200));
        String t = Normalizer.normalize(comeco, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        boolean federal = t.contains("RECEITA FEDERAL")
                && t.contains("FAZENDA NACIONAL");
        boolean goias = (t.contains("ESTADO DE GOIAS") || t.contains("SECRETARIA DE ESTADO DA ECONOMIA"))
                && (t.contains("GOIAS") || t.contains("FAZENDA PUBLICA ESTADUAL"));
        if (federal && goias) return AUSENTE;
        if (federal) return "FEDERAL - RECEITA/PGFN";
        if (goias) return "ESTADUAL - GOIÁS";
        return AUSENTE;
    }

    public String extrairTitulo(String texto) {
        return buscar(texto, "^\\s*(CERTID[AÃ]O[^\\r\\n]{0,115})");
    }
}
