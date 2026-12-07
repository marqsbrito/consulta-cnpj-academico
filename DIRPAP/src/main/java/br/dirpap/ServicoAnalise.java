package br.dirpap;

import java.io.IOException;

public class ServicoAnalise {
    private final LeitorPDF leitor = new LeitorPDF();
    private final AnalisadorCertidao analisador = new AnalisadorCertidao();
    private final VerificadorValidade validade = new VerificadorValidade();
    private final ExtratorDadosCertidao extrator = new ExtratorDadosCertidao();

    public String analisar(byte[] arquivo) throws IOException {
        String texto = leitor.extrairTexto(arquivo);

        // Mesmo que não dê para ler, informamos o problema. Não inventamos uma situação.
        if (texto == null || texto.isBlank()) texto = "";

        // O arquivo segue diretamente para a análise. A conexão HTTPS já
        // protege a transmissão; não precisamos calcular um hash separado.
        ResultadoAnalise resultado = new ResultadoAnalise(
                extrator.extrairTitulo(texto),
                extrator.identificarOrgao(texto),
                extrator.extrairTitular(texto),
                extrator.extrairDocumento(texto),
                extrator.extrairCodigo(texto),
                analisador.identificarSituacao(texto),
                validade.verificar(texto)
        );
        return resultado.apresentar();
    }
}
