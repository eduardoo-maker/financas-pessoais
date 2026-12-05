package financas.visao;

import financas.excecao.ValidacaoException;
import financas.modelo.Lancamento;
import financas.servico.GerenciadorFinancas;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Aba com a tabela de lançamentos, botões de CRUD e o resumo do saldo.
 */
public class PainelLancamentos extends JPanel {

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private static final Color VERDE = new Color(0, 128, 0);
    private static final Color VERMELHO = new Color(190, 0, 0);

    private final GerenciadorFinancas gerenciador;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Data", "Tipo", "Descrição", "Categoria", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false; // tabela só para leitura
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JComboBox<String> cbFiltro = new JComboBox<>(new String[]{"Todos", "Receita", "Despesa"});

    private final JLabel lblReceitas = new JLabel();
    private final JLabel lblDespesas = new JLabel();
    private final JLabel lblSaldo = new JLabel();

    public PainelLancamentos(GerenciadorFinancas gerenciador) {
        this.gerenciador = gerenciador;
        montarTela();
        atualizar();
    }

    private void montarTela() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ----- Topo: botões e filtro -----
        JButton btnNovo = new JButton("Novo");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        btnNovo.addActionListener(e -> novo());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        cbFiltro.addActionListener(e -> atualizar());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(btnNovo);
        topo.add(btnAlterar);
        topo.add(btnExcluir);
        topo.add(Box.createHorizontalStrut(20));
        topo.add(new JLabel("Mostrar:"));
        topo.add(cbFiltro);

        // ----- Centro: tabela -----
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getColumnModel().getColumn(5).setCellRenderer(new RenderValor());
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    alterar(); // duplo clique abre para edição
                }
            }
        });

        // ----- Rodapé: resumo -----
        Font fonte = lblSaldo.getFont().deriveFont(Font.BOLD, 14f);
        lblReceitas.setFont(fonte);
        lblDespesas.setFont(fonte);
        lblSaldo.setFont(fonte);
        lblReceitas.setForeground(VERDE);
        lblDespesas.setForeground(VERMELHO);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 5));
        rodape.setBorder(BorderFactory.createTitledBorder("Resumo geral"));
        rodape.add(lblReceitas);
        rodape.add(lblDespesas);
        rodape.add(lblSaldo);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    /** Recarrega a tabela e o resumo a partir dos dados atuais. */
    public void atualizar() {
        modelo.setRowCount(0);
        List<Lancamento> lista = gerenciador.listarLancamentos((String) cbFiltro.getSelectedItem());
        for (Lancamento l : lista) {
            modelo.addRow(new Object[]{
                    l.getId(),
                    l.getData().format(FormLancamento.FORMATO_DATA),
                    l.getTipo(),
                    l.getDescricao(),
                    l.getCategoria().getNome(),
                    l.calcularImpacto() // positivo ou negativo, graças ao polimorfismo
            });
        }

        double saldo = gerenciador.calcularSaldo();
        lblReceitas.setText("Receitas: " + MOEDA.format(gerenciador.totalReceitas()));
        lblDespesas.setText("Despesas: " + MOEDA.format(gerenciador.totalDespesas()));
        lblSaldo.setText("Saldo: " + MOEDA.format(saldo));
        lblSaldo.setForeground(saldo >= 0 ? VERDE : VERMELHO);
    }

    private void novo() {
        if (gerenciador.listarCategorias().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cadastre pelo menos uma categoria antes de criar um lançamento.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FormLancamento form = new FormLancamento(janela(), gerenciador, null);
        form.setVisible(true);
        if (form.isSalvou()) {
            atualizar();
        }
    }

    private void alterar() {
        Integer id = idSelecionado();
        if (id == null) {
            return;
        }
        try {
            Lancamento l = gerenciador.buscarLancamento(id);
            FormLancamento form = new FormLancamento(janela(), gerenciador, l);
            form.setVisible(true);
            if (form.isSalvou()) {
                atualizar();
            }
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        Integer id = idSelecionado();
        if (id == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir este lançamento?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gerenciador.excluirLancamento(id);
            atualizar();
            JOptionPane.showMessageDialog(this, "Lançamento excluído.");
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer idSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um lançamento na tabela.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
    }

    private Frame janela() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    /** Mostra o valor em reais, verde para receita e vermelho para despesa. */
    private static class RenderValor extends DefaultTableCellRenderer {
        RenderValor() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, sel, foco, linha, coluna);
            double v = (Double) valor;
            setText(MOEDA.format(v));
            if (!sel) {
                setForeground(v >= 0 ? VERDE : VERMELHO);
            }
            return this;
        }
    }
}
