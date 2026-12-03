package siga;

import java.util.List;

/**
 * Contrato de acesso aos dados de {@link Aluno} (padrão DAO), com as quatro
 * operações do CRUD.
 *
 * <p>Ele fala a linguagem do domínio e não a do banco(não tem tabela, coluna
 * nem SQL), logo o {@link ServicoAluno} depende só desta interface e não sabe
 * onde os alunos ficam guardados (veja o ADR 0001). A matrícula é a chave que
 * identifica cada aluno em todas as operações.</p>
 */
public interface AlunoDAO {

    /**
     * Guarda um aluno novo.
     *
     * @param aluno aluno a ser guardado; não pode ser nulo e a matrícula dele
     *              não pode existir ainda
     * @throws IllegalStateException se já existir um aluno com a mesma
     *                               matrícula
     */
    void inserir(Aluno aluno);

    /**
     * Procura um aluno pela matrícula.
     *
     * @param matricula matrícula procurada, comparada de forma exata(diferença
     *                  de maiúscula ou espaço conta como outra matrícula)
     * @return o aluno com essa matrícula, ou {@code null} quando não existir;
     *         ou seja, aqui a ausência não lança exceção e quem chama precisa
     *         conferir o retorno
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Lista todos os alunos guardados, na ordem em que foram inseridos.
     *
     * @return uma lista nova a cada chamada(vazia quando não tem aluno), logo
     *         adicionar ou remover itens dela não altera o que está guardado
     */
    List<Aluno> listarTodos();

    /**
     * Troca os dados do aluno que tem a mesma matrícula do aluno recebido.
     *
     * @param aluno aluno com os dados novos; a matrícula dele é usada para
     *              achar o registro e não pode ser nula
     * @throws IllegalStateException se não existir aluno com essa matrícula
     */
    void atualizar(Aluno aluno);

    /**
     * Remove o aluno com a matrícula informada.
     *
     * @param matricula matrícula do aluno a ser removido
     * @throws IllegalStateException se não existir aluno com essa matrícula,
     *                               pois remover algo que não existe não pode
     *                               passar como sucesso
     */
    void remover(String matricula);
}
