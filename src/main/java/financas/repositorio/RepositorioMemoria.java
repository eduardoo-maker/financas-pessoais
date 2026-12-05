package financas.repositorio;

import financas.excecao.ValidacaoException;
import financas.modelo.Entidade;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementação do repositório que guarda os objetos em um ArrayList.
 * É genérica: serve tanto para Categoria quanto para Lancamento.
 */
public class RepositorioMemoria<T extends Entidade> implements Repositorio<T> {

    private final List<T> itens = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public void salvar(T objeto) {
        objeto.setId(proximoId++);
        itens.add(objeto);
    }

    @Override
    public T buscarPorId(int id) throws ValidacaoException {
        for (T item : itens) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new ValidacaoException("Registro com id " + id + " não encontrado.");
    }

    @Override
    public List<T> listarTodos() {
        // Devolve uma cópia para que a lista interna não seja alterada por fora
        return new ArrayList<>(itens);
    }

    @Override
    public void atualizar(T objeto) throws ValidacaoException {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId() == objeto.getId()) {
                itens.set(i, objeto);
                return;
            }
        }
        throw new ValidacaoException("Registro com id " + objeto.getId() + " não encontrado.");
    }

    @Override
    public void remover(int id) throws ValidacaoException {
        T item = buscarPorId(id);
        itens.remove(item);
    }
}
