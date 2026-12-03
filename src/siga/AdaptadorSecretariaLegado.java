package siga;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador que faz o {@link SecretariaLegadoWS} (serviço de terceiros que eu
 * não posso alterar) atender a interface {@link FonteDeAlunos} do SIGA.
 *
 * <p>É o único lugar do sistema que conhece o formato da matriz do legado
 * (coluna 0 a matrícula, coluna 1 o nome e coluna 2 a situação em letra), logo
 * a regra da letra minúscula é aplicada uma vez só, aqui dentro.</p>
 */
public class AdaptadorSecretariaLegado implements FonteDeAlunos {

    private static final int COLUNA_MATRICULA = 0;
    private static final int COLUNA_NOME = 1;
    private static final int COLUNA_SITUACAO = 2;
    private static final String SITUACAO_ATIVO = "A";

    private final SecretariaLegadoWS servico;

    /**
     * Cria o adaptador em cima do serviço legado, que fica guardado por
     * composição e é consultado a cada {@link #listar()}.
     *
     * @param servico serviço da secretaria que entrega a matriz de texto; não
     *                pode ser nulo, porém isso não é conferido aqui, sendo
     *                que o erro só aparece na primeira chamada de
     *                {@link #listar()}
     */
    public AdaptadorSecretariaLegado(SecretariaLegadoWS servico) {
        this.servico = servico;
    }

    /**
     * Consulta o serviço legado e converte cada linha da matriz em um
     * {@link Aluno}.
     *
     * <p>A situação {@code "A"} ou {@code "a"} vira ativo e qualquer outro
     * valor (inclusive {@code "I"}, {@code "i"} ou {@code null}) vira inativo,
     * visto que o sistema de origem às vezes manda a letra em minúscula.</p>
     *
     * @return um aluno por linha da matriz, na mesma ordem do legado; lista
     *         vazia quando o legado não devolve nenhuma linha
     * @throws NullPointerException           se o serviço passado no
     *                                        construtor for nulo
     * @throws ArrayIndexOutOfBoundsException se alguma linha da matriz tiver
     *                                        menos de três colunas
     */
    @Override
    public List<Aluno> listar() {
        List<Aluno> alunos = new ArrayList<>();
        for (String[] linha : servico.consultarTabelaAlunos()) {
            alunos.add(converter(linha));
        }
        return alunos;
    }

    private Aluno converter(String[] linha) {
        Aluno aluno = new Aluno(linha[COLUNA_MATRICULA], linha[COLUNA_NOME]);
        aluno.setAtivo(SITUACAO_ATIVO.equalsIgnoreCase(linha[COLUNA_SITUACAO]));
        return aluno;
    }
}