package siga;

/**
 * Ponto único de entrada para matricular um aluno, escondendo as seis classes
 * do subsistema de matrícula e a ordem correta de chamá-las.
 *
 * <p>A tela (e futuramente uma matrícula em lote) chama só
 * {@link #matricular(String, String, String)}, logo a regra de negócio fica
 * aqui e não na camada de apresentação (veja o ADR 0002).</p>
 */
public class FachadaMatricula {

    private final ValidadorCpf validadorCpf;
    private final AlunoDAO alunoDAO;
    private final ControleVagas controleVagas;
    private final CalculadoraDesconto calculadoraDesconto;
    private final MatriculaDAO matriculaDAO;
    private final NotificadorEmail notificador;

    /**
     * Cria a fachada com as peças do subsistema, que chegam todas prontas pelo
     * construtor (quem monta é o {@code Main}).
     *
     * @param validadorCpf        confere o CPF antes de qualquer outro passo
     * @param alunoDAO            onde o aluno é procurado pela matrícula; ele
     *                            precisa já ter sido importado
     * @param controleVagas       confere e reserva a vaga na turma
     * @param calculadoraDesconto define o percentual de desconto do aluno
     * @param matriculaDAO        onde a matrícula nova é gravada
     * @param notificador         envia a confirmação ao aluno no final
     */
    public FachadaMatricula(ValidadorCpf validadorCpf, AlunoDAO alunoDAO, ControleVagas controleVagas, CalculadoraDesconto calculadoraDesconto, MatriculaDAO matriculaDAO, NotificadorEmail notificador) {
        this.validadorCpf = validadorCpf;
        this.alunoDAO = alunoDAO;
        this.controleVagas = controleVagas;
        this.calculadoraDesconto = calculadoraDesconto;
        this.matriculaDAO = matriculaDAO;
        this.notificador = notificador;
    }

    /**
     * Matricula o aluno na turma, fazendo todos os passos na ordem: valida o
     * CPF; busca o aluno; confere a vaga; calcula o desconto; grava a
     * matrícula; reserva a vaga; envia a confirmação.
     *
     * <p>As três validações acontecem antes de gravar qualquer coisa, então
     * quando uma delas falha nada é gravado nem reservado. Algo interessante a
     * se notar é que a situação do aluno não é conferida, ou seja, um aluno
     * inativo também consegue ser matriculado.</p>
     *
     * @param matricula   matrícula do aluno já cadastrado no {@link AlunoDAO}
     *                    (ex.: {@code "2024001"})
     * @param cpf         CPF do aluno, com ou sem pontuação; só é conferido se
     *                    tem 11 dígitos, sem checar os dígitos verificadores
     * @param codigoTurma código da turma (ex.: {@code "DSM-2A"}); turma que
     *                    o {@link ControleVagas} não conhece conta como sem
     *                    vaga
     * @return a matrícula criada, com o desconto em fração ({@code 0.5} para
     *         bolsista e {@code 0.0} para os demais) e não em porcentagem
     * @throws IllegalArgumentException se o CPF for nulo ou não tiver 11
     *                                  dígitos
     * @throws IllegalStateException    se nenhum aluno tiver essa matrícula ou
     *                                  se a turma não tiver vaga
     */
    public Matricula matricular(String matricula, String cpf, String codigoTurma) {
        if (!validadorCpf.valido(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        Aluno aluno = alunoDAO.buscarPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalStateException("Aluno não encontrado: " + matricula);
        }
        if (!controleVagas.haVaga(codigoTurma)) {
            throw new IllegalStateException("Turma sem vagas: " + codigoTurma);
        }

        double desconto = calculadoraDesconto.calcular(aluno);
        Matricula nova = new Matricula(aluno, codigoTurma, desconto);

        matriculaDAO.inserir(nova);
        controleVagas.reservar(codigoTurma);
        notificador.enviarConfirmacao(aluno, nova);

        return nova;
    }
}