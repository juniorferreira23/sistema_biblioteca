package model;

/**
 * Classe base abstrata para todos os tipos de usuários (Aluno, Servidor, Visitante).
 * Define o comportamento polimórfico de prazo e multa.
 */
public abstract class Usuario {
    private final String id;
    private String nome;
    private String documento;

    // Encapsulamento: Construtor, Getters e Setters
    public Usuario(String id, String nome, String documento) {
        this.id = id;
        this.nome = nome;
        this.documento = documento;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getDocumento() { return documento; }

    /**
     * Método polimórfico para obter o prazo padrão de empréstimo em dias.
     * @return Prazo de empréstimo padrão.
     */
    public abstract int prazoDiasPadrao();

    /**
     * Método polimórfico para obter o fator de multa do usuário.
     * @return Fator multiplicador da multa base do recurso.
     */
    public abstract double fatorMulta();

    @Override
    public String toString() {
        return String.format("%s (ID: %s, Doc: %s, Tipo: %s)", nome, id, documento,
                this.getClass().getSimpleName());
    }
}