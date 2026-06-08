import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Janela principal do jogo Space Invaders – Algorithmic Defense.
 *
 * Responsabilidades:
 *   - Montar o layout: PainelInfo (topo) + PainelCampo (centro) + PainelControles (base)
 *   - Gerenciar atalhos de teclado (orientação VERTICAL: A/D para mover, W/Espaço para atirar)
 *   - Auto-avançar a rodada após ataques e uso de módulos (~800ms de delay)
 *   - Bloquear ações enquanto o avanço automático está pendente
 *   - Exibir a TelaFinal ao encerrar a partida
 *   - Reiniciar o jogo quando solicitado
 */
public class JanelaJogo extends JFrame {

    private static final Color COR_FUNDO = Color.BLACK;

    // ─── Componentes do jogo ───
    private Jogo            jogo;
    private PainelCampo     painelCampo;
    private PainelInfo      painelInfo;
    private PainelControles painelControles;

    /** Timer de animação pulsante para power-ups (repaint visual). */
    private javax.swing.Timer timerPulse;

    /**
     * Timer de queda dos power-ups — INDEPENDENTE das rodadas.
     * Dispara a cada 2 000ms e move todos os itens um passo para baixo.
     * Dessa forma o jogador pode disparar quantas vezes quiser sem que
     * o power-up desça mais rápido.
     */
    private javax.swing.Timer timerQuedaPowerUp;

    /** Timer iniciado após ações relevantes para avançar a rodada automaticamente. */
    private javax.swing.Timer timerAutoRodada;

    /**
     * Indica que o avanço automático está pendente.
     * Ações de ataque/módulo são bloqueadas durante esse período.
     */
    private boolean aguardandoRodada = false;

    // ─── Construção ───

    /**
     * Cria a janela principal, inicializa uma nova partida e exibe.
     */
    public JanelaJogo() {
        jogo = new Jogo();
        configurarJanela();
        configurarTeclas();
        atualizarTudo();
        setVisible(true);
    }

    // ─────────────── Configuração da janela ───────────────

    private void configurarJanela() {
        setTitle("Space Invaders – Algorithmic Defense  |  Algoritmos 1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true); // responsívo — o grid se ajusta ao tamanho da janela
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout());

        painelInfo      = new PainelInfo(this);
        painelCampo     = new PainelCampo(this);
        painelControles = new PainelControles(this);

        // Painel central com margem pequena ao redor do grid
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(COR_FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));
        centro.add(painelCampo, BorderLayout.CENTER);

        add(painelInfo,      BorderLayout.NORTH);
        add(centro,          BorderLayout.CENTER);
        add(painelControles, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(560, 620));
        setLocationRelativeTo(null);

        // Timer de animação visual para power-ups pulsantes (400ms)
        timerPulse = new javax.swing.Timer(400, e -> painelCampo.repaint());
        timerPulse.start();

        // Timer de queda independente dos power-ups (1200ms por passo - mais rápido)
        timerQuedaPowerUp = new javax.swing.Timer(1200, e -> {
            if (jogo.isJogoAtivo()) {
                String msg = jogo.avancarQuedaPowerUps();
                atualizarTudo();
                // Se coletou, a mensagem já foi atualizada em atualizarTudo()
            }
        });
        timerQuedaPowerUp.start();
    }

    // ─────────────── Atalhos de teclado ───────────────

    /**
     * Configura os atalhos de teclado para o layout VERTICAL:
     *
     *   A / ← → Mover nave para a ESQUERDA (rota anterior)
     *   D / → → Mover nave para a DIREITA  (próxima rota)
     *   W / ↑ / Espaço → ATIRAR (tiro para cima)
     *   Enter → Avanço MANUAL de rodada (cancela timer automático)
     *   1–6   → Módulos especiais
     *   E     → Estatísticas
     *   Esc   → Sair
     */
    private void configurarTeclas() {
        JPanel root = (JPanel) getContentPane();
        root.setFocusable(true);

        InputMap  im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        // ── Movimento da nave (horizontal) ──
        im.put(KeyStroke.getKeyStroke("A"),     "cima");
        im.put(KeyStroke.getKeyStroke("LEFT"),  "cima");
        am.put("cima",  acao(() -> executarAcao("cima")));

        im.put(KeyStroke.getKeyStroke("D"),     "baixo");
        im.put(KeyStroke.getKeyStroke("RIGHT"), "baixo");
        am.put("baixo", acao(() -> executarAcao("baixo")));

        // ── Tiro (para cima) ──
        im.put(KeyStroke.getKeyStroke("W"),     "atacar");
        im.put(KeyStroke.getKeyStroke("UP"),    "atacar");
        im.put(KeyStroke.getKeyStroke("SPACE"), "atacar");
        am.put("atacar", acao(() -> executarAcao("atacar")));

        // ── Avanço manual de rodada (override do timer) ──
        im.put(KeyStroke.getKeyStroke("ENTER"), "rodada");
        am.put("rodada", acao(() -> executarAcao("rodada")));

        // ── Estatísticas e sair ──
        im.put(KeyStroke.getKeyStroke("E"),      "stats");
        am.put("stats", acao(() -> executarAcao("stats")));

        im.put(KeyStroke.getKeyStroke("T"),      "arvore");
        am.put("arvore", acao(() -> executarAcao("arvore")));

        im.put(KeyStroke.getKeyStroke("ESCAPE"), "sair");
        am.put("sair",  acao(() -> executarAcao("sair")));

        // ── Módulos especiais (teclas 1–6) ──
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            String chave = "modulo" + idx;
            im.put(KeyStroke.getKeyStroke(String.valueOf(i + 1)), chave);
            am.put(chave, acao(() -> executarAcao("modulo" + idx)));
        }
    }

    /** Cria um AbstractAction que delega para um Runnable. */
    private AbstractAction acao(Runnable r) {
        return new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
    }

    // ─────────────── Despacho central de ações ───────────────

    /**
     * Recebe um identificador de ação e executa a lógica correspondente.
     * Chamado pelos botões do PainelControles e pelos atalhos de teclado.
     *
     * Ações impactantes (atacar, módulo): avançam a rodada automaticamente após
     * ~800ms para criar o ritmo de jogo contínuo.
     *
     * @param tipo Identificador: "cima", "baixo", "atacar", "rodada",
     *             "modulo0"–"modulo5", "stats", "sair".
     */
    public void executarAcao(String tipo) {
        // Bloqueia tudo (exceto sair/stats) se o jogo terminou
        if (!jogo.isJogoAtivo() && !tipo.equals("sair") && !tipo.equals("stats")) return;

        switch (tipo) {

            // ── Movimento: não bloqueia, não avança rodada ──
            case "cima":
                jogo.moverCima();
                atualizarTudo();
                return;

            case "baixo":
                jogo.moverBaixo();
                atualizarTudo();
                return;

            // ── Ataque: bloqueia se aguardando rodada; avança rodada automaticamente ──
            case "atacar":
                if (aguardandoRodada) return;
                realizarAtaque();
                return;

            // ── Avanço MANUAL: cancela o timer automático e avança imediatamente ──
            case "rodada":
                cancelarTimerAutoRodada();
                if (jogo.isJogoAtivo()) {
                    jogo.proximaRodada();
                    painelCampo.triggerDescentAnimation();
                    atualizarTudo();
                    if (!jogo.isJogoAtivo()) agendarTelaFinal();
                }
                return;

            // ── Estatísticas (não afeta o jogo) ──
            case "stats":
                mostrarEstatisticasDialog();
                return;

            // ── Árvore de habilidades ──
            case "arvore":
                new ArvoreHabilidades(this).setVisible(true);
                atualizarTudo(); // XP pode ter mudado
                return;

            // ── Sair ──
            case "sair":
                System.exit(0);
                return;

            // ── Módulos especiais ──
            default:
                if (tipo.startsWith("modulo")) {
                    if (aguardandoRodada) return;
                    int idx = Integer.parseInt(tipo.substring(6));
                    realizarModulo(idx);
                }
        }
    }

    // ─────────────── Lógica de ações relevantes ───────────────

    /**
     * Executa o ataque, anima o impacto e agenda o avanço automático de rodada.
     */
    private void realizarAtaque() {
        int rowAntes = jogo.getUltimoAtaqueRow();
        int colAntes = jogo.getUltimoAtaqueCol();

        jogo.atacar();

        // Anima o impacto
        int row = jogo.getUltimoAtaqueRow();
        int col = jogo.getUltimoAtaqueCol();
        if (row >= 0 && col >= 0) {
            boolean eliminado = jogo.getCampo().getValor(row, col) == 0;
            painelCampo.animarImpacto(row, col, eliminado);
        }

        atualizarTudo();

        if (!jogo.isJogoAtivo()) {
            agendarTelaFinal();
        } else {
            agendarAutoRodada();
        }
    }

    /**
     * Executa um módulo de ordenação e agenda o avanço automático de rodada.
     *
     * @param idx Índice do módulo (0–5).
     */
    private void realizarModulo(int idx) {
        jogo.usarModulo(idx);
        atualizarTudo();

        if (!jogo.isJogoAtivo()) {
            agendarTelaFinal();
        } else {
            agendarAutoRodada();
        }
    }

    // ─────────────── Timer de avanço automático ───────────────

    /**
     * Agenda o avanço automático da rodada após 800ms.
     * Durante esse período, ataques e módulos são bloqueados.
     * O jogador ainda pode mover a nave.
     */
    private void agendarAutoRodada() {
        aguardandoRodada = true;
        painelControles.setAgardandoRodada(true);

        // TURBO: intervalo reduzido à metade (380ms vs 800ms padrão)
        int delay = jogo.isBuffAtivo(PowerUp.Tipo.TURBO) ? 380 : 800;

        timerAutoRodada = new javax.swing.Timer(delay, e -> {
            aguardandoRodada = false;
            painelControles.setAgardandoRodada(false);

            if (jogo.isJogoAtivo()) {
                jogo.proximaRodada();
                painelCampo.triggerDescentAnimation();
                atualizarTudo();
                if (!jogo.isJogoAtivo()) {
                    agendarTelaFinal();
                }
            }
            ((javax.swing.Timer) e.getSource()).stop();
        });
        timerAutoRodada.setRepeats(false);
        timerAutoRodada.start();
    }

    /** Cancela o timer automático de rodada se estiver rodando. */
    private void cancelarTimerAutoRodada() {
        if (timerAutoRodada != null) timerAutoRodada.stop();
        aguardandoRodada = false;
        painelControles.setAgardandoRodada(false);
    }

    // ─────────────── Diálogos ───────────────

    /** Agenda a exibição da TelaFinal após 700ms (tempo para o jogador ver o resultado). */
    private void agendarTelaFinal() {
        // Para o timer de queda quando o jogo encerra
        if (timerQuedaPowerUp != null) timerQuedaPowerUp.stop();

        javax.swing.Timer t = new javax.swing.Timer(700, e -> {
            mostrarTelaFinal();
            ((javax.swing.Timer) e.getSource()).stop();
        });
        t.setRepeats(false);
        t.start();
    }

    /** Exibe a tela de fim de jogo como diálogo modal. */
    private void mostrarTelaFinal() {
        TelaFinal tela = new TelaFinal(this);
        tela.setVisible(true);
    }

    /**
     * Exibe diálogo com o status dos módulos durante a partida.
     */
    private void mostrarEstatisticasDialog() {
        JDialog dialog = new JDialog(this, "Estatísticas dos Módulos", true);
        dialog.setSize(660, 360);
        dialog.setLocationRelativeTo(this);

        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(new Color(10, 10, 35));
        conteudo.setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));

        JLabel titulo = new JLabel("STATUS DOS MÓDULOS ESPECIAIS", SwingConstants.CENTER);
        titulo.setFont(new Font("Courier New", Font.BOLD, 14));
        titulo.setForeground(new Color(0, 200, 255));
        conteudo.add(titulo, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 2, 10, 6));
        grid.setBackground(new Color(10, 10, 35));

        boolean[] usados = jogo.getModulosUsados();
        for (int i = 0; i < 6; i++) {
            JLabel lblNome = new JLabel(Jogo.NOMES_MODULOS[i]);
            lblNome.setFont(new Font("Courier New", Font.PLAIN, 12));
            lblNome.setForeground(usados[i] ? new Color(70, 80, 70) : new Color(170, 200, 145));

            JLabel lblSt = new JLabel(usados[i] ? "✗  USADO" : "✓  Disponível");
            lblSt.setFont(new Font("Courier New", Font.BOLD, 12));
            lblSt.setForeground(usados[i] ? new Color(200, 60, 60) : new Color(60, 200, 100));

            grid.add(lblNome);
            grid.add(lblSt);
        }
        conteudo.add(grid, BorderLayout.CENTER);

        BotaoEspacial btnFechar = new BotaoEspacial("  Fechar  ");
        btnFechar.addActionListener(e -> dialog.dispose());
        JPanel painelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelBtn.setBackground(new Color(10, 10, 35));
        painelBtn.add(btnFechar);
        conteudo.add(painelBtn, BorderLayout.SOUTH);

        dialog.setContentPane(conteudo);
        dialog.setVisible(true);
    }

    // ─────────────── Atualização e Reinício ───────────────

    /**
     * Sincroniza todos os painéis com o estado atual do jogo.
     * Deve ser chamado após qualquer mudança de estado.
     */
    public void atualizarTudo() {
        painelInfo.atualizar();
        painelControles.atualizarModulos();
        painelCampo.repaint();
    }

    /**
     * Reinicia o jogo criando uma nova instância do controlador
     * e reajustando todos os estados visuais.
     */
    public void reiniciarJogo() {
        cancelarTimerAutoRodada();
        // Reinicia o timer de queda para o novo jogo
        if (timerQuedaPowerUp != null) {
            timerQuedaPowerUp.restart();
        }
        jogo = new Jogo();
        atualizarTudo();
    }

    /** @return Controlador do jogo atual. */
    public Jogo getJogo() { return jogo; }
}
