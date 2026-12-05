package financas.modelo;

import financas.excecao.ValidacaoException;

import java.time.LocalDate;

/**
 * Dinheiro que sai (aluguel, mercado, transporte...).
 */
public class Despesa extends Lancamento {

    public Despesa(String descricao, double valor, LocalDate data, Categoria categoria)
            throws ValidacaoException {
        super(descricao, valor, data, categoria);
    }

    @Override
    public double calcularImpacto() {
        return -getValor(); // subtrai do saldo
    }

    @Override
    public String getTipo() {
        return "Despesa";
    }
}
