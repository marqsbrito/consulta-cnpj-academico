---
name: revisar-consulta-cadastral
description: Use ao desenhar ou revisar uma consulta cadastral do protótipo, escolher uma fonte ou testar a distinção entre cadastro ausente e serviço indisponível.
---

# Revisar a consulta cadastral

1. Identificar a tarefa do servidor, os campos necessários e a fonte proposta. Registrar o que o representante confirmou e o que continua aberto em docs/escopo.md.
2. Para fonte real, verificar documentação primária, autorização de uso, custo, limites, atualização e resposta de ausência. Se algum item essencial estiver em aberto, construir o contrato com respostas simuladas e identificar a simulação na interface.
3. Mapear separadamente resposta encontrada, ausência documentada, tempo esgotado, resposta inesperada e excesso de requisições. Não converter falha de serviço em cadastro inexistente ou inativo.
4. Revisar a exposição de dados na interface, na URL, em logs e nos testes. Usar apenas campos necessários e dados sintéticos nas demonstrações. Manter eventuais chaves no servidor.
5. Entregar uma tabela com condição da fonte, estado interno, mensagem em português e caso de teste. Registrar se cada linha foi proposta, simulada ou verificada em uma integração autorizada.
