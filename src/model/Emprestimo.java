package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Representa o registro de um Empréstimo, associando um Recurso a um Usuário.
 * Demonstra Agregação, pois Recurso e Usuário existem independentemente do Empréstimo.
 */
public class Emprestimo {
    private final Recurso recurso;
    private final Usuario usuario;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao; // Nulo se ainda não devolvido
    private StatusEmprestimo status;

    public Emprestimo(Recurso recurso, Usuario usuario, LocalDate dataEmprestimo) {
        this.recurso = Objects.requireNonNull(recurso);
        this.usuario = Objects.requireNonNull(usuario);
        this.dataEmprestimo = Objects.requireNonNull(dataEmprestimo);
        this.dataPrevistaDevolucao = dataEmprestimo.plusDays(usuario.prazoDiasPadrao());
        this.status = StatusEmprestimo.EMPRESTADO;
    }

    // Getters
    public Recurso getRecurso() { return recurso; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public StatusEmprestimo getStatus() { return status; }

    // Setters
    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
        this.status = StatusEmprestimo.DEVOLVIDO;
    }

    // Enum para status
    public enum StatusEmprestimo {
        EMPRESTADO, DEVOLVIDO, ATRASADO
    }

    /**
     * Calcula a multa, se houver atraso.
     * @return O valor total da multa.
     */
    public double calcularMulta() {
        LocalDate dataEfetiva = (dataDevolucao != null) ? dataDevolucao : LocalDate.now();

        long diasAtraso = ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataEfetiva);

        if (diasAtraso <= 0) {
            this.status = (dataDevolucao != null) ? StatusEmprestimo.DEVOLVIDO : StatusEmprestimo.EMPRESTADO;
            return 0.0;
        }

        this.status = StatusEmprestimo.ATRASADO;

        // Polimorfismo: Delega para o Recurso calcular a multa base e aplica o Fator do Usuário
        double multaBase = recurso.calcularMulta(diasAtraso);
        return multaBase * usuario.fatorMulta();
    }

    @Override
    public String toString() {
        return String.format("Recurso: %s | Usuário: %s | Status: %s | Prev. Dev.: %s",
                recurso.getTitulo(), usuario.getNome(), status, dataPrevistaDevolucao);
    }
}