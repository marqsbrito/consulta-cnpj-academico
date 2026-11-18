---
name: revisar-validacao-cnpj
description: Use ao especificar, implementar ou revisar a entrada de CNPJ, o cálculo dos dígitos verificadores e seus casos de teste neste projeto.
---

# Revisar a validação de CNPJ

1. Identificar se o pedido trata de especificação, revisão de código ou implementação. Ler docs/escopo.md. Em revisão, apontar arquivo e evidência. Em especificação, entregar critérios de aceite.
2. Conferir no manual técnico da Receita indicado no escopo as posições admitidas, a conversão ASCII menos 48 e o módulo 11. Manter o identificador como texto, inclusive nos testes com zero inicial.
3. Distinguir a máscara aceita dos caracteres proibidos. Recusar caracteres inesperados em vez de apagá-los silenciosamente. Documentar a política para minúsculas e espaços.
4. Conferir um caso numérico, o exemplo técnico alfanumérico com final 35 e sua mutação com final 36, uma letra em cada posição verificadora, comprimento incorreto e zero inicial. Usar exemplo de documentação ou dado sintético.
5. Conferir que a mensagem de sucesso afirma apenas que a estrutura e os dígitos conferem. Identificar o que precisaria de uma consulta a uma fonte.
6. Entregar a tabela de entrada, resultado esperado e evidência. Se houver implementação, executar os testes correspondentes e registrar falhas ou lacunas. O teste de ambiente do repositório cobre apenas a configuração.
