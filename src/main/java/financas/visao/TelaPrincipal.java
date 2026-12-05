package financas.visao;

import financas.servico.GerenciadorFinancas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Janela principal do sistema, com uma aba para lançamentos e outra para categorias.
 */
public class TelaPrincipal extends JFrame {

    public TelaPrincipal(GerenciadorFinancas gerenciador) {
        super("Finanças Pessoais");

        PainelLancamentos painelLancamentos = new PainelLancamentos(gerenciador);
        PainelCategorias painelCategorias = new PainelCategorias(gerenciador, painelLancamentos::atualizar);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Lançamentos", painelLancamentos);
        abas.addTab("Categorias", painelCategorias);

        add(abas, BorderLayout.CENTER);

        // Pergunta antes de fechar
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int r = JOptionPane.showConfirmDialog(TelaPrincipal.this,
                        "Deseja sair? Os dados ficam apenas em memória e serão perdidos.",
                        "Sair", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    dispose();
                    System.exit(0);
                }
            }
        });

        setSize(820, 520);
        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(null);
    }
}
