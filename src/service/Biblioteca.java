package service;

import exceptions.EmprestimoException;
import model.*;
import repository.BibliotecaRepositorio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe principal do sistema, responsável por gerenciar as operações.
 * Demonstra Agregação (gerencia o repositório de Recurso e Usuario). [cite: 76]
 */
public class Biblioteca {
    private final BibliotecaRepositorio repositorio;
    private final List<Emprestimo> historicoEmprestimos = new ArrayList<>();

    public Biblioteca(BibliotecaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // Métodos de Cadastro (Delegam para o Repositório)
    public void cadastrarRecurso(Recurso r) {
        repositorio.adicionarRecurso(r);
    }

    public void cadastrarUsuario(Usuario u) {
        repositorio.adicionarUsuario(u);
    }

    // Operações de Empréstimo/Devolução
    public Emprestimo registrarEmprestimo(String recursoId, String usuarioId) {
        Recurso recurso = repositorio.buscarRecurso(recursoId)
                .orElseThrow(() -> new IllegalArgumentException("Recurso não encontrado."));
        Usuario usuario = repositorio.buscarUsuario(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        if (recurso instanceof Emprestavel) {
            Emprestavel itemEmprestavel = (Emprestavel) recurso;

            // Tenta o empréstimo, que pode lançar exceção customizada [cite: 47]
            if (itemEmprestavel.emprestar(usuario)) {
                Emprestimo novoEmprestimo = new Emprestimo(recurso, usuario, LocalDate.now());
                historicoEmprestimos.add(novoEmprestimo);
                return novoEmprestimo;
            }
        } else {
            throw new EmprestimoException("Recurso não é emprestável.");
        }
        return null; // Não deve acontecer se a lógica estiver correta
    }

    public double registrarDevolucao(String recursoId) {
        Recurso recurso = repositorio.buscarRecurso(recursoId)
                .orElseThrow(() -> new IllegalArgumentException("Recurso não encontrado."));

        if (recurso instanceof Emprestavel) {
            Emprestavel itemEmprestavel = (Emprestavel) recurso;

            // Encontra o empréstimo ativo
            Emprestimo emprestimoAtivo = historicoEmprestimos.stream()
                    .filter(e -> e.getRecurso().getId().equals(recursoId) && e.getStatus() == Emprestimo.StatusEmprestimo.EMPRESTADO)
                    .findFirst()
                    .orElseThrow(() -> new EmprestimoException("Item não está atualmente emprestado."));

            itemEmprestavel.devolver();
            return emprestimoAtivo.calcularMulta(); // Calcula e atualiza status
        } else {
            throw new EmprestimoException("Recurso não é emprestável.");
        }
    }

    // Relatórios

    /**
     * Retorna a lista completa do acervo, delegando ao Repositório.
     * Mantém o encapsulamento ao não expor o objeto Repositorio diretamente.
     * @return Lista de todos os recursos.
     */
    public List<Recurso> listarAcervoCompleto() {
        return repositorio.listarAcervo();
    }

    // Itens disponíveis/emprestados
    public List<Recurso> listarItensEmprestados() {
        return repositorio.listarAcervo().stream()
                .filter(r -> !r.isDisponivel())
                .collect(Collectors.toList());
    }

    // Empréstimos em atraso [cite: 18]
    public List<Emprestimo> listarEmprestimosEmAtraso() {
        return historicoEmprestimos.stream()
                // Filtra por empréstimos ativos (não devolvidos)
                .filter(e -> e.getDataDevolucao() == null)
                // Atualiza status e filtra
                .filter(e -> e.calcularMulta() > 0)
                .collect(Collectors.toList());
    }

    // Histórico por usuário
    public List<Emprestimo> listarHistoricoPorUsuario(String usuarioId) {
        return historicoEmprestimos.stream()
                .filter(e -> e.getUsuario().getId().equals(usuarioId))
                .collect(Collectors.toList());
    }
}