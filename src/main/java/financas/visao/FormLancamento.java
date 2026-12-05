package financas.visao;

import financas.excecao.ValidacaoException;
import financas.modelo.Categoria;
import financas.modelo.Lancamento;
import financas.servico.GerenciadorFinancas;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Janela (diálogo) para cadastrar ou alterar um lançamento.
 */
public class FormLancamento extends JDialog {

    // "uuuu" + STRICT faz datas como 31/02/2025 serem rejeitadas
    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final GerenciadorFinancas gerenciador;
    private final Lancamento lancamentoEditado; // null quando é cadastro novo
    private boolean salvou = false;

    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Receita", "Despesa"});
    private final JTextField txtDescricao = new JTextField(20);
    private final JTextField txtValor = new JTextField(10);
    private final JTextField txtData = new JTextField(10);
    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();

    public FormLancamento(Frame dono, GerenciadorFinancas gerenciador, Lancamento lancamento) {
        super(dono, lancamento == null ? "Novo lançamento" : "Alterar lançamento", true);
        this.gerenciador = gerenciador;
        this.lancamentoEditado = lancamento;

        montarTela();
        preencherCampos();

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        for (Categoria c : gerenciador.listarCategorias()) {
            cbCategoria.addItem(c);
        }

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        adicionarLinha(campos, g, 0, "Tipo:", cbTipo);
        adicionarLinha(campos, g, 1, "Descrição:", txtDescricao);
        adicionarLinha(campos, g, 2, "Valor (R$):", txtValor);
        adicionarLinha(campos, g, 3, "Data (dd/mm/aaaa):", txtData);
        adicionarLinha(campos, g, 4, "Categoria:", cbCategoria);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        getRootPane().setDefaultButton(btnSalvar); // Enter salva

        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    private void adicionarLinha(JPanel painel, GridBagConstraints g, int linha, String rotulo, JComponent campo) {
        g.gridx = 0;
        g.gridy = linha;
        g.weightx = 0;
        painel.add(new JLabel(rotulo), g);
        g.gridx = 1;
        g.weightx = 1;
        painel.add(campo, g);
    }

    private void preencherCampos() {
        if (lancamentoEditado == null) {
            txtData.setText(LocalDate.now().format(FORMATO_DATA));
            return;
        }
        cbTipo.setSelectedItem(lancamentoEditado.getTipo());
        txtDescricao.setText(lancamentoEditado.getDescricao());
        txtValor.setText(String.format("%.2f", lancamentoEditado.getValor()));
        txtData.setText(lancamentoEditado.getData().format(FORMATO_DATA));
        cbCategoria.setSelectedItem(lancamentoEditado.getCategoria());
    }

    private void salvar() {
        try {
            String tipo = (String) cbTipo.getSelectedItem();
            String descricao = txtDescricao.getText();
            double valor = lerValor(txtValor.getText());
            LocalDate data = lerData(txtData.getText());
            Categoria categoria = (Categoria) cbCategoria.getSelectedItem();

            if (lancamentoEditado == null) {
                gerenciador.cadastrarLancamento(tipo, descricao, valor, data, categoria);
            } else {
                gerenciador.alterarLancamento(lancamentoEditado.getId(), tipo, descricao, valor, data, categoria);
            }

            salvou = true;
            JOptionPane.showMessageDialog(this, "Lançamento salvo com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Converte o texto em número, aceitando vírgula (ex.: 1.234,56 ou 99,90). */
    private double lerValor(String texto) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("Informe o valor.");
        }
        String limpo = texto.trim();
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor inválido. Use apenas números, por exemplo: 150,00");
        }
    }

    private LocalDate lerData(String texto) throws ValidacaoException {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida. Use o formato dd/mm/aaaa, por exemplo: 05/12/2026");
        }
    }

    public boolean isSalvou() {
        return salvou;
    }
}
