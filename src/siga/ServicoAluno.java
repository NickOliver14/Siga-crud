package siga;

import java.util.List;

/**
 * Camada de serviço do cadastro de alunos: é aqui que fica a regra do domínio
 * (nome obrigatório e média entre 0 e 10) antes de qualquer acesso ao
 * {@link AlunoDAO}.
 *
 * <p>Eu deixei a validação só nesta classe, logo a tela não repete a regra e
 * só trata as exceções que saem daqui (veja o ADR 0002). Toda falha é avisada
 * por exceção e nenhuma operação falha em silêncio.</p>
 */
public class ServicoAluno {

    private final AlunoDAO dao;

    /**
     * Cria o serviço usando o DAO informado.
     *
     * @param dao onde os alunos são guardados; quem escolhe a implementação é
     *            quem cria o serviço(no projeto é o {@code Main}). Não pode ser
     *            nulo, mas o construtor não confere isso e o erro só aparece
     *            na primeira operação
     */
    public ServicoAluno(AlunoDAO dao) {
        this.dao = dao;
    }

    /**
     * Valida e cadastra um aluno novo.
     *
     * @param aluno aluno a ser cadastrado; não pode ser nulo
     * @throws IllegalArgumentException se o nome for nulo ou só com espaços,
     *                                  ou se a média estiver fora da faixa de
     *                                  {@code 0} a {@code 10}(os dois inclusos)
     * @throws IllegalStateException    se já existir aluno com a mesma
     *                                  matrícula
     * @throws NullPointerException     se {@code aluno} for nulo
     */
    public void cadastrar(Aluno aluno) {
        validar(aluno);
        dao.inserir(aluno);
    }


    /**
     * Busca um aluno pela matrícula.
     *
     * <p>Diferente do {@link AlunoDAO#buscarPorMatricula(String)}, que devolve
     * {@code null}, aqui a ausência vira exceção; ou seja, este método nunca
     * devolve {@code null}.</p>
     *
     * @param matricula matrícula procurada(comparação exata)
     * @return o aluno com essa matrícula, nunca {@code null}
     * @throws IllegalArgumentException se não existir aluno com essa matrícula
     */
    public Aluno consultar(String matricula) {
        Aluno aluno = dao.buscarPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado: " + matricula);
        }
        return aluno;
    }

    /**
     * Lista todos os alunos cadastrados, na ordem de cadastro.
     *
     * @return cópia da lista do DAO(vazia quando não tem aluno), logo mexer
     *         nela não altera o cadastro
     */
    public List<Aluno> listar() {
        return dao.listarTodos();
    }


    /**
     * Valida os dados novos e troca o aluno que tem a mesma matrícula.
     *
     * <p>A matrícula não muda: ela é a chave usada para achar o registro.</p>
     *
     * @param aluno aluno com os dados novos; não pode ser nulo
     * @throws IllegalArgumentException se o nome ou a média forem inválidos
     *                                  (mesma regra do {@link #cadastrar(Aluno)})
     *                                  ou se não existir aluno com essa
     *                                  matrícula
     * @throws NullPointerException     se {@code aluno} for nulo
     */
    public void alterar(Aluno aluno) {
        validar(aluno);
        consultar(aluno.getMatricula());
        dao.atualizar(aluno);
    }


    /**
     * Exclui o aluno com a matrícula informada.
     *
     * @param matricula matrícula do aluno a ser excluído
     * @throws IllegalArgumentException se não existir aluno com essa matrícula;
     *                                  nesse caso nada é removido
     */
    public void excluir(String matricula) {
        consultar(matricula);
        dao.remover(matricula);
    }


    private void validar(Aluno aluno) {
        if (aluno.getNome() == null || aluno.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        if (aluno.getMedia() < 0 || aluno.getMedia() > 10) {
            throw new IllegalArgumentException("Média deve estar entre 0 e 10.");
        }
    }
}
