import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Painel do campo de batalha — orientação VERTICAL, totalmente RESPONSIVO.
 *
 * As dimensões das células (cellW, cellH) e do pixel de sprite (px)
 * são calculadas em tempo real a partir de getWidth() e getHeight(),
 * garantindo que o grid se ajuste a qualquer tamanho de janela.
 *
 * Mapeamento lógica → visual:
 *   rota (0-7)  → coluna visual (esquerda→direita)
 *   prof (0-12) → linha visual INVERTIDA (prof=12=topo, prof=0=base)
 */
public class PainelCampo extends JPanel {

    // ─── Sprites pixel art (matriz 8×8) ───
    private static final boolean T = true, F = false;

    /** Tipo A: Lula — profundidade alta (recém-chegados) */
    private static final boolean[][] SPR_A = {
        {F,F,T,T,T,T,F,F},
        {F,T,T,T,T,T,T,F},
        {T,T,F,T,T,F,T,T},
        {T,T,T,T,T,T,T,T},
        {F,T,T,F,F,T,T,F},
        {F,T,F,T,T,F,T,F},
        {T,F,F,F,F,F,F,T},
        {F,T,F,F,F,F,T,F}
    };

    /** Tipo B: Caranguejo — zona intermediária */
    private static final boolean[][] SPR_B = {
        {F,F,T,F,F,T,F,F},
        {F,T,F,T,T,F,T,F},
        {F,T,T,T,T,T,T,F},
        {T,T,F,T,T,F,T,T},
        {T,T,T,T,T,T,T,T},
        {F,T,T,F,F,T,T,F},
        {F,T,F,F,F,F,T,F},
        {T,F,F,F,F,F,F,T}
    };

    /** Tipo C: Polvo — zona de perigo (perto da base) */
    private static final boolean[][] SPR_C = {
        {F,F,F,T,T,F,F,F},
        {F,F,T,T,T,T,F,F},
        {F,T,T,T,T,T,T,F},
        {T,T,F,T,T,F,T,T},
        {T,T,T,T,T,T,T,T},
        {T,F,T,T,T,T,F,T},
        {T,F,T,F,F,T,F,T},
        {F,F,F,T,T,F,F,F}
    };

    /** Canhão clássico apontando para cima (9 cols × 6 linhas). */
    private static final boolean[][] CANNON_UP = {
        {F,F,F,F,T,F,F,F,F},
        {F,F,F,T,T,T,F,F,F},
        {F,F,T,T,T,T,T,F,F},
        {F,T,T,T,T,T,T,T,F},
        {T,T,T,T,T,T,T,T,T},
        {T,T,T,T,T,T,T,T,T}
    };

    // ─── Margens fixas ───
    private static final int MARGIN_L = 18;
    private static final int MARGIN_R = 18;
    private static final int MARGIN_T = 28;
    private static final int MARGIN_B = 6;
    private static final int SHIP_GAP  = 8;  // entre base do grid e topo do canhão
    private static final int SHIP_AREA = 46; // espaço reservado para canhão + label

    // ─── Paleta de cores ───
    private static final Color C_BG          = Color.BLACK;
    private static final Color C_ALIEN_NORM  = new Color(185, 200, 15);
    private static final Color C_ALIEN_ALERT = new Color(230, 85, 30);
    private static final Color C_SHIP_DEF    = new Color(0, 255, 0);
    private static final Color C_LASER       = Color.WHITE;
    private static final Color C_DANGER_LINE = new Color(200, 40, 40);
    private static final Color C_TARGET_COL  = new Color(0, 180, 255, 20);
    private static final Color C_DANGER_ZONE = new Color(215, 10, 10, 14);
    private static final Color C_ENERGY_TXT  = new Color(190, 255, 140);
    private static final Color C_ROUTE_LBL   = new Color(50, 70, 35);
    private static final Color C_SCANLINE    = new Color(0, 0, 0, 18);

    // ─── Estado de animação ───
    private final JanelaJogo janela;
    private int     flashRow      = -1;
    private int     flashCol      = -1;
    private boolean flashAtivo    = false;
    private boolean flashEliminar = false;
    private javax.swing.Timer timerFlash;

    // animação de descida suave dos invasores (puramente visual, não altera lógica)
    private float animDescentOffset = 0f; // 1.0 = uma célula acima; 0.0 = posição correta
    private javax.swing.Timer timerDescida;

    public PainelCampo(JanelaJogo janela) {
        this.janela = janela;
        setBackground(C_BG);
        setOpaque(true);
    }

    // ─── Animação de impacto ───

    public void animarImpacto(int rota, int prof, boolean eliminou) {
        if (rota < 0 || prof < 0) return;
        flashRow = rota; flashCol = prof;
        flashAtivo = true; flashEliminar = eliminou;

        if (timerFlash != null) timerFlash.stop();
        timerFlash = new javax.swing.Timer(380, e -> {
            flashAtivo = false; flashRow = flashCol = -1;
            repaint(); ((javax.swing.Timer) e.getSource()).stop();
        });
        timerFlash.setRepeats(false);
        timerFlash.start();
        repaint();
    }

    /**
     * Dispara a animação de descida suave dos invasores.
     *
     * Chamado por JanelaJogo imediatamente após cada avanço lógico dos invasores.
     * O deslocamento visual parte de 1.0 (uma célula acima) e desliza para 0.0
     * ao longo de ~220ms sem alterar nenhum dado do modelo (CampoBatalha).
     */
    public void triggerDescentAnimation() {
        animDescentOffset = 1.0f;
        if (timerDescida != null) timerDescida.stop();
        timerDescida = new javax.swing.Timer(22, null); // ~45 fps
        timerDescida.addActionListener(e -> {
            animDescentOffset -= 0.10f;
            if (animDescentOffset <= 0f) {
                animDescentOffset = 0f;
                timerDescida.stop();
            }
            repaint();
        });
        timerDescida.start();
    }

    // ─── Cálculo dinâmico de célula ───

    /** Largura de cada célula calculada do tamanho atual do painel. */
    private int cellW(int nRotas) {
        return Math.max(55, (getWidth() - MARGIN_L - MARGIN_R) / nRotas);
    }

    /** Altura de cada célula calculada do tamanho atual do painel. */
    private int cellH(int nProf) {
        return Math.max(24, (getHeight() - MARGIN_T - SHIP_AREA - MARGIN_B) / nProf);
    }

    /** Tamanho do pixel de sprite (1–4), proporcional à célula. */
    private int px(int ch) {
        return Math.max(1, Math.min(4, ch / 10));
    }

    // ─── Renderização principal ───

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(C_BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        Jogo         jogo     = janela.getJogo();
        CampoBatalha campo    = jogo.getCampo();
        int          rotaNave = jogo.getNave().getLinha();
        int          nRotas   = campo.getLinhas();
        int          nProf    = campo.getColunas();

        int cW = cellW(nRotas);
        int cH = cellH(nProf);
        int px = px(cH);

        // Destaque da coluna da nave
        g2.setColor(C_TARGET_COL);
        g2.fillRect(MARGIN_L + rotaNave * cW, MARGIN_T, cW, nProf * cH);

        // Zona de perigo (3 linhas inferiores)
        for (int p = 0; p <= 2; p++) {
            int sr = (nProf - 1) - p;
            g2.setColor(C_DANGER_ZONE);
            g2.fillRect(MARGIN_L, MARGIN_T + sr * cH, nRotas * cW, cH);
        }

        // Aliens (com offset de animação de descida suave)
        int yOff = (int)(animDescentOffset * cH);
        java.awt.Shape clipOrig = g2.getClip();
        g2.setClip(MARGIN_L, MARGIN_T, nRotas * cW, nProf * cH); // impede vazamento acima
        for (int rota = 0; rota < nRotas; rota++) {
            for (int prof = 0; prof < nProf; prof++) {
                int sr = (nProf - 1) - prof;
                int x  = MARGIN_L + rota * cW;
                int y  = MARGIN_T + sr * cH - yOff; // offset visual (desliza para baixo)
                int val = campo.getValor(rota, prof);
                if (val > 0) {
                    boolean isFlash = flashAtivo && flashRow == rota && flashCol == prof;
                    if      (isFlash && flashEliminar) desenharExplosao(g2, x, y, cW, cH);
                    else if (isFlash)                  desenharSpriteFlash(g2, x, y, cW, cH, prof, nProf, px);
                    else                               desenharAlien(g2, x, y, cW, cH, prof, nProf, val, px);
                }
            }
        }
        g2.setClip(clipOrig);

        // Power-ups (overlay)
        desenharPowerUpsNaTela(g2, jogo.getPowerUpsNaTela(), nProf, cW, cH);

        // Laser durante animação
        if (flashAtivo && flashRow >= 0 && flashCol >= 0) {
            desenharLaser(g2, flashRow, flashCol, nProf, cW, cH);
        }

        // Linha de base
        int baseY = MARGIN_T + nProf * cH;
        g2.setColor(C_DANGER_LINE);
        g2.fillRect(MARGIN_L, baseY, nRotas * cW, 2);

        // Rótulos das rotas
        desenharRotulos(g2, nRotas, cW);

        // Canhão
        desenharCanhao(g2, rotaNave, nProf, cW, cH, px, jogo);

        // Scanlines CRT
        desenharScanlines(g2);

        g2.dispose();
    }

    // ─── Aliens ───

    private boolean[][] sprParaProf(int prof, int nProf) {
        if (prof >= nProf * 6 / 8) return SPR_A;
        if (prof >= nProf * 3 / 8) return SPR_B;
        return SPR_C;
    }

    private Color corAlien(int prof, int nProf, int energia) {
        float perigoPct = prof < nProf / 4 ? 0.85f : prof < nProf / 2 ? 0.4f : 0f;
        int r  = (int)(C_ALIEN_NORM.getRed()   + (C_ALIEN_ALERT.getRed()   - C_ALIEN_NORM.getRed())   * perigoPct);
        int gv = (int)(C_ALIEN_NORM.getGreen() + (C_ALIEN_ALERT.getGreen() - C_ALIEN_NORM.getGreen()) * perigoPct);
        int b  = (int)(C_ALIEN_NORM.getBlue()  + (C_ALIEN_ALERT.getBlue()  - C_ALIEN_NORM.getBlue())  * perigoPct);
        float brilho = Math.max(0.35f, Math.min(1f, 0.35f + 0.65f * (energia - 10f) / 89f));
        return new Color(Math.min(255,(int)(r*brilho)), Math.min(255,(int)(gv*brilho)), Math.min(255,(int)(b*brilho)));
    }

    private void desenharAlien(Graphics2D g2, int cx, int cy, int cW, int cH,
                                int prof, int nProf, int energia, int px) {
        boolean[][] spr = sprParaProf(prof, nProf);
        int sprDim = 8 * px;
        int sx = cx + (cW - sprDim) / 2;
        int sy = cy + 2;
        g2.setColor(corAlien(prof, nProf, energia));
        for (int r = 0; r < spr.length; r++)
            for (int c = 0; c < spr[r].length; c++)
                if (spr[r][c]) g2.fillRect(sx + c*px, sy + r*px, px, px);

        // Energia
        if (cH >= 16) {
            int fontSize = Math.max(9, Math.min(14, cH / 2));
            g2.setFont(new Font("Courier New", Font.BOLD, fontSize));
            g2.setColor(C_ENERGY_TXT);
            String txt = String.valueOf(energia);
            FontMetrics fm = g2.getFontMetrics();
            int fy = cy + cH - 2;
            // Se o sprite (sy + 8*px) encostar muito no texto, sobrepomos um pouco
            g2.drawString(txt, cx + (cW - fm.stringWidth(txt)) / 2, fy);
        }
    }

    private void desenharSpriteFlash(Graphics2D g2, int cx, int cy, int cW, int cH,
                                      int prof, int nProf, int px) {
        boolean[][] spr = sprParaProf(prof, nProf);
        int sprDim = 8 * px;
        int sx = cx + (cW - sprDim) / 2;
        int sy = cy + 2;
        g2.setColor(Color.WHITE);
        for (int r = 0; r < spr.length; r++)
            for (int c = 0; c < spr[r].length; c++)
                if (spr[r][c]) g2.fillRect(sx + c*px, sy + r*px, px, px);
    }

    private void desenharExplosao(Graphics2D g2, int cx, int cy, int cW, int cH) {
        int mx = cx + cW / 2, my = cy + cH / 2;
        g2.setColor(new Color(255, 140, 0));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(mx-10, my, mx+10, my); g2.drawLine(mx, my-10, mx, my+10);
        g2.drawLine(mx-7, my-7, mx+7, my+7); g2.drawLine(mx-7, my+7, mx+7, my-7);
        g2.setColor(Color.WHITE); g2.fillRect(mx-3, my-3, 6, 6);
        g2.setStroke(new BasicStroke(1f));
    }

    // ─── Power-ups ───

    private void desenharPowerUpsNaTela(Graphics2D g2, List<PowerUp> powerUps,
                                         int nProf, int cW, int cH) {
        long fase = (System.currentTimeMillis() / 420) % 2;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (PowerUp pu : powerUps) {
            int prof = pu.getProfundidade();
            if (prof < 0 || prof >= nProf) continue;

            int sr = (nProf - 1) - prof;
            int x  = MARGIN_L + pu.getRota() * cW;
            int y  = MARGIN_T + sr * cH;

            Color cor = pu.getTipo().cor;
            g2.setColor(new Color(0, 0, 0, fase == 0 ? 170 : 200));
            g2.fillRoundRect(x+4, y+3, cW-8, cH-6, 6, 6);
            g2.setColor(fase == 0 ? cor : cor.brighter());
            g2.setStroke(new BasicStroke(fase == 0 ? 1.5f : 2f));
            g2.drawRoundRect(x+4, y+3, cW-8, cH-6, 6, 6);

            String id = pu.getTipo().id;
            int fontSize = Math.max(7, Math.min(10, cH / 4));
            g2.setFont(new Font("Courier New", Font.BOLD, fontSize));
            g2.setColor(cor.brighter());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(id, x + (cW - fm.stringWidth(id)) / 2,
                y + (cH + fm.getAscent() - fm.getDescent()) / 2);
            g2.setStroke(new BasicStroke(1f));
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    // ─── Canhão — empilha TODOS os efeitos visuais dos buffs ativos ───

    private void desenharCanhao(Graphics2D g2, int rotaNave, int nProf,
                                  int cW, int cH, int px, Jogo jogo) {
        java.util.List<PowerUp.Tipo> buffs = jogo.getBuffsVisuaisAtivos();

        // ── Cor do canhão: média das cores de todos os buffs (ou verde padrão) ──
        Color corCanhao = C_SHIP_DEF;
        if (!buffs.isEmpty()) {
            int r = 0, gv = 0, b = 0;
            for (PowerUp.Tipo t : buffs) {
                r += t.cor.getRed(); gv += t.cor.getGreen(); b += t.cor.getBlue();
            }
            int n = buffs.size();
            corCanhao = new Color(Math.min(255, r / n), Math.min(255, gv / n), Math.min(255, b / n));
        }

        int sprW = CANNON_UP[0].length * px;
        int sprH = CANNON_UP.length    * px;
        int baseY = MARGIN_T + nProf * cH;
        int cx = MARGIN_L + rotaNave * cW + (cW - sprW) / 2;
        int cy = baseY + SHIP_GAP;

        // ── Glow: quanto mais buffs, maior o glow ──
        if (!buffs.isEmpty()) {
            int glowR = 8 + buffs.size() * 6;
            g2.setColor(new Color(corCanhao.getRed(), corCanhao.getGreen(),
                corCanhao.getBlue(), 28));
            g2.fillOval(cx - glowR, cy - glowR / 2, sprW + glowR * 2, sprH + glowR);
        }

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // ── Efeitos visuais em camadas ──
        for (PowerUp.Tipo buff : buffs) {
            if (buff == PowerUp.Tipo.OVERDRIVE) {
                int bx = cx + 4*px + px/2;
                Color[] chamas = {new Color(255,255,100), new Color(255,165,0), new Color(220,50,0)};
                for (int i = 0; i < 3; i++) {
                    g2.setColor(chamas[i]);
                    g2.fillRect(bx-2, cy-(i+1)*5, 5, 4);
                }
            } else if (buff == PowerUp.Tipo.ESCUDO) {
                g2.setColor(new Color(60, 145, 255, 190));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawArc(cx-9, cy-19, sprW+18, 30, 0, 180);
                g2.setStroke(new BasicStroke(1f));
            } else if (buff == PowerUp.Tipo.PERFURADOR) {
                g2.setColor(buff.cor);
                g2.fillRect(cx + 4*px, cy-16, px, 16);
            } else if (buff == PowerUp.Tipo.DISPARO_DUPLO) {
                g2.setColor(buff.cor);
                g2.fillRect(cx-5, cy+3, px, px*3);
                g2.fillRect(cx+sprW+2, cy+3, px, px*3);
            } else if (buff == PowerUp.Tipo.TURBO) {
                for (int i = 0; i < 4; i++) {
                    int alfa = 200 - i*40;
                    g2.setColor(new Color(buff.cor.getRed(), buff.cor.getGreen(),
                        buff.cor.getBlue(), alfa));
                    g2.fillRect(cx-8-i*3, cy+6+i*4, 8-i, 2);
                    g2.fillRect(cx+sprW+2+i*2, cy+6+i*4, 8-i, 2);
                }
            }
        }

        g2.setStroke(new BasicStroke(1f));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        // Sprite principal
        for (int r = 0; r < CANNON_UP.length; r++)
            for (int c = 0; c < CANNON_UP[r].length; c++)
                if (CANNON_UP[r][c]) {
                    g2.setColor(corCanhao);
                    g2.fillRect(cx + c*px, cy + r*px, px, px);
                }

        // Rótulo/label abaixo
        int lblFontSize = Math.max(7, Math.min(9, cW / 12));
        g2.setFont(new Font("Courier New", Font.BOLD, lblFontSize));
        g2.setColor(corCanhao);
        FontMetrics fm = g2.getFontMetrics();
        String lbl;
        if (buffs.isEmpty()) {
            lbl = "NAVE";
        } else if (buffs.size() == 1) {
            lbl = buffs.get(0).id;
        } else {
            StringBuilder sb = new StringBuilder();
            for (PowerUp.Tipo t : buffs) { if (sb.length() > 0) sb.append("+"); sb.append(t.id); }
            lbl = sb.toString();
        }
        g2.drawString(lbl, cx + (sprW - fm.stringWidth(lbl)) / 2, cy + sprH + 10);
    }

    // ─── Laser e efeitos ───

    private void desenharLaser(Graphics2D g2, int rota, int prof, int nProf,
                                 int cW, int cH) {
        int lx      = MARGIN_L + rota * cW + cW / 2;
        int sr      = (nProf - 1) - prof;
        int targetY = MARGIN_T + sr * cH + cH / 2;
        int baseY   = MARGIN_T + nProf * cH;
        int canTopY = baseY + SHIP_GAP;

        g2.setColor(new Color(255, 255, 200, 55));
        for (int dx = -3; dx <= 3; dx++) g2.drawLine(lx+dx, targetY, lx+dx, canTopY);
        g2.setColor(C_LASER);
        g2.fillRect(lx-1, targetY, 3, canTopY - targetY);
    }

    private void desenharRotulos(Graphics2D g2, int nRotas, int cW) {
        int fontSize = Math.max(7, Math.min(9, cW / 12));
        g2.setFont(new Font("Courier New", Font.BOLD, fontSize));
        g2.setColor(C_ROUTE_LBL);
        FontMetrics fm = g2.getFontMetrics();
        for (int r = 0; r < nRotas; r++) {
            String lbl = "R" + r;
            int x = MARGIN_L + r * cW + (cW - fm.stringWidth(lbl)) / 2;
            g2.drawString(lbl, x, MARGIN_T - 8);
        }
    }

    private void desenharScanlines(Graphics2D g2) {
        g2.setColor(C_SCANLINE);
        for (int y = 0; y < getHeight(); y += 3) g2.drawLine(0, y, getWidth(), y);
    }

    @Override
    public Dimension getPreferredSize() {
        // Tamanho inicial razoável baseado na tela disponível
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = Math.min(700, (int)(screen.width  * 0.62));
        int h = Math.min(560, (int)(screen.height * 0.62));
        return new Dimension(w, h);
    }
}
