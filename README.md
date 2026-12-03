# siga-estruturais

## 1. O que é isto

Projeto na qual eu importo os alunos de um sistema antigo da secretaria, mostro a situação de cada um (ativo ou inativo) e faço a matrícula do aluno em uma turma, conferindo o CPF, a vaga e o desconto de bolsista.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA — Aula 10: Adapter e Facade (código inicial) ===

1) Importação a partir do sistema legado
   Alunos importados: 4
   Situação segundo o importador:
     2024001 - Maria Silva (ativo)
     2024002 - Joao Souza (inativo)
     2024003 - Ana Pereira (ativo)
     2024004 - Carlos Almeida (ativo)

2) O mesmo dado, convertido por outro trecho do sistema
   Situação segundo o relatório:
     2024001 - Maria Silva (ativo)
     2024002 - Joao Souza (inativo)
     2024003 - Ana Pereira (ativo)
     2024004 - Carlos Almeida (ativo)

3) Matrícula pela tela
   [e-mail] Confirmação enviada a Maria Silva: Maria Silva em DSM-2A (desconto de 50%)
   [tela] Matrícula realizada: Maria Silva em DSM-2A (desconto de 50%)
   [tela] Erro: CPF inválido.
   [tela] Erro: Aluno não encontrado: 2024009
   [tela] Erro: Turma sem vagas: DSM-2B

Sua tarefa: ver o README.md e a ficha de atividade prática.
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
siga-estruturais/
├── README.md                          este documento (explica o projeto, como rodar e as minhas respostas)
├── atividades.md                      enunciado com as etapas da atividade
├── .gitignore                         deixa de fora o bin/ e o docs/api/ (gerados)
├── docs/adr/                          registros das duas decisões principais da refatoração
│   ├── 0001-adaptador-do-legado-por-fonte-de-alunos.md
│   └── 0002-matricula-pela-fachada.md
└── src/siga/
    ├── SecretariaLegadoWS.java        serviço antigo da secretaria (de terceiros, não pode ser alterado)
    ├── FonteDeAlunos.java             interface de onde o SIGA busca a lista de alunos
    ├── AdaptadorSecretariaLegado.java converte a matriz do legado em Aluno (único lugar que conhece o formato)
    ├── ImportadorAlunos.java          copia os alunos da fonte para o AlunoDAO
    ├── RelatorioSituacao.java         mostra a situação de cada aluno na tela
    ├── FachadaMatricula.java          faz a matrícula chamando as seis peças na ordem certa
    ├── TelaMatricula.java             tela simulada; só chama a fachada e mostra sucesso ou erro
    ├── ValidadorCpf.java              confere se o CPF tem 11 dígitos (pronta)
    ├── ControleVagas.java             vagas por turma, fixas no código (pronta)
    ├── CalculadoraDesconto.java       50% para bolsista e 0% para os demais (pronta)
    ├── NotificadorEmail.java          e-mail de confirmação, só imprime na tela (pronta)
    ├── Aluno.java                     entidade com os dados do aluno (pronta)
    ├── Matricula.java                 entidade com aluno, turma e desconto (pronta)
    ├── AlunoDAO.java                  interface de persistência dos alunos (pronta)
    ├── AlunoDAOMemoria.java           alunos guardados em memória (pronta)
    ├── MatriculaDAO.java              interface de persistência das matrículas (pronta)
    ├── MatriculaDAOMemoria.java       matrículas guardadas em memória (pronta)
    └── Main.java                      monta tudo e roda a demonstração em sequência
```

A pergunta que eu quis responder com esse diagrama é: depois da refatoração, os clientes ainda dependem do legado ou das peças da matrícula, ou só de um ponto de entrada?

```mermaid
classDiagram
    class FonteDeAlunos {
        <<interface>>
        +listar() List~Aluno~
    }
    class AdaptadorSecretariaLegado {
        -SecretariaLegadoWS servico
        +listar() List~Aluno~
    }
    class FachadaMatricula {
        +matricular(String, String, String) Matricula
    }
    ImportadorAlunos ..> FonteDeAlunos : recebe pelo construtor
    RelatorioSituacao ..> FonteDeAlunos : recebe pelo construtor
    FonteDeAlunos <|.. AdaptadorSecretariaLegado
    AdaptadorSecretariaLegado --> SecretariaLegadoWS : composição
    TelaMatricula --> FachadaMatricula : único colaborador
    FachadaMatricula --> ValidadorCpf
    FachadaMatricula --> AlunoDAO
    FachadaMatricula --> ControleVagas
    FachadaMatricula --> CalculadoraDesconto
    FachadaMatricula --> MatriculaDAO
    FachadaMatricula --> NotificadorEmail
```

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Conversão do legado no `AdaptadorSecretariaLegado`, atrás da interface `FonteDeAlunos` | a conversão estava duplicada no importador e no relatório, e o mesmo aluno aparecia ativo em um lugar e inativo no outro | [ADR 0001](docs/adr/0001-adaptador-do-legado-por-fonte-de-alunos.md) |
| Matrícula orquestrada pela `FachadaMatricula` | a tela conhecia seis classes e a ordem de chamá-las, ou seja, a regra de negócio estava na apresentação | [ADR 0002](docs/adr/0002-matricula-pela-fachada.md) |
| Colunas da matriz do legado em constantes nomeadas no adaptador | o índice `0`, `1` ou `2` solto não dizia qual dado era, e agora o formato fica descrito em um lugar só | só no código (`AdaptadorSecretariaLegado`) |
| Padrões diferentes para dois casos parecidos | um caso era de formato de dados incompatível e o outro de excesso de passos expostos | seção "Respostas da atividade", abaixo |

## 5. O que ainda não está pronto?

- Não tem persistência real nem e-mail de verdade. Os DAOs guardam tudo em memória (some quando o programa termina) e o `NotificadorEmail` só imprime na tela.
- A fachada não confere se o aluno está ativo, logo um aluno inativo (como o Joao Souza) consegue ser matriculado se o CPF e a vaga estiverem certos.
- O CPF só é conferido pela quantidade de dígitos (11), sem calcular os dígitos verificadores.
- As vagas são fixas no `ControleVagas` (`DSM-2A` com duas e `DSM-2B` com nenhuma), e uma turma que não está ali conta como sem vaga.
- A `TelaMatricula` depende da classe concreta `FachadaMatricula`, visto que a fachada não tem interface (está no ADR 0002).
- O adaptador consulta o legado a cada `listar()` e confia no formato dele, ou seja, uma linha com menos de três colunas quebra a importação (está no ADR 0001).
- O `importar()` não é transacional: se um aluno falhar no meio, os anteriores continuam no DAO, e rodar a importação duas vezes falha logo no primeiro aluno por matrícula repetida.
- O desconto é um `double` em fração (`0.5`) e só existe o desconto de bolsista.

## 6. Sobre os 19 avisos do Javadoc

- construtor do `Aluno` e `getMatricula`, `getNome`, `isAtivo`, `setAtivo`, `isBolsista` e `setBolsista` (só copiam ou devolvem o valor)
- construtor da `Matricula` e `getAluno`, `getCodigoTurma` e `getDesconto` (mesmo motivo)
- `main` do `Main` (é a demonstração que roda tudo em sequência)
- `calcular` da `CalculadoraDesconto`, construtor, `haVaga` e `reservar` do `ControleVagas`, `enviarConfirmacao` do `NotificadorEmail` e `valido` do `ValidadorCpf` (peças prontas do subsistema de matrícula; o contrato que importa para quem usa está no Javadoc do `matricular` da fachada)
- `consultarTabelaAlunos` do `SecretariaLegadoWS` (componente de terceiros que a atividade proíbe alterar; o formato dele já está descrito no comentário da classe e no Javadoc do adaptador)
