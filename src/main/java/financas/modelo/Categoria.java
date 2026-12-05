package financas.modelo;

import financas.excecao.ValidacaoException;

/**
 * Categoria usada para classificar os lançamentos (ex.: Salário, Alimentação).
 */
public class Categoria implements Entidade {

    private int id;
    private String nome;

    public Categoria(String nome) throws ValidacaoException {
        setNome(nome);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("O nome da categoria é obrigatório.");
        }
        this.nome = nome.trim();
    }

    // Usado pelo JComboBox para exibir o nome da categoria
    @Override
    public String toString() {
        return nome;
    }
}
