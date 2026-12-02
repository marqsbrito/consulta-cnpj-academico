
package br.dirpap;

import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Informe o caminho de um PDF.");
            return;
        }

        File arquivo = new File(args[0]);

        if (!arquivo.isFile()) {
            System.out.println("Arquivo não encontrado: " + args[0]);
            return;
        }

        try {
            // Solicita a leitura do PDF à classe LeitorPdf
            LeitorPDF leitorPdf = new LeitorPDF();
            String texto = leitorPdf.extrairTexto(arquivo);
            System.out.println("Texto extraído do PDF:\n" + texto);

            if (texto == null || texto.isBlank()) {
                System.out.println("O PDF não contém texto legível.");
                return;
            }

            // Normaliza o texto extraído
            AnalisadorCertidao analisador = new AnalisadorCertidao();
            String situacao = analisador.identificarSituacao(texto);
            VerificadorValidade verificador = new VerificadorValidade();
            String validade = verificador.verificar(texto);

            // Resultado da análise
            System.out.println("=== DIRPAP ===");
            System.out.println("Arquivo: " + arquivo.getName());
            System.out.println("Situação sugerida: " + situacao);
            System.out.println("Autenticidade: NÃO VERIFICADA");
            System.out.println("Validade: " + validade);

        } catch (IOException e) {
            System.out.println("Erro ao ler PDF: " + e.getMessage());
        }
    }
}
