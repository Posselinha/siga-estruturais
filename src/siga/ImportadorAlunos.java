package siga;

/**
 * Copia para o {@link AlunoDAO} os alunos que vêm de uma {@link FonteDeAlunos}.
 *
 * <p>Depende só da interface e não da classe do legado, logo trocar a origem
 * dos alunos é passar outra fonte no construtor, sem alterar esta classe.</p>
 */
public class ImportadorAlunos {

    private final FonteDeAlunos fonte;
    private final AlunoDAO dao;

    /**
     * Cria o importador com a origem e o destino dos alunos.
     *
     * @param fonte de onde os alunos são lidos a cada {@link #importar()};
     *              não pode ser nula (não é conferido aqui)
     * @param dao   onde cada aluno lido é inserido; não pode ser nulo (não é
     *              conferido aqui)
     */
    public ImportadorAlunos(FonteDeAlunos fonte, AlunoDAO dao) {
        this.fonte = fonte;
        this.dao = dao;
    }

    /**
     * Lê todos os alunos da fonte e insere um por um no DAO, na mesma ordem.
     *
     * <p>Não existe controle de transação, ou seja, se a inserção falhar no
     * meio os alunos inseridos antes continuam no DAO. Fora que chamar duas
     * vezes com o {@link AlunoDAOMemoria} falha logo no primeiro aluno, visto
     * que a matrícula dele já vai estar cadastrada.</p>
     *
     * @return quantidade de alunos inseridos; {@code 0} quando a fonte não
     *         devolve nenhum aluno
     * @throws IllegalStateException repassa sem tratar o erro do DAO quando
     *                               já existe aluno com a mesma matrícula
     */
    public int importar() {
        int importados = 0;
        for (Aluno aluno : fonte.listar()) {
            dao.inserir(aluno);
            importados++;
        }
        return importados;
    }
}