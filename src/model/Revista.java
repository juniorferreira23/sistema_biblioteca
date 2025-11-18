package model;

import exceptions.EmprestimoException;
import java.time.LocalDate;

/**
 * Representa uma Revista, que é um Recurso.
 * Implementa Polimorfismo para multa com carência.
 */
public class Revista extends Recurso implements Emprestavel {
    private int edicao;
    private String periodicidade;
    private Emprestimo emprestimoAtual; // Para controle interno

    // A carência será de 2 dias (Exemplo de regra)
    private static final int DIAS_CARENCIA_MULTA = 2;

    public Revista(String id, String titulo, int anoPublicacao, int edicao, String periodicidade) {
        super(id, titulo, anoPublicacao);
        this.edicao = edicao;
        this.periodicidade = periodicidade;
    }

    // Polimorfismo: Regra de multa específica (com carência)
    @Override
    public double calcularMulta(long diasAtraso) {
        if (diasAtraso <= 0) return 0.0;

        long diasTributaveis = diasAtraso - DIAS_CARENCIA_MULTA;

        if (diasTributaveis <= 0) {
            return 0.0; // Não cobra multa se estiver dentro da carência
        }

        // Ex.: Cobra R$ 1.00 por dia tributável após a carência
        return diasTributaveis * 1.00;
    }

    // Implementação da Interface Emprestavel (similar ao Livro)
    @Override
    public boolean emprestar(Usuario u) {
        if (!isDisponivel()) {
            throw new EmprestimoException("A Revista já está emprestada.");
        }
        setDisponivel(false);
        this.emprestimoAtual = new Emprestimo(this, u, LocalDate.now());
        return true;
    }

    @Override
    public void devolver() {
        setDisponivel(true);
        if (this.emprestimoAtual != null) {
            this.emprestimoAtual.setDataDevolucao(LocalDate.now());
            this.emprestimoAtual = null;
        }
    }

    @Override
    public LocalDate getDataPrevistaDevolucao() {
        // Prazo padrão de 7 dias para revistas (pode ser ajustado)
        return LocalDate.now().plusDays(7);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Edição: %d | Periodicidade: %s", edicao, periodicidade);
    }
}