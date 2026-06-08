import javax.swing.*;

/**
 * Ponto de entrada do programa Space Invaders – Algorithmic Defense.
 *
 * Inicializa a interface gráfica Swing na Event Dispatch Thread (EDT),
 * conforme as boas práticas do framework para garantir thread safety.
 */
public class Main {

    /**
     * Método principal. Cria e exibe a janela do jogo.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Tenta usar o visual do sistema operacional para frames e diálogos
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Ignora e utiliza o Look & Feel padrão do Swing
        }

        // Cria a janela na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(JanelaJogo::new);
    }
}
