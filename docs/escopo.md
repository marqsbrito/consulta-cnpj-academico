# Escopo e decisões

**Objetivo acadêmico.** Ajudar um servidor a conferir um identificador e consultar as informações cadastrais que o setor definir como necessárias. A primeira entrega deste repositório é o ambiente de trabalho. A escolha de uma fonte e o desenvolvimento da aplicação pertencem às próximas etapas.

## Questões para a primeira conversa com o setor

1. Em qual tarefa alguém consulta um CNPJ hoje e o que precisa decidir depois?
2. Quais campos a pessoa realmente lê? De onde vêm e como identifica a data de referência?
3. Como ela procede com entrada incorreta, cadastro ausente ou serviço indisponível?
4. Com quais exemplos fictícios o representante conseguiria avaliar o protótipo?

## Desenho proposto

| Componente | Entrada e saída | Onde começar |
| --- | --- | --- |
| Interface | Texto digitado → mensagem sobre formato, dígitos e resultado da consulta | Uma página HTML com JavaScript e rótulos em português |
| Domínio | Identificador como texto → formato e dígitos verificadores | Funções puras e testes locais, sem dependência de navegador ou rede |
| Consulta | Identificador validado → encontrado, ausente ou falha temporária | Adaptador simulado com dados sintéticos e indicação visível de simulação |
| Integração real | Contrato do adaptador → resposta normalizada com origem e data, quando disponíveis | Avaliar com o setor a fonte, permissão de uso, atualização, custo, campos e limites. Criar backend apenas se necessário |

A proposta inicial dispensa login, banco de dados, histórico de pesquisas e implantação na infraestrutura pública. Adotar outras tecnologias exige um requisito concreto. A estrutura de código pode crescer para `src/dominio/`, `src/consulta/` e `src/interface/` quando houver implementação.

## Exemplos de aceite para o futuro protótipo

| Entrada ou condição | Resultado esperado |
| --- | --- |
| Exemplo técnico da Receita `12.ABC.345/01DE-35` | Reconhecer formato e dígitos corretos. Manter a situação cadastral como desconhecida antes da consulta |
| Mesmo exemplo com final `36` | Informar erro de dígito e dispensar a chamada à fonte |
| CNPJ numérico com zero inicial | Preservar todos os caracteres e verificar os dígitos pelo mesmo critério oficial |
| Letra na posição de um dígito verificador ou símbolo inesperado | Indicar erro de entrada. Remover apenas a máscara admitida segundo a política documentada |
| Resposta de ausência prevista no contrato da fonte | Informar que o registro não foi encontrado naquela fonte |
| Tempo esgotado, erro de rede ou limite excedido | Informar indisponibilidade. Manter situação desconhecida e permitir nova tentativa |
| Demonstração com dados sintéticos | Identificar a simulação junto ao resultado |

O identificador tem 14 posições. As primeiras 12 admitem algarismos e, no formato alfanumérico, letras maiúsculas de A a Z. As duas finais são dígitos. Uma validação matemática não comprova existência, situação ativa ou regularidade fiscal. Referências da [Receita Federal](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj) e do [exemplo oficial de cálculo](https://normas.receita.fazenda.gov.br/sijut2consulta/anexoOutros.action?idArquivoBinario=76195).
