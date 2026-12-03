package siga;

import java.util.List;

/** Interface do DAO, estabelecida na Aula 7. Pronta. */
public interface AlunoDAO {

    /**
     * Guarda um aluno novo.
     *
     * @param aluno aluno a ser guardado; a matrícula dele é a chave e não pode
     *              se repetir
     * @throws IllegalStateException se já existir aluno com a mesma matrícula
     *                               (é o que o {@link AlunoDAOMemoria} faz)
     */
    void inserir(Aluno aluno);

    /**
     * Procura um aluno pela matrícula.
     *
     * @param matricula matrícula exata, sem espaços (ex.: {@code "2024001"})
     * @return o aluno encontrado, ou {@code null} quando não existe nenhum com
     *         essa matrícula (não lança exceção)
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Lista todos os alunos guardados.
     *
     * @return cópia da lista na ordem de inserção; alterar ela não altera o
     *         DAO, e quando não há alunos a lista vem vazia
     */
    List<Aluno> listarTodos();
}
