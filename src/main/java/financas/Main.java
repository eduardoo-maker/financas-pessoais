package financas;

import financas.servico.GerenciadorFinancas;
import financas.visao.TelaPrincipal;

import javax.swing.*;

/**
 * Ponto de entrada da aplicação.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Usa a aparência do sistema operacional (Windows, macOS, Linux)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Se não conseguir, segue com a aparência padrão do Java
            }

            GerenciadorFinancas gerenciador = new GerenciadorFinancas();
            gerenciador.carregarDadosIniciais();

            new TelaPrincipal(gerenciador).setVisible(true);
        });
    }
}
