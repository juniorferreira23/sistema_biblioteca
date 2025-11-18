package model;

/**
 * Representa um Visitante, que é um tipo de Usuário.
 * Implementa Polimorfismo para prazos e multas específicos.
 */
public class Visitante extends Usuario {
    public Visitante(String id, String nome, String documento) {
        super(id, nome, documento);
    }

    // Polimorfismo: Menor prazo
    @Override
    public int prazoDiasPadrao() {
        return 5; // Prazo de 5 dias
    }

    // Polimorfismo: Maior fator de multa
    @Override
    public double fatorMulta() {
        return 1.2; // Multa 20% maior que o padrão (fator 1.2)
    }
}