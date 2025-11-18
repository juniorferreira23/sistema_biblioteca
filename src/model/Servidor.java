package model;

/**
 * Representa um Servidor, que é um tipo de Usuário.
 * Implementa Polimorfismo para prazos e multas específicos.
 */
public class Servidor extends Usuario {
    public Servidor(String id, String nome, String documento) {
        super(id, nome, documento);
    }

    // Polimorfismo: Maior prazo
    @Override
    public int prazoDiasPadrao() {
        return 14; // Prazo de 14 dias (duas semanas)
    }

    // Polimorfismo: Menor fator de multa
    @Override
    public double fatorMulta() {
        return 0.7; // Multa 30% menor que o padrão
    }
}
