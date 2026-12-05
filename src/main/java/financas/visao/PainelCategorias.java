package financas.visao;

import financas.excecao.ValidacaoException;
import financas.modelo.Categoria;
import financas.servico.GerenciadorFinancas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Aba com o CRUD de categorias.
 */
public class PainelCategorias extends JPanel {

    private final GerenciadorFinancas gerenciador;
    private final Runnable aoAlterar; // avisa a outra aba para se atualizar

    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Nome"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public PainelCategorias(GerenciadorFinancas gerenciador, Runnable aoAlterar) {
        this.gerenciador = gerenciador;
        this.aoAlterar = aoAlterar;
        montarTela();
        atualizar();
    }

    private void montarTela() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btnNova = new JButton("Nova");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        btnNova.addActionListener(e -> nova());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(btnNova);
        topo.add(btnAlterar);
        topo.add(btnExcluir);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    public void atualizar() {
        modelo.setRowCount(0);
        for (Categoria c : gerenciador.listarCategorias()) {
            modelo.addRow(new Object[]{c.getId(), c.getNome()});
        }
    }

    private void nova() {
        String nome = JOptionPane.showInputDialog(this, "Nome da nova categoria:",
                "Nova categoria", JOptionPane.PLAIN_MESSAGE);
        if (nome == null) {
            return; // usuário cancelou
        }
        try {
            gerenciador.cadastrarCategoria(nome);
            atualizar();
            aoAlterar.run();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void alterar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(linha, 0);
        String nomeAtual = (String) modelo.getValueAt(linha, 1);

        String novoNome = (String) JOptionPane.showInputDialog(this, "Novo nome:", "Alterar categoria",
                JOptionPane.PLAIN_MESSAGE, null, null, nomeAtual);
        if (novoNome == null) {
            return;
        }
        try {
            gerenciador.alterarCategoria(id, novoNome);
            atualizar();
            aoAlterar.run();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(linha, 0);
        int resposta = JOptionPane.showConfirmDialog(this, "Excluir a categoria \"" + modelo.getValueAt(linha, 1) + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gerenciador.excluirCategoria(id);
            atualizar();
            aoAlterar.run();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Não foi possível excluir", JOptionPane.WARNING_MESSAGE);
        }
    }
}
