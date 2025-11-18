package model;

import exceptions.EmprestimoException;
import java.time.LocalDate;

/**
 * Representa uma MidiaDigital (PDF/áudio/vídeo), que é um Recurso.
 * Implementa Polimorfismo para multa e prazo diferenciado.
 */
public class MidiaDigital extends Recurso implements Emprestavel {
    private long tamanhoMB;
    private String tipoArquivo;
    private Emprestimo emprestimoAtual; // Para controle interno

    public MidiaDigital(String id, String titulo, int anoPublicacao, long tamanhoMB, String tipoArquivo) {
        super(id, titulo, anoPublicacao);
        this.tamanhoMB = tamanhoMB;
        this.tipoArquivo = tipoArquivo;
    }

    // Polimorfismo: Regra de multa específica (multa menor, limite diferente)
    @Override
    public double calcularMulta(long diasAtraso) {
        if (diasAtraso <= 0) return 0.0;

        // Ex.: Multa muito baixa (R$ 0.10 por dia), mas limitada a 30 dias de atraso
        long diasACobrar = Math.min(diasAtraso, 30);
        return diasACobrar * 0.10;
    }

    // Implementação da Interface Emprestavel (similar ao Livro)
    @Override
    public boolean emprestar(Usuario u) {
        if (!isDisponivel()) {
            throw new EmprestimoException("A Mídia Digital já está emprestada.");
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
        // Pega o prazo padrão do usuário (o Visitante terá 5 dias, conforme requisito)
        int prazo = emprestimoAtual != null ? emprestimoAtual.getUsuario().prazoDiasPadrao() : 7;
        return LocalDate.now().plusDays(prazo);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Tipo: %s | Tamanho: %.2fMB", tipoArquivo, (double) tamanhoMB);
    }
}