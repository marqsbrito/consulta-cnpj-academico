package br.dirpap;

public class ResultadoAnalise {
    private final String tipo;
    private final String orgao;
    private final String titular;
    private final String documento;
    private final String codigo;
    private final String situacao;
    private final String validade;

    public ResultadoAnalise(String tipo, String orgao, String titular, String documento,
                           String codigo, String situacao, String validade) {
        this.tipo = tipo;
        this.orgao = orgao;
        this.titular = titular;
        this.documento = documento;
        this.codigo = codigo;
        this.situacao = situacao;
        this.validade = validade;
    }

    public String grupo() {
        // Positiva precisa aparecer como pendência, mesmo se houver outros dados faltando.
        if (situacao.equals("POSITIVA")) return "POSITIVAS";
        if (validade.startsWith("VENCIDA")) return "VENCIDAS";

        // Não é chamada de "negativa conferida" se não conseguimos ler os dados principais.
        boolean completo = !titular.equals(ExtratorDadosCertidao.AUSENTE)
                && !documento.equals(ExtratorDadosCertidao.AUSENTE)
                && !codigo.equals(ExtratorDadosCertidao.AUSENTE)
                && !orgao.equals(ExtratorDadosCertidao.AUSENTE)
                && validade.startsWith("NO PRAZO");

        if (!completo) return "INCONCLUSIVAS";
        if (situacao.equals("NEGATIVA")) return "NEGATIVAS";
        if (situacao.equals("POSITIVA COM EFEITOS DE NEGATIVA")) return "POSITIVAS COM EFEITOS DE NEGATIVA";
        return "INCONCLUSIVAS";
    }

    private String portal() {
        if (orgao.startsWith("FEDERAL")) {
            if (documento.startsWith("CPF:")) {
                return "https://solucoes.receita.fazenda.gov.br/Servicos/certidao/certaut/NIAutentic.asp?origem=pf";
            }
            if (documento.startsWith("CNPJ:")) {
                return "https://solucoes.receita.fazenda.gov.br/Servicos/certidao/certaut/NIAutentic.asp?origem=pj";
            }
            return "https://servicos.receitafederal.gov.br/";
        }
        if (orgao.startsWith("ESTADUAL")) {
            // Página da Secretaria da Economia: o caminho exato depende do modelo da certidão.
            return "https://goias.gov.br/economia/";
        }
        return "VERIFIQUE O ÓRGÃO EMISSOR NO PRÓPRIO PDF";
    }

    public String apresentar() {
        return "GRUPO: " + grupo()
                + "\nCertidão: " + tipo
                + "\nÓrgão declarado: " + orgao
                + "\nTitular: " + titular
                + "\nCPF/CNPJ: " + documento
                + "\nCódigo: " + codigo
                + "\nSituação no PDF: " + situacao
                + "\nValidade: " + validade
                + "\nPortal para conferir: " + portal()
                + "\nAutenticidade oficial: NÃO VERIFICADA";
    }
}
