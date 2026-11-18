# Instruções de desenvolvimento

Este repositório contém um projeto acadêmico de consulta e validação de CNPJ. William coordena as decisões com o setor participante. Use português brasileiro nas explicações e mensagens da interface. Explique cada mudança em termos que um estudante de ADS consiga reproduzir.

## Como trabalhar

- Leia README.md e docs/escopo.md antes de propor uma funcionalidade. Identifique a pergunta do setor, o resultado esperado e uma forma de demonstrá-lo.
- Trabalhe apenas na tarefa solicitada. Mantenha o custo incremental em zero. Confira origem, licença, versão, conteúdo e scripts de instalação de qualquer componente novo antes de executá-lo.
- Comece com exemplos sintéticos e respostas de consulta simuladas e identificadas como tal. Preserve zeros à esquerda. Consulte o manual da Receita antes de alterar a regra dos dígitos verificadores.
- Trate a escolha da fonte cadastral, os campos e a autorização institucional como decisões em aberto até haver evidência. Guarde credenciais e documentos do setor fora do Git. Exija autorização para publicar dados institucionais, implantar ou executar mudanças destrutivas.
- Rode os testes aplicáveis. Informe comando, resultado observado, limite do teste e pendências. Diferencie um plano, uma mudança local e uma entrega publicada.

## Responsabilidades

| Frente | Entrega sob sua responsabilidade | Verificação |
| --- | --- | --- |
| Arquitetura | Registrar a necessidade do setor e separar interface, validação local e fonte de dados | O cálculo pode ser testado sem rede |
| Frontend | Entrada como texto, rótulo acessível, navegação por teclado e mensagens em português | O usuário distingue entrada inválida, consulta em andamento e resposta da fonte |
| Backend e integração | Definir contrato de consulta, origem, campos, prazo de resposta e tratamento de falhas | Um teste simulado cobre registro encontrado, ausente e serviço indisponível |
| Segurança | Revisar dados exibidos, registros de execução, segredos e dependências alteradas | Inspecionar o diff e usar exemplos públicos de documentação ou sintéticos |
| Testes | Cobrir os dois formatos, erros de entrada e os estados da consulta | Registrar o comando e o resultado de cada execução |

As frentes são responsabilidades que o estudante e o Codex podem assumir na mesma sessão. A proposta de arquitetura e os critérios de aceite estão em docs/escopo.md.
