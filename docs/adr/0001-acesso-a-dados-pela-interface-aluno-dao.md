# ADR 0001 — Acesso aos dados pela interface `AlunoDAO`

## Contexto

O `ServicoAluno` precisa guardar, buscar, alterar e remover alunos, só que onde esses alunos ficam guardados não é atribuição dele. Se o serviço criasse a lista ou a classe de armazenamento com `new` dentro dele mesmo, a regra de negócio ficaria presa a esse jeito de guardar os dados; logo trocar a lista em memória por um banco me obrigaria a mexer justamente na classe que valida os alunos.

## Decisão

Eu mantive a interface `AlunoDAO` (que veio da Aula 7) com as quatro operações do CRUD escritas na linguagem do domínio(`inserir`, `buscarPorMatricula`, `listarTodos`, `atualizar` e `remover`) e fiz o `ServicoAluno` depender só dela. A implementação concreta é a `AlunoDAOMemoria`, que guarda os alunos em um `ArrayList`, e ela chega pelo construtor do `ServicoAluno`; ou seja, quem escolhe qual usar é o `Main`.

## Consequências

Primeiro, trocar o armazenamento passou a ser criar outra classe que implemente `AlunoDAO` e passar ela no `Main`, sem alterar o `ServicoAluno`. Segundo, o serviço pode ser testado com um DAO falso, o que ajuda visto que o projeto ainda não tem testes automatizados. Por fim, o custo é que quem cria o serviço agora precisa informar o DAO, além de que o construtor não confere se ele é nulo(o erro só aparece na primeira operação).

Fora que quem implementar um DAO novo precisa seguir regras que a interface não obriga pelo compilador: o `buscarPorMatricula` devolve `null` quando não acha, o `listarTodos` devolve uma lista nova(e não a interna) e o `atualizar` e o `remover` lançam `IllegalStateException` quando a matrícula não existe. Essas regras estão escritas no Javadoc da `AlunoDAO`, pois se uma implementação nova não seguir o serviço volta a ter exclusão silenciosa ou coleção exposta.

## Alternativa descartada

Eu pensei em deixar o `ServicoAluno` com a própria `List<Aluno>` como atributo e fazer o CRUD direto nela, sem DAO nenhum. Em tese seria menos arquivos e funcionaria igual para a atividade, mas misturaria a regra de negócio com o armazenamento; logo qualquer mudança no jeito de guardar(um banco, um arquivo) exigiria alterar o serviço e testar a validação de novo junto.
