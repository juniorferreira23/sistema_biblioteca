import exceptions.EmprestimoException;
import model.*;
import repository.BibliotecaRepositorio;
import service.Biblioteca;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.List;

/**
 * Interface de Linha de Comando (CLI) para a Biblioteca Cidadã.
 * Gerencia a interação do usuário com o sistema.
 */
public class BibliotecaCLI {
    private final Biblioteca biblioteca;
    private final Scanner scanner;

    public BibliotecaCLI(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.scanner = new Scanner(System.in);
    }

    // --- MÉTODOS DE CONTROLE ---

    public void iniciar() {
        System.out.println("=================================================");
        System.out.println("  📚 BEM-VINDO(A) À BIBLIOTECA CIDADÃ - GESTÃO  ");
        System.out.println("=================================================");
        int opcao = -1;
        while (opcao != 0) {
            exibirMenuPrincipal();
            try {
                System.out.print("Escolha uma opção: ");
                opcao = scanner.nextInt();
                scanner.nextLine(); // Consumir a nova linha

                switch (opcao) {
                    case 1: cadastrarUsuario(); break;
                    case 2: cadastrarRecurso(); break;
                    case 3: registrarEmprestimo(); break;
                    case 4: registrarDevolucao(); break;
                    case 5: exibirRelatorios(); break;
                    case 0: System.out.println("Saindo do sistema. Até logo!"); break;
                    default: System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Entrada inválida. Digite um número.");
                scanner.nextLine(); // Limpa o buffer
                opcao = -1;
            } catch (Exception e) {
                System.err.println("ERRO: " + e.getMessage());
            }
            System.out.println("-------------------------------------------------");
        }
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n## Menu Principal ##");
        System.out.println("1. Cadastro de Usuários");
        System.out.println("2. Cadastro de Recursos (Livro/Revista/Mídia)");
        System.out.println("3. Registrar Empréstimo");
        System.out.println("4. Registrar Devolução");
        System.out.println("5. Relatórios");
        System.out.println("0. Sair");
    }

    // --- MÉTODOS DE CADASTRO (CRUD) ---

    private void cadastrarUsuario() {
        System.out.println("\n--- Cadastro de Usuário ---");
        System.out.print("ID do Usuário: ");
        String id = scanner.nextLine();
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Documento (CPF/Matrícula): ");
        String documento = scanner.nextLine();

        System.out.println("Tipo (1-Aluno, 2-Servidor, 3-Visitante): ");
        try {
            int tipo = scanner.nextInt();
            scanner.nextLine();

            Usuario novoUsuario;
            switch (tipo) {
                case 1: novoUsuario = new Aluno(id, nome, documento); break;
                case 2: novoUsuario = new Servidor(id, nome, documento); break;
                case 3: novoUsuario = new Visitante(id, nome, documento); break;
                default: throw new IllegalArgumentException("Tipo de usuário inválido.");
            }

            biblioteca.cadastrarUsuario(novoUsuario);
            System.out.println("✅ Usuário " + nome + " cadastrado como " + novoUsuario.getClass().getSimpleName());
        } catch (InputMismatchException | IllegalArgumentException e) {
            System.err.println("Falha no cadastro: " + e.getMessage());
            scanner.nextLine();
        }
    }

    private void cadastrarRecurso() {
        System.out.println("\n--- Cadastro de Recurso ---");
        System.out.println("Tipo (1-Livro, 2-Revista, 3-MidiaDigital): ");
        try {
            int tipo = scanner.nextInt();
            scanner.nextLine();

            System.out.print("ID do Recurso: ");
            String id = scanner.nextLine();
            System.out.print("Título: ");
            String titulo = scanner.nextLine();
            System.out.print("Ano de Publicação: ");
            int ano = scanner.nextInt();
            scanner.nextLine();

            Recurso novoRecurso;
            switch (tipo) {
                case 1:
                    novoRecurso = cadastrarLivro(id, titulo, ano);
                    break;
                case 2:
                    System.out.print("Edição: "); int edicao = scanner.nextInt(); scanner.nextLine();
                    System.out.print("Periodicidade: "); String periodicidade = scanner.nextLine();
                    novoRecurso = new Revista(id, titulo, ano, edicao, periodicidade);
                    break;
                case 3:
                    System.out.print("Tamanho (MB): "); long tamanho = scanner.nextLong(); scanner.nextLine();
                    System.out.print("Tipo de Arquivo: "); String tipoArq = scanner.nextLine();
                    novoRecurso = new MidiaDigital(id, titulo, ano, tamanho, tipoArq);
                    break;
                default:
                    throw new IllegalArgumentException("Tipo de recurso inválido.");
            }
            biblioteca.cadastrarRecurso(novoRecurso);
            System.out.println("✅ Recurso " + novoRecurso.getDescricao() + " cadastrado!");
        } catch (InputMismatchException | IllegalArgumentException e) {
            System.err.println("Falha no cadastro: " + e.getMessage());
            scanner.nextLine();
        }
    }

    // Método auxiliar para Composição (Livro compõe Capítulos)
    private Livro cadastrarLivro(String id, String titulo, int ano) {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        Livro livro = new Livro(id, titulo, ano, isbn);

        // Cadastro de Capítulos (Composição)
        System.out.print("Deseja adicionar capítulos? (s/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
            int numCapitulos = 0;
            try {
                System.out.print("Quantos capítulos deseja adicionar? ");
                numCapitulos = scanner.nextInt();
                scanner.nextLine();

                for (int i = 1; i <= numCapitulos; i++) {
                    System.out.print("Título do Capítulo " + i + ": ");
                    String capTitulo = scanner.nextLine();
                    System.out.print("Páginas do Capítulo " + i + ": ");
                    int paginas = scanner.nextInt();
                    scanner.nextLine();
                    livro.adicionarCapitulo(new Capitulo(i, capTitulo, paginas));
                }
                System.out.println("Capítulos adicionados ao Livro.");
            } catch (InputMismatchException e) {
                System.err.println("Input inválido para número. Cadastro de capítulos interrompido.");
                scanner.nextLine();
            }
        }
        return livro;
    }

    // --- MÉTODOS DE OPERAÇÃO ---

    private void registrarEmprestimo() {
        System.out.println("\n--- Registrar Empréstimo ---");
        System.out.print("ID do Usuário: ");
        String usuarioId = scanner.nextLine();
        System.out.print("ID do Recurso: ");
        String recursoId = scanner.nextLine();

        try {
            Emprestimo emprestimo = biblioteca.registrarEmprestimo(recursoId, usuarioId);
            System.out.println("✅ Empréstimo registrado com sucesso!");
            System.out.printf("   - Recurso: %s\n", emprestimo.getRecurso().getTitulo());
            System.out.printf("   - Usuário: %s\n", emprestimo.getUsuario().getNome());
            System.out.printf("   - Devolução Prevista: %s (Prazo: %d dias)\n",
                    emprestimo.getDataPrevistaDevolucao(), emprestimo.getUsuario().prazoDiasPadrao());
        } catch (EmprestimoException | IllegalArgumentException e) {
            System.err.println("Falha no empréstimo: " + e.getMessage());
        }
    }

    private void registrarDevolucao() {
        System.out.println("\n--- Registrar Devolução ---");
        System.out.print("ID do Recurso a ser devolvido: ");
        String recursoId = scanner.nextLine();

        try {
            double multa = biblioteca.registrarDevolucao(recursoId);
            System.out.println("✅ Devolução registrada com sucesso!");
            if (multa > 0) {
                System.out.printf("** ATENÇÃO: Multa por Atraso: R$ %.2f **\n", multa);
            } else {
                System.out.println("Sem multa por atraso.");
            }
        } catch (EmprestimoException | IllegalArgumentException e) {
            System.err.println("Falha na devolução: " + e.getMessage());
        }
    }

    // --- MÉTODOS DE RELATÓRIO ---

    private void exibirRelatorios() {
        System.out.println("\n--- Relatórios ---");
        System.out.println("1. Itens Disponíveis/Emprestados");
        System.out.println("2. Empréstimos em Atraso");
        System.out.println("3. Histórico por Usuário");
        System.out.print("Escolha o relatório: ");

        try {
            int relatorioOpcao = scanner.nextInt();
            scanner.nextLine();

            switch (relatorioOpcao) {
                case 1: relatorioDisponibilidade(); break;
                case 2: relatorioAtrasos(); break;
                case 3: relatorioHistoricoUsuario(); break;
                default: System.out.println("Opção de relatório inválida.");
            }
        } catch (InputMismatchException e) {
            System.err.println("Entrada inválida. Digite um número.");
            scanner.nextLine();
        }
    }

    private void relatorioDisponibilidade() {
        System.out.println("\n## Relatório de Acervo ##");

        // Chamada CORRIGIDA: Usa o novo método de serviço
        List<Recurso> acervo = biblioteca.listarAcervoCompleto();

        System.out.println("-------------------------------------------------");
        if (acervo.isEmpty()) {
            System.out.println("O acervo está vazio.");
            return;
        }

        acervo.forEach(r -> {
            String status = r.isDisponivel() ? "DISPONÍVEL" : "EMPRESTADO";
            System.out.printf("ID: %s | Tipo: %s | Título: %s | Status: %s\n",
                    r.getId(), r.getClass().getSimpleName(), r.getTitulo(), status);

            // Exibir Capítulos para Livro (Cumprindo Caso de Uso Mínimo 7)
            if (r instanceof Livro) {
                Livro livro = (Livro) r;
                if (!livro.getCapitulos().isEmpty()) {
                    System.out.println("    - Capítulos: " + livro.getCapitulos().size() + " | Exemplo: " + livro.getCapitulos().get(0));
                }
            }
        });
        System.out.println("-------------------------------------------------");
    }

    private void relatorioAtrasos() {
        System.out.println("\n## Relatório de Empréstimos em Atraso ##");
        List<Emprestimo> atrasos = biblioteca.listarEmprestimosEmAtraso();
        if (atrasos.isEmpty()) {
            System.out.println("Nenhum empréstimo em atraso no momento.");
            return;
        }
        atrasos.forEach(e -> {
            // Recalcula multa para exibição do status atual (a multa é calculada no getter)
            double multa = e.calcularMulta();
            System.out.printf("Usuário: %s | Recurso: %s | Prevista: %s | Multa Est.: R$ %.2f\n",
                    e.getUsuario().getNome(), e.getRecurso().getTitulo(), e.getDataPrevistaDevolucao(), multa);
        });
    }

    private void relatorioHistoricoUsuario() {
        System.out.print("Informe o ID do Usuário para histórico: ");
        String usuarioId = scanner.nextLine();

        List<Emprestimo> historico = biblioteca.listarHistoricoPorUsuario(usuarioId);

        if (historico.isEmpty()) {
            System.out.println("Nenhum histórico encontrado para o usuário " + usuarioId);
            return;
        }

        System.out.println("\n## Histórico de Empréstimos para " + historico.get(0).getUsuario().getNome() + " ##");
        historico.forEach(e -> {
            String devolucao = e.getDataDevolucao() != null ? e.getDataDevolucao().toString() : "PENDENTE";
            System.out.printf("[%s] Recurso: %s | Devolução Efetiva: %s | Status: %s\n",
                    e.getDataEmprestimo(), e.getRecurso().getTitulo(), devolucao, e.getStatus());
        });
    }

    // --- MAIN (Ponto de Entrada) ---

    public static void main(String[] args) {
        // Inicialização
        BibliotecaRepositorio repo = new BibliotecaRepositorio();
        Biblioteca bibliotecaService = new Biblioteca(repo);

        // 📚 Configuração Inicial (Para facilitar testes e cumprir requisitos mínimos)
        repo.adicionarUsuario(new Aluno("A001", "Alice Aluno", "111")); // Prazo 10 dias
        repo.adicionarUsuario(new Servidor("S001", "Samuel Servidor", "222")); // Prazo 14 dias
        repo.adicionarUsuario(new Visitante("V001", "Vicente Visitante", "333")); // Prazo 5 dias

        Livro livro = new Livro("L001", "Arquitetura Limpa", 2017, "978-8550804616");
        livro.adicionarCapitulo(new Capitulo(1, "O que é Design Limpo", 25));
        repo.adicionarRecurso(livro);
        repo.adicionarRecurso(new Revista("R001", "Revista Java Magazine", 2024, 150, "Trimestral"));
        repo.adicionarRecurso(new MidiaDigital("M001", "E-book POO Avançado", 2023, 20, "PDF"));

        System.out.println("✅ Dados de demonstração carregados (3 Usuários, 3 Recursos).");

        // Inicia a interface interativa
        BibliotecaCLI cli = new BibliotecaCLI(bibliotecaService);
        cli.iniciar();
    }
}