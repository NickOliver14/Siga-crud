package siga;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementação de {@link AlunoDAO} que guarda os alunos em uma lista na
 * memória.
 *
 * <p>Nada é gravado em disco nem em banco, então tudo some quando o programa
 * termina. A busca percorre a lista inteira, o que na minha visão é suficiente
 * para a atividade mas não para muitos alunos.</p>
 */
public class AlunoDAOMemoria implements AlunoDAO {

    private final List<Aluno> armazem = new ArrayList<>();

    /**
     * Acrescenta o aluno no fim da lista depois de conferir que a matrícula
     * ainda não existe.
     *
     * @param aluno aluno a ser guardado; não pode ser nulo
     * @throws IllegalStateException se já existir aluno com a mesma matrícula
     * @throws NullPointerException  se {@code aluno} for nulo
     */
    @Override
    public void inserir(Aluno aluno) {
        if (buscarPorMatricula(aluno.getMatricula()) != null) {
            throw new IllegalStateException(
                    "Já existe aluno com a matrícula " + aluno.getMatricula());
        }
        armazem.add(aluno);
    }

    /**
     * Percorre a lista e devolve o primeiro aluno com a matrícula informada.
     *
     * @param matricula matrícula procurada(comparação exata com {@code equals})
     * @return o aluno encontrado, ou {@code null} quando não existir
     */
    @Override
    public Aluno buscarPorMatricula(String matricula) {
        for (Aluno aluno : armazem) {
            if (aluno.getMatricula().equals(matricula)) {
                return aluno;
            }
        }
        return null; 
    }

    /**
     * Devolve uma cópia da lista interna(cópia defensiva).
     *
     * @return lista nova com os mesmos alunos, vazia quando não tem nenhum;
     *         os objetos {@link Aluno} são os mesmos, mas como eles não têm
     *         setter isso não deixa ninguém alterar o que está guardado
     */
    @Override
    public List<Aluno> listarTodos() {
        return new ArrayList<>(armazem); 
    }

    /**
     * Substitui, na mesma posição da lista, o aluno que tem a mesma matrícula.
     *
     * @param aluno aluno com os dados novos; não pode ser nulo
     * @throws IllegalStateException se não existir aluno com essa matrícula
     * @throws NullPointerException  se {@code aluno} for nulo
     */
    @Override
    public void atualizar(Aluno aluno) {
        for (int i = 0; i < armazem.size(); i++) {
            if (armazem.get(i).getMatricula().equals(aluno.getMatricula())) {
                armazem.set(i, aluno);
                return;
            }
        }
        throw new IllegalStateException(
                "Aluno não encontrado: " + aluno.getMatricula());
    }

    /**
     * Remove o aluno com a matrícula informada.
     *
     * @param matricula matrícula do aluno a ser removido
     * @throws IllegalStateException se não existir aluno com essa matrícula
     */
    @Override
    public void remover(String matricula) {
        Aluno encontrado = buscarPorMatricula(matricula);
        if (encontrado == null) {
            throw new IllegalStateException("Aluno não encontrado: " + matricula);
        }
        armazem.remove(encontrado);
    }
}