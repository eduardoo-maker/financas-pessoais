package financas.excecao;

/**
 * Exceção lançada quando um dado informado pelo usuário é inválido
 * ou quando uma regra do sistema é violada.
 */
public class ValidacaoException extends Exception {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
