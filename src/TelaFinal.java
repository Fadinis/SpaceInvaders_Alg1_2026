import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Diálogo de fim de jogo exibido ao encerrar a partida.
 *
 * Apresenta:
 *   - Resultado (VITÓRIA ou DERROTA) com cor temática
 *   - Sumário numérico: rodadas, eliminados, invasores restantes, módulos usados
 *   - Ranking de algoritmos utilizados (ordenado por tempo de execução)
 *   - Botões "Jogar Novamente" e "Sair do Jogo"
 */
public class TelaFinal extends JDialog {

    // ── Paleta de cores ──
    private static final Color COR_FUNDO     = new Color(6,   6,  25);
    private static final Color COR_PAINEL    = new Color(10,  10,  35);
    private static final Color COR_VITORIA   = new Color(34, 255, 136);
    private static final Color COR_DERROTA   = new Color(255,  51,  85);
    private static final Color COR_TEXTO     = new Color(190, 210, 255);
    private static final Color COR_SUBTEXTO  = new Color(110, 130, 180);
    private static final Color COR_ACENTO    = new Color(0,   200, 255);
    private static final Color COR_TABELA_BG = new Color(13,  13,  42);
    private static final Color COR_CABEC     = new Color(22,  55, 120);

    // Referência à janela principal (para reiniciar o jogo)
    private JanelaJogo janela;

    /**
     * Cria e configura a tela de fim de jogo.
     *
     * @param janela Referência à janela principal.
     */
    public TelaFinal(JanelaJogo janela) {
        super(janela, "Relatório Final da Missão", true);
        this.janela = janela;
        configurarDialog();
    }

    private void configurarDialog() {
        Jogo    jogo    = janela.getJogo();
        boolean vitoria = jogo.isVitoria();

        setSize(800, 560);
        setLocationRelativeTo(janela);
        setResizable(false);
        setBackground(COR_FUNDO);

        // Painel principal
        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(COR_PAINEL);
        conteudo.setBorder(BorderFactory.createEmptyBorder(22, 28, 18, 28));

        // ── Resultado ──
        String textoRes = vitoria ? "✦  VITÓRIA – MISSÃO CUMPRIDA!  ✦"
                                  : "✕  DERROTA – MISSÃO FALHOU  ✕";
        JLabel lblResultado = new JLabel(textoRes, SwingConstants.CENTER);
        lblResultado.setFont(new Font("Consolas", Font.BOLD, 30));
        lblResultado.setForeground(vitoria ? COR_VITORIA : COR_DERROTA);
        conteudo.add(lblResultado, BorderLayout.NORTH);

        // ── Sumário ──
        JPanel painelSumario = criarSumario(jogo);
        conteudo.add(painelSumario, BorderLayout.CENTER);

        // ── Ranking + botões ──
        JPanel rodape = new JPanel(new BorderLayout(0, 10));
        rodape.setBackground(COR_PAINEL);
        rodape.add(criarRanking(jogo),  BorderLayout.CENTER);
        rodape.add(criarBotoes(),       BorderLayout.SOUTH);
        conteudo.add(rodape, BorderLayout.SOUTH);

        setContentPane(conteudo);
    }

    /**
     * Cria o painel de sumário com indicadores numéricos da partida.
     */
    private JPanel criarSumario(Jogo jogo) {
        JPanel painel = new JPanel(new GridLayout(2, 4, 18, 8));
        painel.setBackground(COR_PAINEL);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        addIndicador(painel, "Rodadas Jogadas",
                     jogo.getRodada() + " / " + Jogo.RODADAS_PARA_VENCER);
        addIndicador(painel, "Eliminados",
                     String.valueOf(jogo.getCampo().getInvasoresEliminados()));
        addIndicador(painel, "Invasores Restantes",
                     String.valueOf(jogo.getCampo().contarInvasoresRecursivo(0, 0)));
        addIndicador(painel, "Módulos Usados",
                     jogo.getEstatisticas().size() + " / 6");

        return painel;
    }

    /**
     * Adiciona um indicador (rótulo + valor) ao painel de sumário.
     */
    private void addIndicador(JPanel painel, String rotulo, String valor) {
        JPanel bloco = new JPanel(new BorderLayout(0, 3));
        bloco.setBackground(new Color(15, 15, 45));
        bloco.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(25, 40, 90), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblRot = new JLabel(rotulo, SwingConstants.CENTER);
        lblRot.setFont(new Font("Consolas", Font.PLAIN, 11));
        lblRot.setForeground(COR_SUBTEXTO);

        JLabel lblVal = new JLabel(valor, SwingConstants.CENTER);
        lblVal.setFont(new Font("Consolas", Font.BOLD, 20));
        lblVal.setForeground(COR_ACENTO);

        bloco.add(lblRot, BorderLayout.NORTH);
        bloco.add(lblVal, BorderLayout.CENTER);
        painel.add(bloco);
    }

    /**
     * Cria o painel de ranking dos algoritmos utilizados.
     * Ordena os algoritmos pelo tempo de execução (Insertion Sort manual).
     */
    private JPanel criarRanking(Jogo jogo) {
        JPanel painel = new JPanel(new BorderLayout(0, 5));
        painel.setBackground(COR_PAINEL);

        JLabel lblTitulo = new JLabel("  RANKING DE DESEMPENHO DOS MÓDULOS:", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Consolas", Font.BOLD, 12));
        lblTitulo.setForeground(COR_ACENTO);
        painel.add(lblTitulo, BorderLayout.NORTH);

        List<EstatisticaAlgoritmo> lista = jogo.getEstatisticas();

        if (lista.isEmpty()) {
            JLabel vazio = new JLabel("Nenhum módulo foi utilizado nesta missão.", SwingConstants.CENTER);
            vazio.setFont(new Font("Consolas", Font.ITALIC, 12));
            vazio.setForeground(COR_SUBTEXTO);
            painel.add(vazio, BorderLayout.CENTER);
            return painel;
        }

        // Ordena por tempo crescente usando Insertion Sort (sem bibliotecas)
        List<EstatisticaAlgoritmo> ranking = ordenarPorTempo(lista);

        String[] colunas = {"Pos", "Algoritmo", "Linha", "Comparações", "Trocas", "Tempo (ms)"};
        Object[][] dados = new Object[ranking.size()][6];

        for (int i = 0; i < ranking.size(); i++) {
            EstatisticaAlgoritmo e = ranking.get(i);
            dados[i][0] = "#" + (i + 1);
            dados[i][1] = e.getNomeAlgoritmo();
            dados[i][2] = e.getLinhaAplicada();
            dados[i][3] = e.getComparacoes();
            dados[i][4] = e.getTrocas();
            dados[i][5] = String.format("%.5f", e.getTempoMillisegundos());
        }

        JTable tabela = new JTable(dados, colunas) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        estilizarTabela(tabela);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(COR_TABELA_BG);
        scroll.setBackground(COR_TABELA_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(28, 35, 80)));
        scroll.setPreferredSize(new Dimension(0, 118));

        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    /**
     * Cria o painel de botões (Jogar Novamente / Sair).
     */
    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 4));
        painel.setBackground(COR_PAINEL);

        BotaoEspacial btnNovamente = new BotaoEspacial("↺  Jogar Novamente");
        btnNovamente.setPreferredSize(new Dimension(185, 40));
        btnNovamente.addActionListener(e -> {
            dispose();
            janela.reiniciarJogo();
        });

        BotaoEspacial btnSair = new BotaoEspacial("✕  Sair do Jogo");
        btnSair.setPreferredSize(new Dimension(160, 40));
        btnSair.addActionListener(e -> System.exit(0));

        painel.add(btnNovamente);
        painel.add(btnSair);
        return painel;
    }

    /**
     * Estiliza a JTable com o tema dark space do jogo.
     */
    private void estilizarTabela(JTable tabela) {
        tabela.setBackground(COR_TABELA_BG);
        tabela.setForeground(COR_TEXTO);
        tabela.setFont(new Font("Consolas", Font.PLAIN, 12));
        tabela.setGridColor(new Color(22, 28, 65));
        tabela.setRowHeight(24);
        tabela.setShowHorizontalLines(true);
        tabela.setShowVerticalLines(false);
        tabela.setSelectionBackground(new Color(20, 60, 115));

        // Custom renderer for the header to fix L&F issues where the header background becomes white
        tabela.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString() : "");
                lbl.setOpaque(true);
                lbl.setBackground(COR_CABEC);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Consolas", Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(30, 40, 90)));
                return lbl;
            }
        });

        // Ajusta largura da coluna de algoritmo (maior)
        tabela.getColumnModel().getColumn(0).setPreferredWidth(38);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(235);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(48);
    }

    /**
     * Ordena uma lista de estatísticas por tempo de execução crescente.
     * Implementação manual de Insertion Sort — sem bibliotecas prontas.
     *
     * @param lista Lista original de estatísticas.
     * @return Nova lista ordenada por tempo em nanossegundos.
     */
    private List<EstatisticaAlgoritmo> ordenarPorTempo(List<EstatisticaAlgoritmo> lista) {
        List<EstatisticaAlgoritmo> resultado = new ArrayList<>(lista);
        int n = resultado.size();

        for (int i = 1; i < n; i++) {
            EstatisticaAlgoritmo chave = resultado.get(i);
            int j = i - 1;
            while (j >= 0 && resultado.get(j).getTempoNanosegundos() > chave.getTempoNanosegundos()) {
                resultado.set(j + 1, resultado.get(j));
                j--;
            }
            resultado.set(j + 1, chave);
        }

        return resultado;
    }
}
