package br.dirpap;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Stream;

public class ClienteTerminal {
    private static final URI ENDERECO = URI.create("https://127.0.0.1:8443/analisar");
    private static final long LIMITE = 5L * 1024 * 1024;
    private static HttpClient HTTP;
    private static boolean protocoloMostrado = false;

    public static void main(String[] args) {
        try {
            HTTP = prepararClienteSeguro();
        } catch (Exception e) {
            System.out.println("Não foi possível iniciar o cliente HTTPS: " + e.getMessage());
            System.out.println("Execute configurar-certificado.cmd na pasta DIRPAP.");
            return;
        }
        Scanner teclado = new Scanner(System.in);
        while (true) {
            System.out.println("\n======== DIRPAP ========");
            System.out.println("1 - Enviar uma certidão");
            System.out.println("2 - Enviar lote de certidões");
            System.out.println("3 - Como usar");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            if (!teclado.hasNextLine()) return;

            String opcao = teclado.nextLine().trim();
            try {
                switch (opcao) {
                    case "1" -> enviarUnica(teclado);
                    case "2" -> enviarLote(teclado);
                    case "3" -> ajuda();
                    case "0" -> { System.out.println("DIRPAP encerrado."); return; }
                    default -> System.out.println("Digite 0, 1, 2 ou 3.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Caminho inválido; confira o que foi colado.");
            }
        }
    }

    private static HttpClient prepararClienteSeguro() throws Exception {
        // O cliente confia APENAS no certificado público que geramos para o sistema.
        // Não aceita qualquer certificado.
        Path arquivo = Path.of("certs", "dirpap-local.cer");
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            Certificate certificado = CertificateFactory.getInstance("X.509")
                    .generateCertificate(entrada);
            KeyStore confiaveis = KeyStore.getInstance(KeyStore.getDefaultType());
            confiaveis.load(null, null);
            confiaveis.setCertificateEntry("dirpap-local", certificado);
            TrustManagerFactory gerenciador = TrustManagerFactory.getInstance(
                    TrustManagerFactory.getDefaultAlgorithm());
            gerenciador.init(confiaveis);
            SSLContext tls = SSLContext.getInstance("TLS");
            tls.init(null, gerenciador.getTrustManagers(), null);
            return HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .sslContext(tls)
                    .build();
        }
    }

    private static Path pedirCaminho(Scanner teclado) {
        System.out.print("Cole o caminho do arquivo ou pasta: ");
        String caminho = teclado.nextLine().trim();
        // O Windows às vezes copia caminhos entre aspas. Tiramos só as aspas externas.
        if (caminho.length() >= 2 && caminho.startsWith("\"") && caminho.endsWith("\"")) {
            caminho = caminho.substring(1, caminho.length() - 1);
        }
        return Path.of(caminho);
    }

    private static void enviarUnica(Scanner teclado) {
        Path pdf = pedirCaminho(teclado);
        String resposta = enviar(pdf);
        System.out.println("\nArquivo: " + pdf.getFileName());
        System.out.println(resposta);
    }

    private static void enviarLote(Scanner teclado) {
        Path pasta = pedirCaminho(teclado);
        if (!Files.isDirectory(pasta)) {
            System.out.println("Pasta não encontrada.");
            return;
        }
        List<Path> pdfs;
        try (Stream<Path> arquivos = Files.list(pasta)) {
            pdfs = arquivos.filter(Files::isRegularFile).filter(ClienteTerminal::ehPdf)
                    .sorted().toList();
        } catch (IOException e) {
            System.out.println("Não foi possível abrir a pasta: " + e.getMessage());
            return;
        }
        if (pdfs.isEmpty()) {
            System.out.println("Nenhum PDF encontrado na pasta.");
            return;
        }

        // Cada PDF vai em uma requisição. Se um falhar, os outros continuam.
        Map<String, List<String>> grupos = new LinkedHashMap<>();
        for (String grupo : List.of("NEGATIVAS", "POSITIVAS", "POSITIVAS COM EFEITOS DE NEGATIVA",
                "VENCIDAS", "INCONCLUSIVAS")) {
            grupos.put(grupo, new ArrayList<>());
        }

        for (Path pdf : pdfs) {
            String resposta = enviar(pdf);
            String grupo = "INCONCLUSIVAS";
            if (resposta.startsWith("GRUPO: ")) {
                grupo = resposta.substring(7).split("\\R", 2)[0].trim();
            }
            if (!grupos.containsKey(grupo)) grupo = "INCONCLUSIVAS";
            grupos.get(grupo).add("Arquivo: " + pdf.getFileName() + "\n" + resposta);
        }

        System.out.println("\n======== RELATÓRIO DO LOTE ========");
        for (var grupo : grupos.entrySet()) {
            System.out.println("\n=== " + grupo.getKey() + " (" + grupo.getValue().size() + ") ===");
            if (grupo.getValue().isEmpty()) System.out.println("Nenhum documento.");
            for (String item : grupo.getValue()) System.out.println(item + "\n----------------------");
        }
        System.out.println("Total de PDFs: " + pdfs.size());
        System.out.println("IMPORTANTE: a autenticidade ainda depende do portal oficial.");
    }

    private static boolean ehPdf(Path pdf) {
        return pdf.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf");
    }

    private static String enviar(Path pdf) {
        if (!Files.isRegularFile(pdf) || !ehPdf(pdf)) return "ERRO: arquivo PDF não encontrado.";
        try {
            if (Files.size(pdf) > LIMITE) return "ERRO: PDF acima de 5 MB.";
            HttpRequest pedido = HttpRequest.newBuilder(ENDERECO)
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/pdf")
                    .POST(HttpRequest.BodyPublishers.ofFile(pdf)).build();
            HttpResponse<String> resposta = HTTP.send(pedido, HttpResponse.BodyHandlers.ofString());
            if (!protocoloMostrado && resposta.sslSession().isPresent()) {
                // Essa mensagem é uma evidência de que a comunicação usou TLS.
                System.out.println("Conexão protegida com "
                        + resposta.sslSession().get().getProtocol());
                protocoloMostrado = true;
            }
            return resposta.statusCode() == 200 ? resposta.body()
                    : "ERRO HTTP " + resposta.statusCode() + ": " + resposta.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "ERRO: envio interrompido.";
        } catch (IOException e) {
            return "ERRO: sem comunicação com o servidor ou falha na leitura do arquivo.";
        }
    }

    private static void ajuda() {
        System.out.println("\nCOMO USAR:");
        System.out.println("1. Configure o certificado uma vez e inicie o servidor HTTPS.");
        System.out.println("2. Escolha um PDF ou uma pasta com vários PDFs.");
        System.out.println("3. Cole o caminho completo do Windows e pressione Enter.");
        System.out.println("4. Veja negativas, positivas, vencidas e inconclusivas.");
        System.out.println("5. Confira a autenticidade no portal oficial mostrado.");
        System.out.println("Limite: 5 MB por PDF; documentos digitalizados podem exigir revisão.");
        System.out.println("O DIRPAP não substitui a conferência oficial.");
    }
}
