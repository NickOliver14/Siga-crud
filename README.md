# Siga-crud

## 1. O que é isto

É o cadastro de alunos onde eu completei as quatro operações do CRUD(cadastrar, consultar, alterar e excluir) e corrigi os três deslizes que vieram no código inicial da Aula 8. O sistema confere se o nome foi preenchido e se a média está entre 0 e 10, não deixa cadastrar duas vezes a mesma matrícula e avisa com uma mensagem clara quando alguma operação não dá certo.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA - CRUD completo (Etapa 4) ===

Cadastrado: 2026001 - Maria Silva (média 8.5)
Cadastrado: 2026002 - João Souza (média 6.0)
Não foi possível cadastrar: Já existe aluno com a matrícula 2026001
Não foi possível cadastrar: Média deve estar entre 0 e 10.
Não foi possível cadastrar: Nome é obrigatório.

Alunos cadastrados:
  2026001 - Maria Silva (média 8.5)
  2026002 - João Souza (média 6.0)
Encontrado: 2026001 - Maria Silva (média 8.5)
Não foi possível consultar: Aluno não encontrado: 0000000

Atualizado: 2026001 - Maria Silva (média 9.0)
Não foi possível alterar: Aluno não encontrado: 0000000
Não foi possível alterar: Média deve estar entre 0 e 10.

Aluno 2026002 removido com sucesso.
Não foi possível excluir: Aluno não encontrado: 0000000

Alunos cadastrados:
  2026001 - Maria Silva (média 9.0)
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
Siga-crud/
├── .gitignore                pastas geradas que não vão para o Git(bin/ e docs/api/)
├── README.md                 este documento(explica o projeto e como rodar)
├── atividade.md              as cinco etapas da ficha da atividade
├── docs/adr/                 registros das duas decisões principais do projeto
└── src/siga/
    ├── Aluno.java            entidade com nome, matrícula e média(veio pronta)
    ├── AlunoDAO.java         interface do CRUD, logo o serviço não fica preso ao armazenamento
    ├── AlunoDAOMemoria.java  CRUD em uma lista na memória(nada é gravado em disco)
    ├── ServicoAluno.java     regra do domínio; valida e chama o DAO
    └── Main.java             demonstração que testa os casos de sucesso e de erro
```

A pergunta que eu quis responder com esse diagrama é: onde fica a regra de validação e do que o `ServicoAluno` depende para guardar os alunos?

```mermaid
classDiagram
    class Main {
        +main(String[]) void
    }
    class ServicoAluno {
        -AlunoDAO dao
        +cadastrar(Aluno) void
        +consultar(String) Aluno
        +listar() List~Aluno~
        +alterar(Aluno) void
        +excluir(String) void
        -validar(Aluno) void
    }
    class AlunoDAO {
        <<interface>>
        +inserir(Aluno) void
        +buscarPorMatricula(String) Aluno
        +listarTodos() List~Aluno~
        +atualizar(Aluno) void
        +remover(String) void
    }
    Main --> ServicoAluno : só chama e trata as exceções
    ServicoAluno ..> AlunoDAO : recebe pelo construtor
    AlunoDAO <|.. AlunoDAOMemoria
```

A validação fica só no `validar` do `ServicoAluno` e ele conhece a interface `AlunoDAO` e não a `AlunoDAOMemoria`. Logo para trocar o armazenamento basta eu criar outra implementação e passar ela pelo construtor no `Main`.

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Acesso aos dados pela interface `AlunoDAO`, recebida pelo construtor do `ServicoAluno` | o serviço não fica preso à lista em memória, então trocar o armazenamento não altera a regra de negócio | [ADR 0001](docs/adr/0001-acesso-a-dados-pela-interface-aluno-dao.md) |
| Regra de validação só no `validar(Aluno)` do `ServicoAluno` | antes a regra da média estava no serviço e na tela com limites diferentes, logo o mesmo aluno era aceito ou recusado dependendo de por onde entrava | [ADR 0002](docs/adr/0002-validacao-somente-no-servico-aluno.md) |
| `listarTodos` devolve uma cópia da lista interna | a tela conseguia inserir aluno direto na lista do DAO sem passar pelo serviço | `atividade.md`, etapa 3 |
| `remover` e `atualizar` lançam exceção quando a matrícula não existe | o usuário recebia confirmação de uma operação que não aconteceu | `atividade.md`, etapas 1 e 3 |
| `inserir` recusa matrícula repetida | a matrícula é a chave de todas as operações, então duas iguais deixariam a busca ambígua | `atividade.md`, etapa 1 |

## 5. O que ainda não está pronto?

- Não tem persistência real. A `AlunoDAOMemoria` guarda tudo em um `ArrayList`, logo os alunos somem quando o programa termina(um banco entraria sem alterar o serviço, pois é isso que o ADR 0001 sustenta).
- O `validar` não confere a matrícula, então uma matrícula vazia ou só com espaços é aceita no cadastro.
- A média `NaN` passa na validação, visto que ela não é menor que 0 nem maior que 10(está registrado no ADR 0002).
- A regra só vale passando pelo `ServicoAluno`; ou seja, quem usar a `AlunoDAOMemoria` direto consegue guardar um aluno com nome vazio ou média inválida.
- O construtor do `ServicoAluno` não recusa um DAO nulo, e o erro só aparece na primeira operação.

## 6. Sobre os seis avisos do Javadoc

Quando eu rodo o `javadoc` aparecem seis avisos de `no comment`:

- construtor do `Aluno` (só copia os parâmetros para os atributos)
- `getNome`, `getMatricula` e `getMedia` do `Aluno` (só devolvem o valor)
- classe `Main` e o método `main` (é a demonstração que roda tudo em sequência)
