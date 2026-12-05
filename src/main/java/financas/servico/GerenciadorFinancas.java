package financas.servico;

import financas.excecao.ValidacaoException;
import financas.modelo.Categoria;
import financas.modelo.Despesa;
import financas.modelo.Lancamento;
import financas.modelo.Receita;
import financas.repositorio.Repositorio;
import financas.repositorio.RepositorioMemoria;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Concentra as regras de negócio do sistema.
 * As telas conversam apenas com esta classe.
 */
public class GerenciadorFinancas {

    private final Repositorio<Categoria> categorias = new RepositorioMemoria<>();
    private final Repositorio<Lancamento> lancamentos = new RepositorioMemoria<>();

    // ===================== CATEGORIAS =====================

    public void cadastrarCategoria(String nome) throws ValidacaoException {
        verificarNomeRepetido(nome, 0);
        categorias.salvar(new Categoria(nome));
    }

    public void alterarCategoria(int id, String novoNome) throws ValidacaoException {
        verificarNomeRepetido(novoNome, id);
        Categoria categoria = categorias.buscarPorId(id);
        categoria.setNome(novoNome);
        categorias.atualizar(categoria);
    }

    public void excluirCategoria(int id) throws ValidacaoException {
        Categoria categoria = categorias.buscarPorId(id);
        for (Lancamento l : lancamentos.listarTodos()) {
            if (l.getCategoria().getId() == categoria.getId()) {
                throw new ValidacaoException(
                        "A categoria \"" + categoria.getNome() + "\" está sendo usada em lançamentos e não pode ser excluída.");
            }
        }
        categorias.remover(id);
    }

    public List<Categoria> listarCategorias() {
        return categorias.listarTodos();
    }

    private void verificarNomeRepetido(String nome, int idIgnorado) throws ValidacaoException {
        if (nome == null) {
            return; // a própria Categoria valida nome vazio
        }
        for (Categoria c : categorias.listarTodos()) {
            if (c.getId() != idIgnorado && c.getNome().equalsIgnoreCase(nome.trim())) {
                throw new ValidacaoException("Já existe uma categoria com esse nome.");
            }
        }
    }

    // ===================== LANÇAMENTOS =====================

    /**
     * Cria uma Receita ou uma Despesa conforme o tipo escolhido.
     */
    public void cadastrarLancamento(String tipo, String descricao, double valor,
                                    LocalDate data, Categoria categoria) throws ValidacaoException {
        lancamentos.salvar(criarLancamento(tipo, descricao, valor, data, categoria));
    }

    public void alterarLancamento(int id, String tipo, String descricao, double valor,
                                  LocalDate data, Categoria categoria) throws ValidacaoException {
        lancamentos.buscarPorId(id); // garante que existe
        Lancamento novo = criarLancamento(tipo, descricao, valor, data, categoria);
        novo.setId(id);
        lancamentos.atualizar(novo); // o tipo pode ter mudado, por isso cria um objeto novo
    }

    public void excluirLancamento(int id) throws ValidacaoException {
        lancamentos.remover(id);
    }

    public Lancamento buscarLancamento(int id) throws ValidacaoException {
        return lancamentos.buscarPorId(id);
    }

    /**
     * Filtra os lançamentos por tipo ("Todos", "Receita" ou "Despesa").
     */
    public List<Lancamento> listarLancamentos(String filtroTipo) {
        List<Lancamento> resultado = new ArrayList<>();
        for (Lancamento l : lancamentos.listarTodos()) {
            if (filtroTipo == null || filtroTipo.equals("Todos") || l.getTipo().equals(filtroTipo)) {
                resultado.add(l);
            }
        }
        resultado.sort((a, b) -> b.getData().compareTo(a.getData())); // mais recentes primeiro
        return resultado;
    }

    private Lancamento criarLancamento(String tipo, String descricao, double valor,
                                       LocalDate data, Categoria categoria) throws ValidacaoException {
        if ("Receita".equals(tipo)) {
            return new Receita(descricao, valor, data, categoria);
        } else if ("Despesa".equals(tipo)) {
            return new Despesa(descricao, valor, data, categoria);
        }
        throw new ValidacaoException("Selecione o tipo do lançamento.");
    }

    // ===================== RESUMO =====================

    /**
     * Exemplo central de polimorfismo: o saldo é calculado sem saber
     * se cada item é Receita ou Despesa. Cada objeto responde do seu jeito.
     */
    public double calcularSaldo() {
        double saldo = 0;
        for (Lancamento l : lancamentos.listarTodos()) {
            saldo += l.calcularImpacto();
        }
        return saldo;
    }

    public double totalReceitas() {
        double total = 0;
        for (Lancamento l : lancamentos.listarTodos()) {
            if (l instanceof Receita) {
                total += l.getValor();
            }
        }
        return total;
    }

    public double totalDespesas() {
        double total = 0;
        for (Lancamento l : lancamentos.listarTodos()) {
            if (l instanceof Despesa) {
                total += l.getValor();
            }
        }
        return total;
    }

    // ===================== DADOS DE EXEMPLO =====================

    /** Carrega alguns registros para a aplicação não abrir vazia. */
    public void carregarDadosIniciais() {
        try {
            cadastrarCategoria("Salário");
            cadastrarCategoria("Alimentação");
            cadastrarCategoria("Moradia");
            cadastrarCategoria("Transporte");
            cadastrarCategoria("Lazer");

            List<Categoria> c = listarCategorias();
            LocalDate hoje = LocalDate.now();
            cadastrarLancamento("Receita", "Salário do mês", 3500.00, hoje.minusDays(10), c.get(0));
            cadastrarLancamento("Despesa", "Aluguel", 1200.00, hoje.minusDays(8), c.get(2));
            cadastrarLancamento("Despesa", "Passe de ônibus", 180.00, hoje.minusDays(5), c.get(3));
            cadastrarLancamento("Despesa", "Supermercado", 450.75, hoje.minusDays(1), c.get(1));
        } catch (ValidacaoException e) {
            System.err.println("Erro ao carregar dados iniciais: " + e.getMessage());
        }
    }
}
