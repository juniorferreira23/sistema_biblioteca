package model;

import java.time.LocalDate;

/**
 * Interface que define as operações básicas de empréstimo para um Recurso.
 */
public interface Emprestavel {
    /**
     * Tenta registrar o empréstimo para o usuário.
     * Deve ser implementado para mudar o status de disponibilidade do recurso.
     * @param u O usuário que está emprestando.
     * @return true se o empréstimo foi bem-sucedido.
     */
    boolean emprestar(Usuario u);

    /**
     * Registra a devolução do recurso.
     * Deve ser implementado para mudar o status de disponibilidade do recurso.
     */
    void devolver();

    /**
     * Calcula e retorna a data prevista para a devolução.
     * @return A data prevista de devolução.
     */
    LocalDate getDataPrevistaDevolucao();
}