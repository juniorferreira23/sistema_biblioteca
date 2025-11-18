package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe base abstrata para todos os itens do acervo (Livro, Revista, MidiaDigital).
 * Implementa Abstração e define o cálculo polimórfico de multa.
 */
public abstract class Recurso {
    private final String id;
    private String titulo;
    private int anoPublicacao;
    private boolean disponivel;

    // Construtor, Getters e Setters
    public Recurso(String id, String titulo, int anoPublicacao) {
        if (titulo == null || titulo.trim().isEmpty() || anoPublicacao <= 0) {
            throw new IllegalArgumentException("Título e Ano de Publicação são obrigatórios.");
        }
        this.id = Objects.requireNonNull(id, "ID do Recurso não pode ser nulo.");
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
        this.disponivel = true; // Por padrão, o recurso é disponível ao ser cadastrado
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public int getAnoPublicacao() { return anoPublicacao; }
    public boolean isDisponivel() { return disponivel; }

    // Encapsulamento com validação interna
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título não pode ser vazio.");
        }
        this.titulo = titulo;
    }

    public void setAnoPublicacao(int anoPublicacao) {
        if (anoPublicacao <= 0) {
            throw new IllegalArgumentException("Ano de Publicação deve ser positivo.");
        }
        this.anoPublicacao = anoPublicacao;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    /**
     * Método abstrato para cálculo polimórfico de multa.
     * @param diasAtraso Número de dias de atraso.
     * @return O valor da multa em R$.
     */
    public abstract double calcularMulta(long diasAtraso);

    /**
     * Método concreto para descrição comum.
     * @return Descrição básica do recurso.
     */
    public String getDescricao() {
        return String.format("%s (ID: %s, Ano: %d)", titulo, id, anoPublicacao);
    }

    @Override
    public String toString() {
        return getDescricao() + " - Disponível: " + (disponivel ? "Sim" : "Não");
    }
}