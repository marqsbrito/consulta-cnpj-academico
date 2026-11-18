# Consulta e validação de CNPJ

Ambiente de desenvolvimento de um protótipo acadêmico para uma instituição pública. O estudante encontra aqui as decisões de escopo, as instruções do Codex e um teste que confere se a estrutura do projeto continua íntegra.

## Primeiros cinco minutos no Windows

1. Na pasta `Prefeitura`, abra o PowerShell e entre em `consulta-cnpj-academico` com o comando abaixo. Em outro computador, clone o repositório e abra a pasta clonada.
2. Execute o teste. Ele usa Node.js 24 e Git, sem baixar pacotes. `npm.cmd` funciona no PowerShell inclusive quando o atalho `npm.ps1` está bloqueado.
3. Abra essa mesma pasta no Codex ou execute `codex` nela. Para a primeira tarefa, use o pedido logo abaixo.

```powershell
cd .\consulta-cnpj-academico
npm.cmd test
```

**Primeiro pedido ao Codex:** “Use $revisar-validacao-cnpj para montar uma tabela de testes para CNPJ numérico e alfanumérico. Explique o exemplo da Receita. Nesta etapa, entregue apenas os critérios de aceite.”

| Para quê | Como usar |
| --- | --- |
| Preparar a conversa com o setor | No ChatGPT, descreva a rotina sem dados de empresas ou pessoas e peça perguntas com base em [Escopo e decisões](docs/escopo.md) |
| Orientar o desenvolvimento | O Codex lê [AGENTS.md](AGENTS.md). Abra o projeto pela pasta que contém esse arquivo |
| Projetar a consulta | Peça ao Codex: “Use $revisar-consulta-cadastral e proponha as mensagens para cadastro ausente e para serviço fora do ar” |
| Conferir uma entrega | Peça ao Codex: “Use $verification-before-completion, rode os testes relevantes e explique o que eles comprovaram” |
| Acompanhar o histórico | No PowerShell, use `git status`, `git diff` e `git log -1 --oneline`. No GitHub, a aba **Code** mostra os arquivos publicados |
| Entender as escolhas de ferramentas | Consulte a [avaliação com fontes](docs/ferramentas.md) e o [registro de verificação](docs/verificacao.md) |

## Estado do projeto

A aplicação está em fase de definição. A base contém documentação, três skills de repositório e testes de ambiente. A interface, a lógica de validação e a consulta cadastral serão desenvolvidas em etapas posteriores. O representante do setor ainda precisa confirmar o fluxo de uso e os campos necessários.
