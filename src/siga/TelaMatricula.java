package siga;

/**
 * Camada de apresentação da matrícula (simulada com mensagens no console).
 *
 * <p>Depende de um único colaborador, a {@link FachadaMatricula}, e cuida
 * somente de chamar a matrícula e mostrar o sucesso ou o erro.</p>
 */
public class TelaMatricula {

    private final FachadaMatricula fachada;

    /**
     * Cria a tela com a fachada que faz a matrícula de fato.
     *
     * @param fachada responsável por toda a regra da matrícula; não pode ser
     *                nula (não é conferido aqui)
     */
    public TelaMatricula(FachadaMatricula fachada) {
        this.fachada = fachada;
    }

    /**
     * Representa o clique no botão de matricular: repassa os dados para a
     * fachada e mostra o resultado no console.
     *
     * <p>Não lança as exceções de validação da fachada
     * ({@code IllegalArgumentException} e {@code IllegalStateException}),
     * visto que elas viram uma linha {@code [tela] Erro: ...} com a mensagem
     * delas; qualquer outra exceção passa adiante sem tratamento.</p>
     *
     * @param matricula   matrícula digitada na tela
     * @param cpf         CPF digitado na tela, com ou sem pontuação
     * @param codigoTurma código da turma escolhida (ex.: {@code "DSM-2A"})
     */
    public void aoClicarEmMatricular(String matricula, String cpf, String codigoTurma) {
        try {
            Matricula nova = fachada.matricular(matricula, cpf, codigoTurma);
            System.out.println("   [tela] Matrícula realizada: " + nova);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("   [tela] Erro: " + e.getMessage());
        }
    }
}