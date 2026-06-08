import javax.swing.*;
import java.awt.*;

/**
 * Painel superior de informações com visual arcade retrô.
 *
 * Estilo inspirado no HUD original do Space Invaders:
 *   - Fundo preto
 *   - "SCORE / HI-SCORE / ROUND" em letras brancas monoespaçadas
 *   - Vidas representadas como mini-canhões pixel art
 *   - Linha de indicadores (nave, invasores, eliminados)
 *   - Barra de progresso de rodadas em verde retrô
 *   - Mensagem de ação em fonte de terminal
 */
public class PainelInfo extends JPanel {

    // ── Paleta arcade retrô ──
    private static final Color C_BG         = Color.BLACK;
    private static final Color C_SCORE_LBL  = new Color(100, 100, 100); // texto "SCORE" cinza
    private static final Color C_SCORE_VAL  = Color.WHITE;              // números brancos
    private static final Color C_HISCORE    = new Color(220, 160, 0);   // HI-SCORE amarelo-dourado
    private static final Color C_ROUND      = new Color(0,  200, 255);  // rodada azul cyan
    private static final Color C_SPACER     = new Color(35,  35,  35);  // separador
    private static final Color C_INFO       = new Color(180, 210, 180); // texto de info
    private static final Color C_BARRA_BG   = new Color(15,  30,  15);  // fundo da barra
    private static final Color C_BARRA_FG   = new Color(0,  210,  0);   // barra verde
    private static final Color C_MSG_OK     = new Color(0,  230,  80);  // mensagem normal
    private static final Color C_MSG_ALERTA = new Color(255, 60,  60);  // mensagem de perigo
    private static final Color C_SHIP_MINI  = new Color(0,  255,   0);  // mini-canhão

    // Sprite do mini-canhão usado para indicar "vidas" (decorativo)
    private static final boolean T = true, F = false;
    private static final boolean[][] MINI_CANNON = {
        {F,T,F}, {T,T,T}, {T,T,T}
    };

    // Referência à janela principal
    private JanelaJogo janela;

    // Labels dinâmicas
    private JLabel       lblScoreVal;
    private JLabel       lblHiScoreVal;
    private JLabel       lblRound;
    private JLabel       lblNave;
    private JLabel       lblInvasores;
    private JLabel       lblEliminados;
    private JLabel       lblMensagem;
    private JLabel       lblBuffs;
    private JLabel       lblXP;         // XP total permanente
    private JProgressBar barraRodada;
    private JPanel       painelVidas;

    // Hi-Score da sessão (atualizado automaticamente)
    private int hiScore = 0;

    /**
     * Cria o painel de informações retrô.
     *
     * @param janela Referência à janela principal do jogo.
     */
    public PainelInfo(JanelaJogo janela) {
        this.janela = janela;
        configurarLayout();
    }

    private void configurarLayout() {
        setBackground(C_BG);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C_SPACER));

        // ── Linha 1: SCORE / HI-SCORE / ROUND ──
        JPanel linhaScore = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 6));
        linhaScore.setBackground(C_BG);

        // SCORE — captura o label de valor ANTES de adicionar ao painel
        lblScoreVal   = new JLabel("00000", SwingConstants.CENTER);
        linhaScore.add(montarBlocoScore("SCORE", C_SCORE_LBL, lblScoreVal));

        // HI-SCORE
        lblHiScoreVal = new JLabel("00000", SwingConstants.CENTER);
        linhaScore.add(montarBlocoScore("HI-SCORE", C_HISCORE, lblHiScoreVal));

        // ROUND
        lblRound      = new JLabel("01 / 25", SwingConstants.CENTER);
        linhaScore.add(montarBlocoScore("ROUND", C_ROUND, lblRound));

        // XP permanente
        lblXP = new JLabel("0", SwingConstants.CENTER);
        linhaScore.add(montarBlocoScore("★ XP", new Color(255, 200, 0), lblXP));

        add(linhaScore, BorderLayout.NORTH);

        // ── Linha 2: info de estado + vidas ──
        JPanel linhaInfo = new JPanel(new BorderLayout(0, 0));
        linhaInfo.setBackground(C_BG);

        JPanel statsLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 2));
        statsLeft.setBackground(C_BG);

        lblNave        = criarLabel("NAVE: ROTA 0");
        lblInvasores   = criarLabel("INVASORES: 00");
        lblEliminados  = criarLabel("ELIMINADOS: 00");

        statsLeft.add(lblNave);
        statsLeft.add(sep());
        statsLeft.add(lblInvasores);
        statsLeft.add(sep());
        statsLeft.add(lblEliminados);
        linhaInfo.add(statsLeft, BorderLayout.CENTER);

        // Mini-canhões (vidas decorativas)
        painelVidas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        painelVidas.setBackground(C_BG);
        for (int i = 0; i < 3; i++) {
            painelVidas.add(criarMiniCanhao());
        }
        JLabel lblVidasTxt = new JLabel("VIDAS  ");
        lblVidasTxt.setFont(new Font("Courier New", Font.BOLD, 10));
        lblVidasTxt.setForeground(new Color(100, 100, 100));
        painelVidas.add(lblVidasTxt);
        linhaInfo.add(painelVidas, BorderLayout.EAST);

        add(linhaInfo, BorderLayout.CENTER);

        // ── Linha 3: barra de progresso + mensagem ──
        barraRodada = new JProgressBar(0, Jogo.RODADAS_PARA_VENCER);
        barraRodada.setValue(1);
        barraRodada.setStringPainted(false);
        barraRodada.setBackground(C_BARRA_BG);
        barraRodada.setForeground(C_BARRA_FG);
        barraRodada.setBorderPainted(false);
        barraRodada.setPreferredSize(new Dimension(0, 4));

        lblMensagem = new JLabel("  » Missão iniciada! Defenda a Terra!");
        lblMensagem.setFont(new Font("Courier New", Font.PLAIN, 11));
        lblMensagem.setForeground(C_MSG_OK);
        lblMensagem.setBorder(BorderFactory.createEmptyBorder(1, 10, 5, 0));

        lblBuffs = new JLabel("  ");
        lblBuffs.setFont(new Font("Courier New", Font.BOLD, 10));
        lblBuffs.setForeground(new Color(0, 200, 230));
        lblBuffs.setBorder(BorderFactory.createEmptyBorder(0, 10, 4, 0));

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(C_BG);
        rodape.add(barraRodada,  BorderLayout.NORTH);
        rodape.add(lblMensagem,  BorderLayout.CENTER);
        rodape.add(lblBuffs,     BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
    }

    /**
     * Monta um bloco "RÓTULO / VALOR" para o HUD superior.
     * O JLabel de valor é passado externamente para facilitar atualizações.
     */
    private JPanel montarBlocoScore(String rotulo, Color corRotulo, JLabel valorLabel) {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(C_BG);

        JLabel lbl = new JLabel(rotulo, SwingConstants.CENTER);
        lbl.setFont(new Font("Courier New", Font.BOLD, 10));
        lbl.setForeground(corRotulo);

        valorLabel.setFont(new Font("Courier New", Font.BOLD, 18));
        valorLabel.setForeground(C_SCORE_VAL);

        p.add(lbl,        BorderLayout.NORTH);
        p.add(valorLabel, BorderLayout.CENTER);
        return p;
    }

    /**
     * Cria um JLabel estilizado com fonte de terminal verde-esbranquiçado.
     */
    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Courier New", Font.BOLD, 11));
        lbl.setForeground(C_INFO);
        return lbl;
    }

    /**
     * Cria um separador " · " entre os indicadores de status.
     */
    private JLabel sep() {
        JLabel s = new JLabel("·");
        s.setForeground(C_SPACER);
        return s;
    }

    /**
     * Cria um componente que exibe um mini-canhão pixel art (indicador de vida).
     */
    private JComponent criarMiniCanhao() {
        return new JComponent() {
            private static final int MX = 2; // macro pixel size para mini-canhão

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(C_SHIP_MINI);
                for (int r = 0; r < MINI_CANNON.length; r++) {
                    for (int c = 0; c < MINI_CANNON[r].length; c++) {
                        if (MINI_CANNON[r][c]) {
                            g.fillRect(c * MX, r * MX, MX, MX);
                        }
                    }
                }
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(MINI_CANNON[0].length * 2 + 2, MINI_CANNON.length * 2 + 2);
            }
        };
    }

    /**
     * Atualiza todas as labels com o estado atual do jogo.
     * Deve ser chamado após qualquer mudança de estado.
     */
    public void atualizar() {
        Jogo         jogo  = janela.getJogo();
        CampoBatalha campo = jogo.getCampo();

        int eliminados = campo.getInvasoresEliminados();
        int invasores  = campo.contarInvasoresRecursivo(0, 0);

        // Atualiza hi-score (baseado em invasores eliminados × 10)
        int score = eliminados * 10;
        if (score > hiScore) hiScore = score;

        // Score e HI-SCORE no estilo arcade (5 dígitos com zeros à esquerda)
        lblScoreVal.setText  (String.format("%05d", score));
        lblHiScoreVal.setText(String.format("%05d", hiScore));
        lblRound.setText     (String.format("%02d / %02d", jogo.getRodada(), Jogo.RODADAS_PARA_VENCER));

        lblNave.setText      ("NAVE: ROTA " + jogo.getNave().getLinha());
        lblInvasores.setText ("INVASORES: " + String.format("%02d", invasores));
        lblEliminados.setText("ELIMINADOS: " + String.format("%02d", eliminados));
        lblXP.setText        (String.valueOf(Progressao.getInstance().getXP()));

        // Atualiza a exibição de vidas
        painelVidas.removeAll();
        for (int i = 0; i < jogo.getVidas(); i++) {
            painelVidas.add(criarMiniCanhao());
        }
        JLabel lblVidasTxt = new JLabel("VIDAS  ");
        lblVidasTxt.setFont(new Font("Courier New", Font.BOLD, 10));
        lblVidasTxt.setForeground(new Color(100, 100, 100));
        painelVidas.add(lblVidasTxt);
        painelVidas.revalidate();
        painelVidas.repaint();

        barraRodada.setValue(Math.min(jogo.getRodada(), Jogo.RODADAS_PARA_VENCER));

        // Mensagem com cor de alerta se mencionar derrota/perigo
        String msg = jogo.getUltimaMensagem();
        lblMensagem.setText("  » " + msg);
        boolean alerta = msg.contains("BASE")   || msg.contains("DERROTA")
                      || msg.contains("tomado") || msg.contains("invadida");
        lblMensagem.setForeground(alerta ? C_MSG_ALERTA : C_MSG_OK);

        // Linha de status dos buffs e power-ups caindo
        StringBuilder buffStr = new StringBuilder("  ");
        for (PowerUp b : jogo.getBuffsAtivos()) {
            if (b.isBuffAtivo()) {
                buffStr.append("[").append(b.getTipo().id);
                if (b.getDuracaoRestante() > 0) buffStr.append(" ").append(b.getDuracaoRestante());
                buffStr.append("] ");
            }
        }
        for (PowerUp pu : jogo.getPowerUpsNaTela()) {
            buffStr.append("↓R").append(pu.getRota()).append(":").append(pu.getTipo().id).append(" ");
        }
        lblBuffs.setText(buffStr.length() > 2 ? buffStr.toString() : "  Sem buffs ativos");
        lblBuffs.setForeground(buffStr.length() > 2 ? new Color(0, 200, 230) : new Color(40, 60, 40));
    }
}
