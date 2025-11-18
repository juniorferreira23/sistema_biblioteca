# 📚 Biblioteca Cidadã: Gestão de Empréstimos

Este projeto implementa um sistema básico de gestão de empréstimos para a Biblioteca Cidadã, focado na demonstração dos pilares da Orientação a Objetos (OO) em Java (SE).

## 0. Equipe
- Elizeu Leoncio Ferreira Junior - 01576238.
- Matheus de Oliveira Lins Mendes Simes - 01618966.

## 1. Organização do Código

O projeto está organizado na seguinte estrutura de pacotes de primeiro nível:

| Pacote | Responsabilidade | Pilares de OO |
| :--- | :--- | :--- |
| `modelo` | Contém as entidades de domínio (Usuário, Recurso, Emprestimo) e define a hierarquia (`Recurso` abstrata). | **Herança, Abstração, Encapsulamento, Composição, Agregação** |
| `excecoes` | Contém classes de exceção customizadas (ex: `EmprestimoException`). | **Encapsulamento** (lançamento controlado) |
| `repositorio` | Simula a camada de persistência em memória (usando `List`s). | **Agregação** |
| `servico` | Contém a lógica de negócios central (`Biblioteca`), orquestrando operações complexas (empréstimo, cálculo de multa). | **Polimorfismo, Encapsulamento** |
| `ui` | Contém a interface de linha de comando (`BibliotecaCLI`) para interação com o usuário. | - |
| `teste` | Contém os testes unitários (`BibliotecaTest`) utilizando JUnit 5. | - |
| `simulacao` | Contém o script de demonstração (`SimulacaoCLI`) dos Casos de Uso. | - |

## 2. Pilares de OO Implementados e Decisões de Design

O projeto cumpre todos os requisitos de OO, como detalhado abaixo:

| Pilar de OO | Onde e Como Foi Implementado | Decisão de Projeto |
| :--- | :--- | :--- |
| **Abstração** | **Classe Abstrata:** `Recurso` (define o contrato `calcularMulta()`). **Interface:** `Emprestavel` (define o contrato `emprestar`/`devolver`). | Separa o que é comum a todos os itens do acervo (Recurso) do que é específico para a operação de empréstimo (Emprestavel). |
| **Herança** | `Livro`, `Revista`, `MidiaDigital` herdam de `Recurso`. `Aluno`, `Servidor`, `Visitante` herdam de `Usuario`. | Reutiliza a estrutura de dados básica (ID, Título, Nome) e permite a diferenciação de regras. |
| **Polimorfismo** | 1. O método `calcularMulta()` é implementado de forma diferente em cada subclasse de `Recurso`. 2. O método `prazoDiasPadrao()` é implementado em cada subclasse de `Usuario`. | Permite que o serviço chame o mesmo método (`calcularMulta()`) em objetos diferentes, e o cálculo correto (com regras específicas de carência, taxa, etc.) é executado em tempo de execução. |
| **Encapsulamento** | Todos os atributos são `private`. Acesso e modificação via *getters* e *setters* com validações (ex: ID não nulo, Título não vazio). | Garante que o estado interno dos objetos (ex: `disponivel` do Livro) seja alterado apenas por métodos controlados (`emprestar`/`devolver`). |
| **Agregação** | A classe `Emprestimo` referencia `Recurso` e `Usuario`. A classe `Biblioteca` mantém coleções (`List`s) de `Recurso` e `Usuario` via `BibliotecaRepositorio`. | **Justificativa:** `Recurso` (Livro) e `Usuario` têm significado e ciclo de vida **independentes** do `Emprestimo` ou da `Biblioteca`. Se o empréstimo for removido, o Livro e o Usuário continuam existindo no sistema. |
| **Composição** | A classe `Livro` contém uma lista de objetos `Capitulo`. | **Justificativa:** Um `Capítulo` é uma parte-todo que **depende** da existência do `Livro`. Ele não tem significado conceitual se for dissociado do seu Livro. |

## 3. Como Compilar e Executar (CLI)

Assumindo que você está usando um ambiente com o JDK instalado e que sua estrutura de diretórios foi ajustada para os pacotes de primeiro nível (ex: `src/modelo`, `src/servico`), use os seguintes comandos no terminal:

O projeto oferece três pontos de entrada principais para rodar o sistema, testes e a simulação de casos de uso.

| Objetivo | Classe Principal       | Comando de Execução | Descrição |
| :--- |:-----------------------| :--- | :--- |
| **Interface Interativa (CLI)** | `BibliotecaCLI`        | `java -cp out ui.BibliotecaCLI` | Executa o **Menu Principal Interativo**, permitindo que você realize cadastros, empréstimos, devoluções e relatórios através de inputs do terminal. |
| **Simulação Rápida** | `SimulacaoCLI`         | `java -cp out simulacao.SimulacaoCLI` | Executa um **Script de Demonstração** sequencial. É o modo mais rápido para verificar a criação de todas as entidades, o fluxo de empréstimo e os resultados do Polimorfismo (cálculo de multa). |
| **Testes Unitários (JUnit)** | `tests.BibliotecaTest` | `mvn test` ou `gradle test` | Roda todos os **Testes JUnit 5** para verificar se a lógica de negócios, o Polimorfismo (regras de multa e prazo) e o tratamento de Exceções estão funcionando corretamente. |

***

### ⚙️ Instrução de Compilação

Lembre-se de que a compilação de todos os arquivos é necessária antes de qualquer execução:

```bash
# Compila todas as classes fonte (*.java) para o diretório de saída 'out'
javac -d out src/**/*.java 
# Ou, se o comando acima falhar:
# javac -d out src/modelo/*.java src/servico/*.java src/repositorio/*.java src/excecoes/*.java src/ui/*.java src/simulacao/*.java src/teste/*.java

### A. Compilação

Compile todos os arquivos Java, colocando a saída no diretório `out/`:

```bash
javac -d out src/**/*.java