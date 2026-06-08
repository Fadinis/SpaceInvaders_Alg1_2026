import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Diálogo da Árvore de Habilidades com visual arcade retrô.
 *
 * Exibe 8 habilidades em 3 tiers com:
 *   - Linhas de conexão mostrando pré-requisitos
 *   - Cards coloridos por estado (bloqueado, disponível, comprado)
 *   - Botão de compra integrado em cada card
 *   - XP disponível no topo
 *
 * A janela atualiza automaticamente após cada compra para refletir
 * o novo estado de XP e habilidades desbloqueáveis.
 */
public class ArvoreHabilidades extends JDialog {

    // ─── Paleta arcade ───
    private static final Color C_BG          = new Color(5, 8, 5);
    private static final Color C_TITULO      = new Color(0, 230, 80);
    private static final Color C_XP          = new Color(255, 230, 0);
    private static final Color C_COMPRADO    = new Color(0, 180, 60);
    private static final Color C_DISPONIVEL  = new Color(0, 120, 200);
    private static final Color C_BLOQUEADO   = new Color(40, 40, 40);
    private static final Color C_LINHA_PRE   = new Color(40, 80, 40);
    private static final Color C_TIER_LBL    = new Color(80, 100, 80);

    // ─── Dimensões dos cards ───
    private static final int CARD_W = 185;
    private static final int CARD_H = 90;
    private static final int COL_GAP = 20;
    private static final int ROW_GAP = 50; // espaço entre tier (para linhas)
    private static final int TIER_H  = CARD_H + ROW_GAP;

    // ─── Layout: 3 colunas ───
    // Col 0: TIRO_REFORCADO, ARTILHEIRO, PERFURADOR_PASSIVO
    // Col 1: ESCUDO_INICIAL, ESCUDO_DUPLO, COMANDO_SUPREMO
    // Col 2: CACADOR, RADAR, (vazio)

    private static final Habilidade[][] GRADE = {
        { Habilidade.TIRO_REFORCADO,    Habilidade.ARTILHEIRO,  Habilidade.PERFURADOR_PASSIVO },
        { Habilidade.ESCUDO_INICIAL,    Habilidade.ESCUDO_DUPLO, Habilidade.COMANDO_SUPREMO   },
        { Habilidade.CACADOR,           Habilidade.RADAR,        null                          }
    };

    private JLabel      lblXP;
    private JButton[][] botoes;

    public ArvoreHabilidades(JFrame parent) {
        super(parent, "Árvore de Habilidades", true);
        setBackground(C_BG);
        configurarUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void configurarUI() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(C_BG);

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(new Color(0, 20, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, C_COMPRADO),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JLabel lblTitulo = new JLabel("★  ÁRVORE DE HABILIDADES");
        lblTitulo.setFont(new Font("Courier New", Font.BOLD, 16));
        lblTitulo.setForeground(C_TITULO);

        lblXP = new JLabel();
        lblXP.setFont(new Font("Courier New", Font.BOLD, 14));
        lblXP.setForeground(C_XP);
        atualizarXPLabel();

        header.add(lblTitulo, BorderLayout.WEST);
        header.add(lblXP,     BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Painel principal com árvore desenhada ──
        int painelW = 3 * CARD_W + 2 * COL_GAP + 60;
        int painelH = 3 * TIER_H + 40;

        JPanel arvore = new JPanel(null) { // layout absoluto
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                desenharLinhas((Graphics2D) g);
            }
        };
        arvore.setBackground(C_BG);
        arvore.setPreferredSize(new Dimension(painelW, painelH));

        // ── Criar cards ──
        botoes = new JButton[3][3];
        for (int col = 0; col < 3; col++) {
            for (int tier = 0; tier < 3; tier++) {
                Habilidade hab = GRADE[col][tier];
                if (hab == null) continue;

                int x = 20 + col * (CARD_W + COL_GAP);
                int y = 20 + tier * TIER_H;

                JPanel card = criarCard(hab, x, y, col, tier);
                arvore.add(card);
            }
        }

        JScrollPane scroll = new JScrollPane(arvore,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(C_BG);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        // ── Rodapé ──
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        footer.setBackground(C_BG);
        footer.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, C_LINHA_PRE));

        JLabel legenda = new JLabel(
            "  ■ Comprado   ■ Disponível   ■ Bloqueado   |   XP não gasto NUNCA se perde.");
        legenda.setFont(new Font("Courier New", Font.PLAIN, 10));
        legenda.setForeground(C_TIER_LBL);

        BotaoEspacial btnFechar = new BotaoEspacial("  Fechar [Esc]  ");
        btnFechar.addActionListener(e -> dispose());

        footer.add(legenda);
        footer.add(Box.createHorizontalStrut(30));
        footer.add(btnFechar);
        add(footer, BorderLayout.SOUTH);

        // Fechar com Esc
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    /**
     * Cria o card visual de uma habilidade com botão de compra integrado.
     */
    private JPanel criarCard(Habilidade hab, int x, int y, int col, int tier) {
        Progressao prog = Progressao.getInstance();

        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

                boolean comprado   = prog.isHabilidadeAtiva(hab);
                boolean disponivel = prog.podeComprar(hab);
                boolean prereqOk   = prog.prereqAtendidos(hab);

                Color bordaCor = comprado   ? C_COMPRADO
                               : disponivel ? C_DISPONIVEL
                               : prereqOk   ? new Color(60, 80, 60)
                               : C_BLOQUEADO;
                Color bgCor = new Color(
                    bordaCor.getRed() / 10,
                    bordaCor.getGreen() / 10,
                    bordaCor.getBlue() / 10
                );

                RoundRectangle2D rect = new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, 10, 10);
                g2.setColor(bgCor);
                g2.fill(rect);
                g2.setColor(bordaCor);
                g2.setStroke(new BasicStroke(comprado ? 2f : 1.5f));
                g2.draw(rect);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(8, 10, 6, 10));
        card.setBounds(x, y, CARD_W, CARD_H);

        // Nome
        JLabel nome = new JLabel(hab.nome, SwingConstants.LEFT);
        nome.setFont(new Font("Courier New", Font.BOLD, 11));
        boolean comprado = prog.isHabilidadeAtiva(hab);
        nome.setForeground(comprado ? C_COMPRADO : new Color(200, 210, 200));

        // Descrição (truncada)
        String desc = hab.descricao;
        if (desc.length() > 60) desc = desc.substring(0, 57) + "…";
        JLabel descLabel = new JLabel("<html><small>" + desc + "</small></html>");
        descLabel.setFont(new Font("Courier New", Font.PLAIN, 9));
        descLabel.setForeground(new Color(120, 140, 120));
        descLabel.setToolTipText("<html><b>" + hab.nome + "</b><br>" + hab.descricao + "</html>");

        // Botão de compra
        JButton btn;
        if (comprado) {
            btn = new JButton("✓ ATIVO");
            btn.setEnabled(false);
            btn.setForeground(C_COMPRADO);
        } else if (prog.podeComprar(hab)) {
            btn = new JButton("⭐ Comprar " + hab.custo + " XP");
            btn.setForeground(C_XP);
            btn.addActionListener(e -> {
                if (Progressao.getInstance().comprarHabilidade(hab)) {
                    atualizarTudo();
                }
            });
        } else if (prog.prereqAtendidos(hab)) {
            btn = new JButton("XP insuf. (" + hab.custo + " XP)");
            btn.setEnabled(false);
            btn.setForeground(new Color(140, 120, 60));
        } else {
            StringBuilder prereqStr = new StringBuilder("Requer: ");
            for (Habilidade pre : hab.prerequisitos) prereqStr.append(pre.nome).append(" ");
            btn = new JButton("<html><small>" + prereqStr + "</small></html>");
            btn.setEnabled(false);
            btn.setForeground(new Color(80, 80, 80));
        }

        estilizarBotaoCard(btn, comprado);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(nome, BorderLayout.WEST);

        JLabel tierBadge = new JLabel("T" + hab.getTier(), SwingConstants.RIGHT);
        tierBadge.setFont(new Font("Courier New", Font.BOLD, 9));
        tierBadge.setForeground(C_TIER_LBL);
        topo.add(tierBadge, BorderLayout.EAST);

        card.add(topo,      BorderLayout.NORTH);
        card.add(descLabel, BorderLayout.CENTER);
        card.add(btn,       BorderLayout.SOUTH);

        if (botoes != null) botoes[col][tier] = btn;
        return card;
    }

    /** Estiliza botões de compra com tema arcade. */
    private void estilizarBotaoCard(JButton btn, boolean comprado) {
        btn.setBackground(new Color(5, 15, 5));
        btn.setFont(new Font("Courier New", Font.BOLD, 10));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                comprado ? C_COMPRADO : new Color(40, 60, 40), 1),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Desenha as linhas de conexão entre habilidades e pré-requisitos.
     * Chamado no paintComponent do painel da árvore.
     */
    private void desenharLinhas(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mapeia cada habilidade para seu centro inferior / superior
        // (col, tier) → (x central, y inferior do card de origem, y superior do destino)
        for (int col = 0; col < 3; col++) {
            for (int tier = 0; tier < 2; tier++) {
                Habilidade acima = GRADE[col][tier];
                Habilidade abaixo = GRADE[col][tier + 1];
                if (acima == null || abaixo == null) continue;

                // Verifica se "abaixo" requer "acima" como pré-requisito
                boolean conexao = false;
                for (Habilidade pre : abaixo.prerequisitos) {
                    if (pre == acima) { conexao = true; break; }
                }
                if (!conexao) continue;

                boolean preComprado = Progressao.getInstance().isHabilidadeAtiva(acima);
                g2.setColor(preComprado ? new Color(0, 120, 40) : C_LINHA_PRE);
                g2.setStroke(new java.awt.BasicStroke(preComprado ? 2f : 1f,
                    java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));

                int cx = 20 + col * (CARD_W + COL_GAP) + CARD_W / 2;
                int y1 = 20 + tier * TIER_H + CARD_H;       // fundo do card acima
                int y2 = 20 + (tier + 1) * TIER_H;           // topo do card abaixo
                g2.drawLine(cx, y1, cx, y2);
            }
        }

        // Linha especial: ESCUDO_DUPLO + RADAR → COMANDO_SUPREMO
        // Col 1, tier 1 → Col 1, tier 2  (já coberto acima)
        // Col 2, tier 1 (RADAR) → Col 1, tier 2 (COMANDO_SUPREMO) : diagonal
        boolean radComprado = Progressao.getInstance().isHabilidadeAtiva(Habilidade.RADAR);
        g2.setColor(radComprado ? new Color(0, 120, 40) : C_LINHA_PRE);
        g2.setStroke(new java.awt.BasicStroke(radComprado ? 2f : 1f,
            java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));

        int xRadar    = 20 + 2 * (CARD_W + COL_GAP) + CARD_W / 2; // col 2, fundo tier 1
        int yOrigemR  = 20 + TIER_H + CARD_H;
        int xComando  = 20 + 1 * (CARD_W + COL_GAP) + CARD_W / 2; // col 1, topo tier 2
        int yDestinoC = 20 + 2 * TIER_H;

        g2.drawLine(xRadar, yOrigemR, xComando, yDestinoC);
    }

    private void atualizarXPLabel() {
        lblXP.setText("XP: " + Progressao.getInstance().getXP() + "  ");
    }

    /**
     * Reconstrói a árvore inteira para refletir o estado atual.
     * Chamado após cada compra bem-sucedida.
     */
    private void atualizarTudo() {
        atualizarXPLabel();
        // Fecha e reabre o diálogo para reconstruir os cards
        // (mais simples que atualizar cada componente individualmente)
        dispose();
        ArvoreHabilidades nova = new ArvoreHabilidades(
            (JFrame) getOwner());
        nova.setVisible(true);
    }
}
