package model;

/**
 * Classe que representa um Capítulo.
 * Faz parte da Composição (parte-todo) do Livro.
 */
public class Capitulo {
    private int numero;
    private String titulo;
    private int paginas;

    // Encapsulamento: Construtor, Getters e Setters
    public Capitulo(int numero, String titulo, int paginas) {
        this.numero = numero;
        this.titulo = titulo;
        this.paginas = paginas;
    }

    public int getNumero() { return numero; }
    public String getTitulo() { return titulo; }
    public int getPaginas() { return paginas; }

    // ... setters se necessário, com validações

    @Override
    public String toString() {
        return String.format("Cap. %d: %s (%d páginas)", numero, titulo, paginas);
    }
}