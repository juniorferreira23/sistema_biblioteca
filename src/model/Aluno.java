package model;

public class Aluno extends Usuario {
    public Aluno(String id, String nome, String documento) {
        super(id, nome, documento);
    }

    @Override
    public int prazoDiasPadrao() {
        return 10; // Prazo maior
    }

    @Override
    public double fatorMulta() {
        return 0.8; // Multa 20% menor que o padrão
    }
}