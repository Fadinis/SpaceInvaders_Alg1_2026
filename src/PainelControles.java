import javax.swing.*;
import java.awt.*;

/**
 * Painel de controles do jogo com botões de ação e módulos especiais.
 *
 * Layout (orientação VERTICAL do jogo):
 *   Linha 1 – Ações principais: ESQUERDA, DIREITA, ATIRAR, MANUAL, STATS, SAIR
 *   Linha 2 – 6 módulos especiais (sortings) com tooltips explicativos
 *
 * Tooltips: ao passar o mouse sobre um módulo, explica em português o que
 * acontece com os invasores da rota quando aquele algoritmo é usado.
 *
 * Indicador de rodada automática: quando o timer de auto-avanço está rodando,
 * os botões de ataque ficam levemente desabilitados e uma mensagem é exibida.
 */
public class PainelControles extends JPanel {

    // ── Paleta arcade retrô ──
    private static final Color C_BG         = Color.BLACK;
    private static final Color C_SEPARADOR  = new Color(0,  80,  0);
    private static final Color C_MOD_TITULO = new Color(0, 160,  0);
    private static final Color C_AGUARDANDO = new Color(255, 180,  0); // amarelo de status

    // Tooltips (descrições HTML dos algoritmos)
    private static final String[] TOOLTIPS_MODULOS = {
        "<html><b>[1] SELECTION SORT – Scanner de Prioridade</b><br>" +
        "Percorre toda a rota e seleciona o invasor de MENOR energia,<br>" +
        "colocando-o no início. Repete até ordenar todos.<br><br>" +
        "<i>Resultado: invasores reorganizados do mais fraco ao mais resistente,<br>" +
        "facilitando eliminar rapidamente os mais vulneráveis.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n²) comparações</font></html>",

        "<html><b>[2] INSERTION SORT – Reorganização Tática</b><br>" +
        "Insere cada invasor na posição correta da sequência ordenada,<br>" +
        "como organizar cartas em uma mão. Excelente em rotas<br>" +
        "que já estão quase organizadas.<br><br>" +
        "<i>Resultado: sequência crescente de energia — mais fracos primeiro.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n²) pior caso, O(n) melhor caso</font></html>",

        "<html><b>[3] BUBBLE SORT – Pulso de Impacto</b><br>" +
        "Compara invasores vizinhos repetidamente e os troca de posição,<br>" +
        "fazendo os mais resistentes 'flutuarem' para o fundo da rota.<br><br>" +
        "<i>Resultado: crescente do mais fraco ao mais forte.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n²) — mais lento em grupos grandes</font></html>",

        "<html><b>[4] MERGE SORT – Divisão de Esquadrilha</b><br>" +
        "Divide a rota recursivamente ao meio, ordena cada metade<br>" +
        "separadamente e as reúne em sequência crescente.<br><br>" +
        "<i>Algoritmo RECURSIVO. Resultado garantido mesmo nos piores casos.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n log n) — consistente</font></html>",

        "<html><b>[5] QUICK SORT – Ataque Hiperluz</b><br>" +
        "Escolhe um invasor como 'pivô' e separa os mais fracos à<br>" +
        "esquerda e os mais fortes à direita, recursivamente.<br><br>" +
        "<i>Algoritmo RECURSIVO. Muito eficiente na média.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n log n) médio, O(n²) pior caso</font></html>",

        "<html><b>[6] HEAP SORT – Domínio Orbital</b><br>" +
        "Organiza os invasores em uma estrutura de heap binária máxima<br>" +
        "e os extrai um a um em ordem crescente de energia.<br><br>" +
        "<i>Resultado: do mais fraco ao mais resistente. Eficiente mesmo no pior caso.</i><br>" +
        "<font color='#aaffaa'>Complexidade: O(n log n) garantido</font></html>"
    };

    // Referência à janela principal
    private JanelaJogo janela;

    // Botões de módulo (para habilitar/desabilitar por uso)
    private BotaoEspacial[] botoesModulos;

    // Botão de ataque (desabilitado enquanto aguarda auto-rodada)
    private BotaoEspacial  btnAtirar;

    // Indicador de status de auto-avanço
    private JLabel lblStatusRodada;

    /**
     * Cria o painel de controles.
     *
     * @param janela Referência à janela principal do jogo.
     */
    public PainelControles(JanelaJogo janela) {
        this.janela = janela;
        configurarTooltipManager();
        configurarLayout();
    }

    /**
     * Configura o ToolTipManager global para mostrar tooltips rapidamente
     * e estiliza a aparência para o tema arcade verde.
     */
    private void configurarTooltipManager() {
        ToolTipManager ttm = ToolTipManager.sharedInstance();
        ttm.setInitialDelay(350);   // ms até aparecer
        ttm.setDismissDelay(12000); // ms até sumir
        ttm.setReshowDelay(150);    // ms para re-aparecer ao retornar o mouse

        // Estiliza o tooltip para combinar com o tema retro verde
        UIManager.put("ToolTip.background",  new Color(5, 18, 5));
        UIManager.put("ToolTip.foreground",  new Color(0, 230, 60));
        UIManager.put("ToolTip.font",        new Font("Courier New", Font.PLAIN, 11));
        UIManager.put("ToolTip.border",
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 150, 0), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            )
        );
    }

    private void configurarLayout() {
        setBackground(C_BG);
        setLayout(new BorderLayout(0, 2));
        setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, C_SEPARADOR));

        // ── Linha de status (indicador de rodada automática) ──
        lblStatusRodada = new JLabel("  PRONTO", SwingConstants.LEFT);
        lblStatusRodada.setFont(new Font("Courier New", Font.BOLD, 10));
        lblStatusRodada.setForeground(C_SEPARADOR);
        lblStatusRodada.setBorder(BorderFactory.createEmptyBorder(3, 10, 0, 0));
        add(lblStatusRodada, BorderLayout.NORTH);

        // ── Linha 1: botões de ação ──
        JPanel painelAcoes = new JPanel(new GridLayout(1, 7, 5, 0));
        painelAcoes.setBackground(C_BG);
        painelAcoes.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        btnAtirar = criarBtn("▲ ATIRAR [W]", "atacar");

        painelAcoes.add(criarBtn("◀ ESQUER. [A]", "cima"));
        painelAcoes.add(criarBtn("▶ DIREITA [D]", "baixo"));
        painelAcoes.add(btnAtirar);
        painelAcoes.add(criarBtn("⏸ MANUAL [↵]", "rodada"));
        painelAcoes.add(criarBtn("★ ÁRVORE [T]",   "arvore"));
        painelAcoes.add(criarBtn("★ STATS [E]",    "stats"));
        painelAcoes.add(criarBtn("✕ SAIR [Esc]",   "sair"));

        add(painelAcoes, BorderLayout.CENTER);

        // ── Separador fino ──
        JPanel sep = new JPanel();
        sep.setBackground(C_SEPARADOR);
        sep.setPreferredSize(new Dimension(0, 1));

        // ── Linha 2: módulos especiais ──
        JPanel painelModulos = new JPanel(new BorderLayout(0, 2));
        painelModulos.setBackground(C_BG);

        JLabel lblTit = new JLabel("  ** MÓDULOS ESPECIAIS  [Teclas 1–6]  — passe o mouse para ver o efeito **",
            SwingConstants.LEFT);
        lblTit.setFont(new Font("Courier New", Font.BOLD, 9));
        lblTit.setForeground(C_MOD_TITULO);
        lblTit.setBorder(BorderFactory.createEmptyBorder(4, 8, 1, 0));

        JPanel gridMod = new JPanel(new GridLayout(1, 6, 5, 0));
        gridMod.setBackground(C_BG);
        gridMod.setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));

        // Nomes abreviados dos módulos
        String[] nomesAbrev = {
            "[1] SELECT.", "[2] INSERT.", "[3] BUBBLE",
            "[4] MERGE",   "[5] QUICK",  "[6] HEAP"
        };

        botoesModulos = new BotaoEspacial[6];
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            botoesModulos[i] = new BotaoEspacial(nomesAbrev[i]);
            botoesModulos[i].setToolTipText(TOOLTIPS_MODULOS[i]);
            botoesModulos[i].addActionListener(e -> janela.executarAcao("modulo" + idx));
            gridMod.add(botoesModulos[i]);
        }

        painelModulos.add(sep,       BorderLayout.NORTH);
        painelModulos.add(lblTit,    BorderLayout.CENTER);
        painelModulos.add(gridMod,   BorderLayout.SOUTH);

        add(painelModulos, BorderLayout.SOUTH);
    }

    /** Cria um botão de ação com o rótulo e ação informados. */
    private BotaoEspacial criarBtn(String texto, String acao) {
        BotaoEspacial btn = new BotaoEspacial(texto);
        btn.addActionListener(e -> janela.executarAcao(acao));
        return btn;
    }

    /**
     * Desabilita os módulos já utilizados e atualiza os labels.
     * Chamado após cada ação do jogo.
     */
    public void atualizarModulos() {
        boolean[] usados = janela.getJogo().getModulosUsados();
        for (int i = 0; i < 6; i++) {
            botoesModulos[i].setEnabled(!usados[i]);
        }
    }

    /**
     * Atualiza o visual do painel conforme o estado do timer de auto-avanço.
     * Desabilita o botão de ataque e exibe indicador enquanto aguarda.
     *
     * @param aguardando true = aguardando auto-avanço de rodada.
     */
    public void setAgardandoRodada(boolean aguardando) {
        btnAtirar.setEnabled(!aguardando);
        lblStatusRodada.setText(aguardando
            ? "  ▶ Avançando rodada automaticamente…"
            : "  PRONTO");
        lblStatusRodada.setForeground(aguardando ? C_AGUARDANDO : C_SEPARADOR);
    }
}
