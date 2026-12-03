package siga;

import java.util.List;

/** Porta de persistência das matrículas. Pronta. */
public interface MatriculaDAO {

    /**
     * Guarda uma matrícula.
     *
     * @param matricula matrícula já criada pela {@link FachadaMatricula};
     *                  não existe controle de duplicidade, logo inserir duas
     *                  vezes guarda duas vezes
     */
    void inserir(Matricula matricula);

    /**
     * Lista todas as matrículas guardadas.
     *
     * @return cópia da lista na ordem de inserção; vazia quando ainda não há
     *         matrícula
     */
    List<Matricula> listarTodas();
}
