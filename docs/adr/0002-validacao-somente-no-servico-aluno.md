# ADR 0002 — Regra de validação só no `ServicoAluno`

## Contexto

No código inicial a regra da média estava em dois lugares: no `ServicoAluno` e no `Main`, e com limites diferentes(0 a 10 em um e 0 a 100 no outro). Ou seja, dependendo de por onde o aluno entrava a mesma média era aceita ou recusada, e regra duplicada tende a divergir cada vez mais com o tempo. Além disso o serviço tinha só o cadastro, então as operações novas(alterar, por exemplo) também iam precisar validar.

## Decisão

Eu tirei a validação do `Main` e deixei a regra em um único método privado, o `validar(Aluno)` do `ServicoAluno`, que confere o nome obrigatório e a média entre 0 e 10. O `cadastrar` e o `alterar` chamam esse mesmo método antes de acessar o DAO. Quando alguma coisa está errada o serviço lança exceção com a mensagem do problema(`IllegalArgumentException` para dado inválido ou aluno não encontrado e `IllegalStateException`, vinda do DAO, para matrícula repetida) e o `Main` só captura e mostra essa mensagem, sem repetir nenhuma regra.

## Consequências

Primeiro, mudar a faixa da média ou acrescentar uma regra nova passou a ser alterar um método só, e todas as operações passam a seguir a regra nova juntas. Segundo, a tela ficou só com a apresentação: cada método auxiliar do `Main` tem um `try/catch` que mostra o motivo da falha, logo nenhuma operação informa sucesso quando não deu certo.

Por fim, tem um custo e algumas limitações. O `Main` captura as duas exceções em todos os métodos, então ele não diferencia "dado inválido" de "aluno não encontrado" a não ser pela mensagem. O `validar` também não confere a matrícula(uma matrícula vazia é aceita) e nem `NaN` na média, visto que `NaN` não é menor que 0 nem maior que 10. E quem usar a `AlunoDAOMemoria` direto, sem passar pelo serviço, consegue guardar um aluno inválido, pois a regra não está no DAO nem no `Aluno`.

## Alternativa descartada

Eu considerei colocar a validação no construtor do `Aluno`, o que em tese garantiria que nenhum aluno inválido existisse em lugar nenhum do sistema. Não segui por dois motivos: a atividade trata o `Aluno` como uma entidade pronta que não é alvo da alteração e pede explicitamente o `validar(Aluno)` no serviço; fora que o `Main` cria alunos inválidos de propósito para mostrar as mensagens de erro, e com a validação no construtor esses casos falhariam antes de chegar no serviço.
