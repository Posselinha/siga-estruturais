# ADR 0001 — Dados do legado atrás da interface `FonteDeAlunos`

## Contexto

Referente à importação, o serviço da secretaria (`SecretariaLegadoWS`) entrega os alunos em uma matriz de texto, na qual cada linha tem a matrícula, o nome e a situação em letra, sendo que essa letra às vezes vem em minúscula e a classe não pode ser alterada, visto que é de outra equipe. Na versão inicial o `ImportadorAlunos` e o `RelatorioSituacao` recebiam a classe concreta do legado e cada um fazia a sua própria conversão da matriz para `Aluno`; o relatório usava `equalsIgnoreCase` e o importador só `equals`, fazendo com que a Ana Pereira (situação `"a"`) aparecesse ativa em um lugar e inativa no outro.

## Decisão

Eu criei a interface `FonteDeAlunos`, com o método `listar()` devolvendo uma `List<Aluno>`, e a classe `AdaptadorSecretariaLegado`, que implementa essa interface e recebe o `SecretariaLegadoWS` pelo construtor (composição). A conversão da matriz passou a existir somente no método privado `converter` do adaptador, com a regra da letra minúscula aplicada uma vez só (`equalsIgnoreCase`).

Depois disso, o `ImportadorAlunos` e o `RelatorioSituacao` passaram a receber uma `FonteDeAlunos` pelo construtor, logo a palavra `SecretariaLegadoWS` não aparece mais em nenhum dos dois e quem monta o adaptador e entrega ele para os clientes é o `Main`.

## Consequências

Primeiro, os dois clientes passaram a mostrar a mesma situação para o mesmo aluno, pois praticamente não tem mais como a conversão divergir, visto que ela só existe em um lugar. Segundo, trocar a origem dos alunos (um banco ou um arquivo, por exemplo) seria criar outra implementação de `FonteDeAlunos`, sem mexer no importador nem no relatório.

Quanto ao custo, são dois arquivos a mais e um passo a mais no `Main`, que agora precisa criar o adaptador antes dos clientes. Fora que o adaptador consulta o legado a cada `listar()`, então o importador e o relatório consultam o serviço duas vezes; em tese isso não atrapalha na atividade, mas com um serviço remoto de verdade seria uma questão a rever. Por fim, o adaptador confia no formato do legado, ou seja, uma linha com menos de três colunas ainda quebra com `ArrayIndexOutOfBoundsException`.

## Alternativa descartada

De começo, eu pensei em só corrigir o `equals` do importador para `equalsIgnoreCase`, deixando os dois trechos de conversão como estavam. Isso resolveria o sintoma (a Ana apareceria ativa nos dois lugares), porém a conversão continuaria duplicada e os dois clientes continuariam presos à classe concreta do legado, fazendo com que a próxima mudança no formato precisasse ser lembrada em dois lugares, que foi justamente o que gerou a divergência.
