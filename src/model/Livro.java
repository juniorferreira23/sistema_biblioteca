package model;

import exceptions.EmprestimoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa um Livro, que é um Recurso.
 * Implementa Composição com a classe Capitulo e Polimorfismo para multa.
 */
public class Livro extends Recurso implements Emprestavel {
    private String isbn;
    private final List<Capitulo> capitulos = new ArrayList<>();
    private Emprestimo emprestimoAtual; // Para controle interno

    public Livro(String id, String titulo, int anoPublicacao, String isbn) {
        super(id, titulo, anoPublicacao);
        this.isbn = isbn;
    }

    // Encapsulamento
    public String getIsbn() { return isbn; }
    // ... setters

    // Composição: Métodos para gerenciar Capítulos
    public void adicionarCapitulo(Capitulo capitulo) {
        if (capitulo == null) return;
        this.capitulos.add(capitulo);
    }

    // Retorna uma view imutável (Encapsulamento)
    public List<Capitulo> getCapitulos() {
        return Collections.unmodifiableList(capitulos);
    }

    // Polimorfismo: Regra de multa específica
    @Override
    public double calcularMulta(long diasAtraso) {
        if (diasAtraso <= 0) return 0.0;
        // Ex.: Livro multa por dia inteiro: R$ 0.50 por dia
        return diasAtraso * 0.50;
    }

    // Implementação da Interface Emprestavel
    @Override
    public boolean emprestar(Usuario u) {
        if (!isDisponivel()) {
            // Requisito: Cobrir exceções (lançar exceção customizada)
            throw new EmprestimoException("O Livro já está emprestado.");
        }
        setDisponivel(false);
        // Cria um novo Emprestimo para rastrear
        this.emprestimoAtual = new Emprestimo(this, u, LocalDate.now());
        return true;
    }

    @Override
    public void devolver() {
        setDisponivel(true);
        // Fecha o empréstimo (EmprestimoService lidará com o histórico)
        if (this.emprestimoAtual != null) {
            this.emprestimoAtual.setDataDevolucao(LocalDate.now());
            this.emprestimoAtual = null; // O Livro não tem mais um empréstimo ativo
        }
    }

    @Override
    public LocalDate getDataPrevistaDevolucao() {
        // Pega o prazo padrão do usuário
        int prazo = emprestimoAtual != null ? emprestimoAtual.getUsuario().prazoDiasPadrao() : 7;
        return LocalDate.now().plusDays(prazo);
    }

    @Override
    public String toString() {
        return super.toString() + " | ISBN: " + isbn + " | Capítulos: " + capitulos.size();
    }
}
