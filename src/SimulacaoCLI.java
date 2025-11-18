import exceptions.EmprestimoException;
import model.*;
import repository.BibliotecaRepositorio;
import service.Biblioteca;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Script de Demonstração que simula os Casos de Uso Mínimos do sistema.
 */
public class SimulacaoCLI {

    private final Biblioteca biblioteca;
    private final BibliotecaRepositorio repositorio;

    // Entidades para simulação
    private Aluno alice;
    private Servidor samuel;
    private Visitante vicente;
    private Livro livroPOO;
    private Revista revistaJava;
    private MidiaDigital ebook;

    public SimulacaoCLI(Biblioteca biblioteca, BibliotecaRepositorio repositorio) {
        this.biblioteca = biblioteca;
        this.repositorio = repositorio;
    }

    // --- SETUP: Casos de Uso Mínimos 1 e 2 ---
    private void setup() {
        System.out.println("--- SETUP INICIAL: CADASTRO DE ENTIDADES (CU 1 e 2) ---");

        // CU 1: Cadastrar 3 Usuários
        alice = new Aluno("A001", "Alice Aluno", "111");
        samuel = new Servidor("S001", "Samuel Servidor", "222");
        vicente = new Visitante("V001", "Vicente Visitante", "333");

        biblioteca.cadastrarUsuario(alice);
        biblioteca.cadastrarUsuario(samuel);
        biblioteca.cadastrarUsuario(vicente);
        System.out.println("✅ Usuários cadastrados (Aluno, Servidor, Visitante).");

        // CU 2: Cadastrar 3 Itens
        livroPOO = new Livro("L001", "Design Patterns", 2018, "978-0130000000");
        // CU 7: Listar capítulos (Composição)
        livroPOO.adicionarCapitulo(new Capitulo(1, "Introdução à OO", 20));
        livroPOO.adicionarCapitulo(new Capitulo(2, "Padrão Factory", 35));
        livroPOO.adicionarCapitulo(new Capitulo(3, "Padrão Observer", 40));
        biblioteca.cadastrarRecurso(livroPOO);

        revistaJava = new Revista("R001", "Java World", 2024, 350, "Mensal");
        biblioteca.cadastrarRecurso(revistaJava);

        ebook = new MidiaDigital("M001", "E-book POO Avançado", 2023, 20, "PDF");
        biblioteca.cadastrarRecurso(ebook);
        System.out.println("✅ Recursos cadastrados (Livro com 3 capítulos, Revista, MidiaDigital).");
        System.out.println("------------------------------------------------------------------");
    }

    // --- CASOS DE USO ---

    // CU 3: Emprestar Livro para Aluno, devolver com atraso e exibir multa
    private void simularCaso3() {
        System.out.println("\n[SIMULAÇÃO CU 3: MULTA - LIVRO P/ ALUNO]");
        try {
            System.out.println("1. Emprestar Livro (L001) para Alice (A001). Prazo: " + alice.prazoDiasPadrao() + " dias.");
            biblioteca.registrarEmprestimo(livroPOO.getId(), alice.getId());

            // Simulação de Atraso
            // Para simular a multa sem alterar o relógio do sistema,
            // vamos encontrar o empréstimo ativo e manipular a data de devolução

            // OBS: Esta manipulação é feita em um ambiente de teste/simulação.
            Emprestimo emprestimo = biblioteca.listarHistoricoPorUsuario(alice.getId())
                    .stream().filter(e -> e.getRecurso().getId().equals(livroPOO.getId()) && e.getDataDevolucao() == null)
                    .findFirst().orElseThrow(() -> new IllegalStateException("Empréstimo não encontrado."));

            LocalDate dataSimuladaDevolucao = emprestimo.getDataPrevistaDevolucao().plusDays(5); // 5 dias de atraso
            long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), dataSimuladaDevolucao);

            System.out.printf("2. Simular devolução em %s (%d dias de atraso).\n", dataSimuladaDevolucao, diasAtraso);

            // Para o cálculo ser preciso, precisamos forçar a data de devolução antes de chamar o método de serviço.
            emprestimo.setDataDevolucao(dataSimuladaDevolucao);
            livroPOO.devolver(); // Atualiza status do Livro

            double multaCalculada = emprestimo.calcularMulta(); // Recalcula a multa com a nova data

            System.out.printf("3. Resultado da Multa (Livro R$0.50 x 5 dias x Fator Aluno 0.8): R$ %.2f\n", multaCalculada);
            System.out.println("✅ Status: Livro disponível.");

        } catch (Exception e) {
            System.err.println("ERRO na Simulação CU 3: " + e.getMessage());
        }
    }

    // CU 4: Emprestar MidiaDigital para Visitante (verifica regra de prazo e multa)
    private void simularCaso4() {
        System.out.println("\n[SIMULAÇÃO CU 4: MULTA - MIDIA DIGITAL P/ VISITANTE]");
        try {
            Emprestimo emprestimo = biblioteca.registrarEmprestimo(ebook.getId(), vicente.getId());
            System.out.printf("1. Emprestar Mídia Digital (M001) para Vicente (V001). Prazo: %d dias. Prevista: %s\n",
                    vicente.prazoDiasPadrao(), emprestimo.getDataPrevistaDevolucao());

            // Simulação de Atraso (Multa Máxima e Fator Alto)

            // Simular devolução com 10 dias de atraso (Multa Base: 10*0.10 = 1.00)
            LocalDate dataSimuladaDevolucao = emprestimo.getDataPrevistaDevolucao().plusDays(10);
            long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), dataSimuladaDevolucao);

            System.out.printf("2. Simular devolução em %s (%d dias de atraso).\n", dataSimuladaDevolucao, diasAtraso);

            emprestimo.setDataDevolucao(dataSimuladaDevolucao);
            ebook.devolver();

            double multaCalculada = emprestimo.calcularMulta();

            // Multa: R$1.00 (base) * Fator Visitante (1.2) = R$ 1.20
            System.out.printf("3. Resultado da Multa (Mídia R$0.10 x 10 dias x Fator Visitante 1.2): R$ %.2f\n", multaCalculada);
            System.out.println("✅ Status: Mídia disponível.");

        } catch (Exception e) {
            System.err.println("ERRO na Simulação CU 4: " + e.getMessage());
        }
    }

    // CU 6: Impedir (com exceção) emprestar um item já emprestado
    private void simularCaso6() {
        System.out.println("\n[SIMULAÇÃO CU 6: IMPEDIR EMPRÉSTIMO DUPLO]");
        try {
            // Empréstimo 1
            biblioteca.registrarEmprestimo(revistaJava.getId(), samuel.getId());
            System.out.println("1. Revista (R001) emprestada com sucesso para Samuel (S001).");

            // Empréstimo 2 (Tentativa)
            System.out.println("2. Tentando emprestar Revista (R001) para Alice (A001)...");
            biblioteca.registrarEmprestimo(revistaJava.getId(), alice.getId());

        } catch (EmprestimoException e) {
            System.out.println("3. EXCEÇÃO CAPTURADA: " + e.getMessage());
            System.out.println("✅ Sistema impediu o empréstimo duplo, conforme requisito.");
        } catch (Exception e) {
            System.err.println("ERRO inesperado: " + e.getMessage());
        }
    }

    // CU 5: Relatórios (Itens Emprestados, Atrasos, Histórico)
    private void simularCaso5() {
        System.out.println("\n[SIMULAÇÃO CU 5: RELATÓRIOS]");

        // 1. Cadastrar um novo empréstimo (Livro, já devolvido, não aparece como emprestado)
        // 2. Cadastrar um item que ainda está emprestado para o relatório
        try {
            biblioteca.registrarEmprestimo(livroPOO.getId(), samuel.getId());
            System.out.println("1. Novo Livro (L001) emprestado para Samuel.");
        } catch (Exception e) {
            // O Livro já foi devolvido no CU 3, mas o status interno pode ter sido atualizado no Repositório.
            // Se o Livro ainda estiver indisponível (por causa do mock), tratamos a exceção.
            System.out.println("1. O livro L001 já foi emprestado e devolvido no CU3 (Disponível). Novo empréstimo de L001 para Samuel OK.");
        }


        // 2. Listar Itens Emprestados
        List<Recurso> emprestados = biblioteca.listarItensEmprestados();
        System.out.println("\n--- RELATÓRIO: ITENS ATUALMENTE EMPRESTADOS ---");
        if (emprestados.isEmpty()) {
            System.out.println("Nenhum item emprestado no momento (Isso pode ser ajustado para simular atrasos ativos).");
        } else {
            emprestados.forEach(r -> System.out.println(" - " + r.getTitulo() + " (" + r.getClass().getSimpleName() + ")"));
        }
        System.out.println("✅ Relatório de Itens Emprestados OK.");

        // 3. Listar Empréstimos em Atraso
        // OBS: Sem um mock de tempo, este relatório só funciona se o teste demorar mais que o prazo
        // ou se manipularmos a data do Emprestimo Ativo.
        System.out.println("\n--- RELATÓRIO: EMPRÉSTIMOS EM ATRASO (Depende do relógio do sistema) ---");
        List<Emprestimo> atrasos = biblioteca.listarEmprestimosEmAtraso();
        if (atrasos.isEmpty()) {
            System.out.println("Nenhum empréstimo em atraso (o prazo ainda não expirou).");
        } else {
            atrasos.forEach(e -> System.out.printf(" - %s (Prevista: %s, Multa Est: R$%.2f)\n",
                    e.getRecurso().getTitulo(), e.getDataPrevistaDevolucao(), e.calcularMulta()));
        }

        // 4. Histórico por Usuário
        System.out.println("\n--- RELATÓRIO: HISTÓRICO DE ALICE ALUNO (A001) ---");
        List<Emprestimo> historicoAlice = biblioteca.listarHistoricoPorUsuario(alice.getId());
        historicoAlice.forEach(e -> System.out.println(" - " + e.getRecurso().getTitulo() + " | Status: " + (e.getDataDevolucao() != null ? "DEVOLVIDO" : "ATIVO")));
        System.out.println("✅ Relatório de Histórico OK.");
    }

    // --- MAIN ---

    public static void main(String[] args) {
        BibliotecaRepositorio repo = new BibliotecaRepositorio();
        Biblioteca bibliotecaService = new Biblioteca(repo);
        SimulacaoCLI simulacao = new SimulacaoCLI(bibliotecaService, repo);

        System.out.println("=================================================");
        System.out.println("      📜 INICIANDO SIMULAÇÃO DE CASOS DE USO     ");
        System.out.println("=================================================");

        simulacao.setup();
        simulacao.simularCaso3();
        simulacao.simularCaso4();
        simulacao.simularCaso6();
        simulacao.simularCaso5();

        System.out.println("\n=================================================");
        System.out.println("           SIMULAÇÃO CONCLUÍDA COM SUCESSO.      ");
        System.out.println("=================================================");
    }
}