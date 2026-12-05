# 💰 Finanças Pessoais

Trabalho final da disciplina de **Programação I**: um sistema desktop em **Java (Swing)** para controlar receitas e despesas, aplicando os conceitos de Programação Orientada a Objetos.

## 🎯 Objetivo

Permitir que o usuário registre as entradas e saídas de dinheiro, organize os lançamentos por categoria e acompanhe o saldo de forma simples.

## ✨ Funcionalidades

- **Lançamentos (CRUD):** cadastrar, consultar, alterar e excluir receitas e despesas.
- **Categorias (CRUD):** cadastrar, consultar, alterar e excluir categorias (ex.: Salário, Alimentação, Moradia).
- **Filtro** da tabela por tipo: Todos, Receitas ou Despesas.
- **Resumo** com total de receitas, total de despesas e saldo (verde quando positivo, vermelho quando negativo).
- **Validações:** campos obrigatórios, valor maior que zero, data no formato `dd/mm/aaaa`, categoria com nome repetido.
- **Regra de negócio:** uma categoria usada em algum lançamento não pode ser excluída.
- **Confirmações** antes de excluir registros e ao fechar o sistema.
- Dados de exemplo carregados ao abrir o programa.

## 🧩 Conceitos de POO aplicados

| Conceito | Onde aparece |
|---|---|
| Classes e objetos | `Categoria`, `Receita`, `Despesa`, `GerenciadorFinancas` e as telas |
| Encapsulamento | Atributos `private` com getters e setters; os setters validam os dados |
| Herança | `Receita` e `Despesa` herdam de `Lancamento` |
| Polimorfismo | `calcularImpacto()` e `getTipo()`: a receita soma e a despesa subtrai do saldo. O método `calcularSaldo()` percorre a lista sem precisar saber o tipo de cada item |
| Classe abstrata | `Lancamento` (não existe lançamento “genérico”) |
| Interfaces | `Entidade` (todo registro tem id) e `Repositorio<T>` (operações de CRUD) |
| Coleções | `ArrayList` dentro de `RepositorioMemoria<T>`, que é genérico e serve para as duas entidades |
| Tratamento de exceções | `ValidacaoException` (exceção própria), `NumberFormatException` no valor e `DateTimeParseException` na data |
| Interação com o usuário | `JOptionPane` para mensagens, avisos, confirmações e entrada de dados |

## 📁 Estrutura do projeto

```
src/main/java/financas/
├── Main.java                      → inicia a aplicação
├── modelo/
│   ├── Entidade.java              → interface (id)
│   ├── Lancamento.java            → classe abstrata
│   ├── Receita.java               → subclasse de Lancamento
│   ├── Despesa.java               → subclasse de Lancamento
│   └── Categoria.java
├── repositorio/
│   ├── Repositorio.java           → interface genérica de CRUD
│   └── RepositorioMemoria.java    → implementação com ArrayList
├── servico/
│   └── GerenciadorFinancas.java   → regras de negócio e cálculo do saldo
├── excecao/
│   └── ValidacaoException.java    → exceção personalizada
└── visao/
    ├── TelaPrincipal.java         → janela com as abas
    ├── PainelLancamentos.java     → aba de lançamentos + resumo
    ├── PainelCategorias.java      → aba de categorias
    └── FormLancamento.java        → formulário de cadastro/alteração
```

## ▶️ Como executar

**Requisito:** Java 8 ou superior (JDK).

### Pela IDE
- **IntelliJ IDEA:** *File → Open* e selecione a pasta do projeto (ele reconhece o `pom.xml`). Depois rode a classe `financas.Main`.
- **NetBeans:** *File → Open Project* e selecione a pasta. Depois clique em *Run*.
- **Eclipse:** *File → Import → Maven → Existing Maven Projects*. Depois rode `Main.java` como *Java Application*.

### Pelo terminal (sem Maven)
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out financas.Main
```
No Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out financas.Main
```

### Pelo terminal (com Maven)
```bash
mvn package
java -jar target/financas-pessoais-1.0.jar
```

## 💾 Armazenamento

Os dados ficam **em memória** (em listas `ArrayList`). Por isso eles são perdidos ao fechar o programa. Não é usado banco de dados.
