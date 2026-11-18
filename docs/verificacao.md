# Verificação do ambiente

Registro de 17 de novembro de 2026, no Windows. Para repetir a verificação local, abrir o PowerShell na raiz deste repositório e executar `npm.cmd test`.

| Item | Verificação executada | Resultado |
| --- | --- | --- |
| Git | `git --version` | 2.56.0.windows.1 |
| Node.js e npm | `node --version` e `npm.cmd --version` | Node 24.14.1 e npm 11.11.0 |
| Codex CLI | `codex --version` e `codex login status` | 0.169.0 e login do ChatGPT reconhecido. O ambiente restrito emitiu um aviso de acesso à pasta temporária do Codex |
| GitHub CLI e Gitleaks | Busca dos executáveis no PATH | `gh` e `gitleaks` indisponíveis no terminal desta sessão |
| Context7 e Playwright | Lista de servidores MCP, pacotes globais npm e arquivos do projeto | Sem configuração desses servidores no CLI consultado e sem dependência dessas ferramentas no projeto |
| Material do Superpowers | `git hash-object` sobre o texto da skill e a licença | Os dois arquivos correspondem aos objetos da revisão indicada em ferramentas.md |
| Teste da estrutura | `npm.cmd test` | 6 testes passaram, 0 falharam e 0 foram ignorados |
| Descoberta pelo próprio Codex | `skills/list` via servidor local do Codex, com perfil temporário na pasta do projeto como diretório de trabalho | O Codex retornou as três skills com `enabled=true` e zero erros de carregamento. Esse teste verificou a descoberta, sem iniciar uma conversa com o modelo |
| Destino Git | `git remote get-url origin` e consulta à conta conectada | Destino informado pelo estudante: `https://github.com/marqsbrito/consulta-cnpj-academico.git` |

## Alcance dos testes

Os testes locais conferem documentação e links relativos, cabeçalhos das três skills, integridade da cópia licenciada e exclusão de arquivos locais no Git. A etapa não inclui testes funcionais de CNPJ, chamadas a cadastros externos ou uma auditoria de segurança. O projeto não instalou pacotes de terceiros nem ativou serviços pagos.

## Acesso ao GitHub

A integração do ChatGPT confirmou acesso de leitura e escrita ao repositório privado e publicou o README na branch `main`. O terminal desta sessão continuou sem resolver o endereço github.com. A publicação foi feita pela conexão do GitHub com o ChatGPT.

## Decisões pendentes

Confirmar com o setor o caso de uso, a fonte cadastral autorizada, os campos necessários e o critério de avaliação do protótipo. Os exemplos de aceite em escopo.md servem para essa conversa.
