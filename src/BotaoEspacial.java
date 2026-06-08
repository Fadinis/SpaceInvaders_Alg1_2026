import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Botão personalizado com estilo visual de fliperama retrô.
 *
 * Design:
 *   - Fundo preto com borda verde neon (paleta Space Invaders)
 *   - Texto em verde brilhante monoespaçado
 *   - Hover: borda e texto em verde vivo com fundo levemente iluminado
 *   - Desabilitado: cores apagadas
 */
public class BotaoEspacial extends JButton {

    // ── Cores do tema arcade verde ──
    private static final Color C_BG_NORMAL = new Color(0,   10,   0);
    private static final Color C_BG_HOVER  = new Color(0,   30,   0);
    private static final Color C_BG_DIS    = new Color(10,  12,  10);

    private static final Color C_BD_NORMAL = new Color(0,  130,   0);
    private static final Color C_BD_HOVER  = new Color(0,  255,  60);
    private static final Color C_BD_DIS    = new Color(30,  50,  30);

    private static final Color C_TX_NORMAL = new Color(0,  200,  40);
    private static final Color C_TX_HOVER  = new Color(0,  255,  80);
    private static final Color C_TX_DIS    = new Color(40,  70,  40);

    // Estado de hover
    private boolean hover = false;

    /**
     * Cria um botão com o texto fornecido.
     *
     * @param texto Rótulo exibido no botão.
     */
    public BotaoEspacial(String texto) {
        super(texto);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("Courier New", Font.BOLD, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
            @Override public void mouseExited (MouseEvent e) { hover = false; repaint(); }
        });
    }

    /**
     * Renderiza o botão com cantos arredondados e tema verde retrô.
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,     RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        boolean ativo = isEnabled();

        Color corBG = !ativo ? C_BG_DIS  : hover ? C_BG_HOVER  : C_BG_NORMAL;
        Color corBD = !ativo ? C_BD_DIS  : hover ? C_BD_HOVER  : C_BD_NORMAL;
        Color corTX = !ativo ? C_TX_DIS  : hover ? C_TX_HOVER  : C_TX_NORMAL;

        // Fundo arredondado
        g2.setColor(corBG);
        g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 6, 6));

        // Borda neon
        g2.setColor(corBD);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Float(1, 1, w - 3, h - 3, 6, 6));

        // Scanline sutil interna
        if (ativo && hover) {
            g2.setColor(new Color(0, 255, 80, 15));
            g2.fill(new RoundRectangle2D.Float(3, 2, w - 6, h / 2, 5, 5));
        }

        // Texto centralizado
        g2.setColor(corTX);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), tx, ty);

        g2.dispose();
    }

    /**
     * Tamanho preferido baseado no texto com padding fixo.
     */
    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.max(fm.stringWidth(getText()) + 24, 120),
                             Math.max(fm.getHeight() + 16, 36));
    }
}
