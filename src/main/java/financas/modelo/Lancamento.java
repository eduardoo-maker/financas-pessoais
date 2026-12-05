package financas.modelo;

import financas.excecao.ValidacaoException;

import java.time.LocalDate;

/**
 * Classe abstrata que representa uma movimentação financeira.
 * Não faz sentido existir um "lançamento genérico": todo lançamento
 * é uma Receita ou uma Despesa. Por isso a classe é abstrata.
 */
public abstract class Lancamento implements Entidade {

    private int id;
    private String descricao;
    private double valor;
    private LocalDate data;
    private Categoria categoria;

    public Lancamento(String descricao, double valor, LocalDate data, Categoria categoria)
            throws ValidacaoException {
        setDescricao(descricao);
        setValor(valor);
        setData(data);
        setCategoria(categoria);
    }

    /**
     * Polimorfismo: cada subclasse define como o lançamento afeta o saldo.
     * Receita retorna valor positivo; Despesa retorna valor negativo.
     */
    public abstract double calcularImpacto();

    /** Nome do tipo exibido na tela ("Receita" ou "Despesa"). */
    public abstract String getTipo();

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws ValidacaoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidacaoException("A descrição é obrigatória.");
        }
        this.descricao = descricao.trim();
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) throws ValidacaoException {
        if (valor <= 0) {
            throw new ValidacaoException("O valor deve ser maior que zero.");
        }
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) throws ValidacaoException {
        if (data == null) {
            throw new ValidacaoException("A data é obrigatória.");
        }
        this.data = data;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) throws ValidacaoException {
        if (categoria == null) {
            throw new ValidacaoException("Selecione uma categoria.");
        }
        this.categoria = categoria;
    }
}
