package exceptions;

/**
 * Exceção para erros relacionados a operações de empréstimo/devolução.
 */
public class EmprestimoException extends RuntimeException {
    public EmprestimoException(String message) {
        super(message);
    }
}