# ADR 0002 — Matrícula orquestrada pela `FachadaMatricula`

## Contexto

Falando agora da matrícula, na versão inicial a `TelaMatricula` recebia seis classes pelo construtor (`ValidadorCpf`, `AlunoDAO`, `ControleVagas`, `CalculadoraDesconto`, `MatriculaDAO` e `NotificadorEmail`) e, dentro do `aoClicarEmMatricular`, chamava cada uma na ordem certa. Ou seja, a regra de negócio da matrícula (validar o CPF antes de buscar o aluno, conferir a vaga antes de gravar, reservar a vaga e só depois notificar) estava na camada de apresentação, e uma matrícula em lote possivelmente acabaria copiando essas linhas e divergindo com o tempo.

## Decisão

Eu criei a classe `FachadaMatricula`, que recebe as seis peças pelo construtor e oferece uma única operação, `matricular(matricula, cpf, codigoTurma)`, com toda a orquestração que antes ficava na tela. Ela devolve a `Matricula` criada ou lança `IllegalArgumentException` (CPF inválido) e `IllegalStateException` (aluno não encontrado ou turma sem vaga).

Com isso a `TelaMatricula` passou a receber somente a fachada e a conter apenas a chamada e o tratamento do erro, mostrando `[tela] Matrícula realizada` ou `[tela] Erro`. A montagem das peças e da fachada ficou no `Main`.

## Consequências

Primeiro, a ordem dos passos ficou em um único lugar, logo uma matrícula em lote ou outra tela pode chamar o mesmo `matricular` sem repetir a regra. Segundo, a tela ficou com uma dependência só, o que de certa forma deixa ela mais simples de ler e de trocar.

Quanto ao custo, é uma classe a mais e o construtor da fachada tem seis parâmetros, que agora o `Main` precisa montar. Algo interessante a se notar é que a fachada não tem uma interface, então a tela depende da classe concreta `FachadaMatricula`; para a atividade isso não atrapalha, mas testar a tela sem o subsistema exigiria criar essa interface. Fora que a fachada continua seguindo o comportamento das peças prontas, ou seja, não confere se o aluno está ativo e o CPF só é validado pela quantidade de dígitos.

## Alternativa descartada

Eu considerei manter a orquestração na tela e só agrupar as seis dependências em um objeto único (um "pacote" de serviços) passado pelo construtor. Em tese isso reduziria o construtor da tela para um parâmetro, porém a tela continuaria conhecendo as seis classes e a ordem de chamá-las, visto que o problema principal era o excesso de passos expostos e não a quantidade de parâmetros.
