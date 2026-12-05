package financas.modelo;

import financas.excecao.ValidacaoException;

import java.time.LocalDate;

/**
 * Dinheiro que entra (salário, venda, presente...).
 */
public class Receita extends Lancamento {

    public Receita(String descricao, double valor, LocalDate data, Categoria categoria)
            throws ValidacaoException {
        super(descricao, valor, data, categoria);
    }

    @Override
    public double calcularImpacto() {
        return getValor(); // soma ao saldo
    }

    @Override
    public String getTipo() {
        return "Receita";
    }
}
