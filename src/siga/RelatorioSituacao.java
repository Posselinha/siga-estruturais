package siga;

/**
 * Relatório que mostra na tela a situação (ativo ou inativo) de cada aluno.
 *
 * <p>Consome a mesma {@link FonteDeAlunos} do {@link ImportadorAlunos}, logo
 * os dois mostram a mesma situação para o mesmo aluno.</p>
 */
public class RelatorioSituacao {

    private final FonteDeAlunos fonte;

    /**
     * Cria o relatório em cima da fonte de alunos.
     *
     * @param fonte de onde os alunos são lidos a cada {@link #imprimir()};
     *              não pode ser nula (não é conferido aqui)
     */
    public RelatorioSituacao(FonteDeAlunos fonte) {
        this.fonte = fonte;
    }

    /**
     * Imprime no console um cabeçalho e uma linha por aluno, na ordem da fonte.
     *
     * <p>Os alunos são lidos direto da fonte e não do DAO, então o relatório
     * mostra o que a origem tem no momento, mesmo que a importação não tenha
     * sido feita. Com a fonte vazia sai só o cabeçalho.</p>
     */
    public void imprimir() {
        System.out.println("   Situação segundo o relatório:");
        for (Aluno aluno : fonte.listar()) {
            System.out.println("     " + aluno);
        }
    }
}