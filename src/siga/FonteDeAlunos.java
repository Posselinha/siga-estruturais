package siga;

import java.util.List;

/**
 * Contrato de onde o SIGA busca a lista de alunos, sem precisar saber em qual
 * formato eles estão guardados na origem.
 *
 * <p>Os clientes ({@link ImportadorAlunos} e {@link RelatorioSituacao}) dependem
 * só desta interface, logo a conversão do formato de origem fica em um único
 * lugar, que hoje é o {@link AdaptadorSecretariaLegado} (veja o ADR 0001).</p>
 */
public interface FonteDeAlunos {

    /**
     * Devolve os alunos da origem já convertidos para {@link Aluno}, com a
     * situação (ativo ou inativo) definida.
     *
     * <p>Em tese cada chamada consulta a origem de novo e devolve uma lista nova,
     * visto que a implementação atual não guarda nada em memória; ou seja,
     * alterar a lista devolvida não altera a origem nem as próximas chamadas.</p>
     *
     * @return alunos na mesma ordem em que a origem entregou; uma lista vazia
     *         quando a origem não tem nenhum aluno, nunca {@code null}
     */
    List<Aluno> listar();
}
