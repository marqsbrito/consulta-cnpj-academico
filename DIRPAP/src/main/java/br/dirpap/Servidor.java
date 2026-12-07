package br.dirpap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpsServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsParameters;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import java.security.KeyStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class Servidor {
    private static final int PORTA = 8443;
    private static final int TAMANHO_MAXIMO = 5 * 1024 * 1024; // 5 MB por PDF
    private final Semaphore vagas = new Semaphore(2);
    private final ServicoAnalise servico = new ServicoAnalise();

    public static void main(String[] args) throws Exception {
        Servidor app = new Servidor();

        
        SSLContext tls = carregarCertificado();

        // HTTPS prontege a conversa entre cliente e servidor.
        HttpsServer https = HttpsServer.create(new InetSocketAddress("127.0.0.1", PORTA), 8);
        https.setHttpsConfigurator(new HttpsConfigurator(tls) {
            @Override
            public void configure(HttpsParameters parametros) {
                SSLParameters ssl = getSSLContext().getDefaultSSLParameters();
                ssl.setProtocols(new String[]{"TLSv1.3", "TLSv1.2"});
                parametros.setSSLParameters(ssl);
            }
        });
        https.createContext("/saude", app::saude);
        https.createContext("/analisar", app::analisar);
        https.setExecutor(Executors.newFixedThreadPool(4));
        https.start();
        System.out.println("DIRPAP seguro: https://127.0.0.1:8443/saude");
        System.out.println("Abra o ClienteTerminal em outro terminal.");
    }

    private static SSLContext carregarCertificado() throws Exception {
        Path arquivo = Path.of("certs", "dirpap-local.p12");
        if (!Files.isRegularFile(arquivo)) {
            throw new IOException("Certificado ausente. Execute configurar-certificado.cmd primeiro.");
        }
        String senha = System.getenv("DIRPAP_KEYSTORE_PASSWORD");
        if (senha == null || senha.isEmpty()) {
            throw new IOException("Senha não informada. Use iniciar-servidor.cmd.");
        }
        char[] senhaTemporaria = senha.toCharArray();
        try {
            KeyStore armazenador = KeyStore.getInstance("PKCS12");
            try (InputStream entrada = Files.newInputStream(arquivo)) {
                armazenador.load(entrada, senhaTemporaria);
            }
            KeyManagerFactory gerenciador = KeyManagerFactory.getInstance(
                    KeyManagerFactory.getDefaultAlgorithm());
            gerenciador.init(armazenador, senhaTemporaria);
            SSLContext contexto = SSLContext.getInstance("TLS");
            contexto.init(gerenciador.getKeyManagers(), null, null);
            return contexto;
        } finally {
            Arrays.fill(senhaTemporaria, '\0');
        }
    }

    private void saude(HttpExchange pedido) throws IOException {
        try {
            if (!permitido(pedido)) responder(pedido, 403, "Endereço não permitido");
            else if (!pedido.getRequestMethod().equals("GET")) responder(pedido, 405, "Use GET");
            else responder(pedido, 200, "Servidor DIRPAP ativo");
        } finally {
            pedido.close();
        }
    }

    private void analisar(HttpExchange pedido) throws IOException {
        try {
            if (!permitido(pedido)) {
                responder(pedido, 403, "Endereço não permitido");
                return;
            }
            if (!pedido.getRequestMethod().equals("POST")) {
                responder(pedido, 405, "Use POST");
                return;
            }
            String tipo = pedido.getRequestHeaders().getFirst("Content-Type");
            if (tipo == null || !tipo.split(";", 2)[0].trim().equalsIgnoreCase("application/pdf")) {
                responder(pedido, 415, "Envie um PDF (application/pdf)");
                return;
            }
            // Evita iniciar mais de duas análises ao mesmo tempo.
            if (!vagas.tryAcquire()) {
                responder(pedido, 429, "Servidor ocupado; tente novamente");
                return;
            }
            try {
                String tamanho = pedido.getRequestHeaders().getFirst("Content-Length");
                if (tamanho != null) {
                    try {
                        long bytes = Long.parseLong(tamanho);
                        if (bytes < 0) {
                            responder(pedido, 400, "Tamanho inválido");
                            return;
                        }
                        if (bytes > TAMANHO_MAXIMO) {
                            responder(pedido, 413, "Limite de 5 MB por arquivo");
                            return;
                        }
                    } catch (NumberFormatException e) {
                        responder(pedido, 400, "Tamanho inválido");
                        return;
                    }
                }

                // Mesmo sem Content-Length, nunca lemos mais que 5 MB + 1 byte.
                byte[] pdf;
                try (InputStream entrada = pedido.getRequestBody()) {
                    pdf = entrada.readNBytes(TAMANHO_MAXIMO + 1);
                }
                if (pdf.length > TAMANHO_MAXIMO) {
                    responder(pedido, 413, "Limite de 5 MB por arquivo");
                    return;
                }
                if (pdf.length < 5 || pdf[0] != '%' || pdf[1] != 'P'
                        || pdf[2] != 'D' || pdf[3] != 'F' || pdf[4] != '-') {
                    responder(pedido, 415, "Arquivo não parece ser PDF");
                    return;
                }

                try {
                    responder(pedido, 200, servico.analisar(pdf));
                } catch (Exception e) {
                    // Não mostramos detalhes técnicos ao cliente nem guardamos dados do PDF no log.
                    responder(pedido, 422, "Não foi possível ler este PDF; confira manualmente");
                }
            } finally {
                vagas.release();
            }
        } finally {
            pedido.close();
        }
    }

    private boolean permitido(HttpExchange pedido) {
        String host = pedido.getRequestHeaders().getFirst("Host");
        String origem = pedido.getRequestHeaders().getFirst("Origin");
        return ("127.0.0.1:8443".equalsIgnoreCase(host)
                || "localhost:8443".equalsIgnoreCase(host))
                && (origem == null || "https://127.0.0.1:8443".equalsIgnoreCase(origem)
                || "https://localhost:8443".equalsIgnoreCase(origem));
    }

    private void responder(HttpExchange pedido, int codigo, String mensagem) throws IOException {
        byte[] resposta = mensagem.getBytes(StandardCharsets.UTF_8);
        pedido.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        pedido.getResponseHeaders().set("Cache-Control", "no-store");
        pedido.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        pedido.sendResponseHeaders(codigo, resposta.length);
        try (var saida = pedido.getResponseBody()) {
            saida.write(resposta);
        }
    }
}
