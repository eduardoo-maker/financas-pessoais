package financas.repositorio;

import financas.excecao.ValidacaoException;
import financas.modelo.Entidade;

import java.util.List;

/**
 * Interface genérica com as operações de CRUD.
 * Hoje os dados ficam em memória, mas no futuro poderia existir
 * outra implementação (ex.: banco de dados) sem mudar o restante do sistema.
 */
public interface Repositorio<T extends Entidade> {

    void salvar(T objeto);                                  // Create

    T buscarPorId(int id) throws ValidacaoException;        // Read

    List<T> listarTodos();                                  // Read

    void atualizar(T objeto) throws ValidacaoException;     // Update

    void remover(int id) throws ValidacaoException;         // Delete
}
