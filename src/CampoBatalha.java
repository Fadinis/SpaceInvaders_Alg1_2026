import java.util.Random;

/**
 * Representa o campo de batalha do jogo Space Invaders – Algorithmic Defense.
 *
 * O campo é uma matriz N x M de inteiros onde:
 *   - 0 indica célula vazia;
 *   - valor > 0 indica invasor com aquela energia/resistência.
 *
 * Gerencia: exibição, geração e avanço de invasores,
 * ataques, ordenação dos módulos especiais e contagem recursiva.
 */
public class CampoBatalha {

    // Matriz que representa o campo de batalha
    private int[][] matriz;

    // Dimensões do campo
    private int linhas;
    private int colunas;

    // Gerador de números aleatórios para invasores
    private Random aleatorio;

    // Contador de invasores eliminados ao longo da partida
    private int invasoresEliminados;

    // Constantes de energia e dano
    private static final int ENERGIA_MINIMA = 10;
    private static final int ENERGIA_MAXIMA = 99;
    private static final int DANO_ATAQUE    = 5;

    /**
     * Inicializa o campo de batalha vazio.
     *
     * @param linhas  Número de linhas (rotas de invasão).
     * @param colunas Número de colunas (profundidade de cada rota).
     */
    public CampoBatalha(int linhas, int colunas) {
        this.linhas   = linhas;
        this.colunas  = colunas;
        this.matriz   = new int[linhas][colunas];
        this.aleatorio = new Random();
        this.invasoresEliminados = 0;
    }

    // ──────────────── Inicialização ────────────────

    /**
     * Popula o campo inicial com invasores a partir de 3/5 da profundidade.
     */
    public void popularCampoInicial() {
        int colunaInicio = colunas * 3 / 5; // começa nos 60% finais da grade
        for (int i = 0; i < linhas; i++) {
            for (int j = colunaInicio; j < colunas; j++) {
                // Menor chance para não encher muito a tela no início (25%)
                if (aleatorio.nextInt(100) < 25) { 
                    matriz[i][j] = energiaAleatoria();
                }
            }
        }
    }

    // ──────────────── Ataques especiais (usados pelos power-ups) ────────────────

    /**
     * Ataca o invasor mais à frente na linha com um multiplicador de dano personalizado.
     * Usa a mesma lógica de localização recursiva do método principal.
     * Utilizado pelo power-up OVERDRIVE.
     *
     * @param linha         Índice da linha a atacar.
     * @param multiplicador Fator multiplicador sobre o DANO_ATAQUE padrão.
     * @return Mensagem descrevendo o resultado do ataque.
     */
    public String atacarLinhaComDano(int linha, int multiplicador, int danoBase) {
        int colunaAlvo = encontrarInvasorMaisFrente(linha, 0);
        if (colunaAlvo == -1) {
            return "Nenhum invasor na rota " + linha + ".";
        }

        int dano        = danoBase * multiplicador;
        int energiaAntes = matriz[linha][colunaAlvo];
        matriz[linha][colunaAlvo] -= dano;

        if (matriz[linha][colunaAlvo] <= 0) {
            matriz[linha][colunaAlvo] = 0;
            invasoresEliminados++;
            return "🔥 OVERDRIVE! Rota " + linha + ": ELIMINADO! (Era " + energiaAntes + ")";
        }
        return "🔥 Rota " + linha + ": " + energiaAntes
             + " → " + matriz[linha][colunaAlvo] + " (dano " + dano + ")";
    }

    /**
     * Ataca TODOS os invasores presentes na linha (não apenas o mais à frente).
     * Aplica multiplicador de dano a cada invasor encontrado.
     * Utilizado pelo power-up PERFURADOR.
     *
     * @param linha         Índice da linha.
     * @param multiplicador Fator multiplicador sobre o DANO_ATAQUE padrão.
     * @return Mensagem com quantidade de invasores atingidos e eliminados.
     */
    public String atacarLinhaInteira(int linha, int multiplicador, int danoBase) {
        int dano       = danoBase * multiplicador;
        int atingidos  = 0;
        int eliminados = 0;

        for (int j = 0; j < colunas; j++) {
            if (matriz[linha][j] > 0) {
                atingidos++;
                matriz[linha][j] -= dano;
                if (matriz[linha][j] <= 0) {
                    matriz[linha][j] = 0;
                    invasoresEliminados++;
                    eliminados++;
                }
            }
        }

        if (atingidos == 0) return "Nenhum invasor na rota " + linha + ".";
        return "→ PERFURADOR! Rota " + linha + ": " + atingidos
             + " atingidos, " + eliminados + " eliminados!";
    }

    // ──────────────── Exibição (console – mantida para compatibilidade) ────────────────

    /**
     * Exibe o campo de batalha no console (modo texto legado).
     *
     * @param linhaNave Índice da linha onde a nave se encontra.
     */
    public void exibirCampo(int linhaNave) {
        System.out.println();
        for (int i = 0; i < linhas; i++) {
            if (i == linhaNave) System.out.printf("  Nave ► Linha %d | ", i);
            else                System.out.printf("         Linha %d | ", i);

            System.out.print("[ ");
            for (int j = 0; j < colunas; j++) {
                if (matriz[i][j] == 0) System.out.printf("%3s", "·");
                else                   System.out.printf("%3d", matriz[i][j]);
                if (j < colunas - 1) System.out.print(", ");
            }
            System.out.println(" ]");
        }
        System.out.println();
    }

    // ──────────────── Geração e Avanço de Invasores ────────────────

    /**
     * Gera invasores aleatoriamente a cada rodada.
     * Agora gera 1 a 3 invasores no máximo por rodada, evitando 
     * a criação de 'paredes' horizontais inteiras intransponíveis.
     */
    public void gerarInvasores() {
        int qtd = 1 + aleatorio.nextInt(3); // 1, 2 ou 3 invasores
        for (int k = 0; k < qtd; k++) {
            int i = aleatorio.nextInt(linhas);
            int colunaLivre = encontrarUltimaColunaLivre(i);
            // Só spawna se houver espaço razoável lá atrás
            if (colunaLivre >= colunas / 2) {
                matriz[i][colunaLivre] = energiaAleatoria();
            }
        }
    }

    /**
     * Encontra a última coluna livre (valor 0) de uma linha, da direita para a esquerda.
     *
     * @param linha Índice da linha a verificar.
     * @return Índice da última coluna livre, ou -1 se a linha estiver cheia.
     */
    private int encontrarUltimaColunaLivre(int linha) {
        for (int j = colunas - 1; j >= 0; j--) {
            if (matriz[linha][j] == 0) return j;
        }
        return -1;
    }

    /**
     * Avança todos os invasores uma coluna para a esquerda.
     * Simula a aproximação da frota inimiga rumo à base terrestre.
     *
     * @return true se algum invasor alcançou a coluna 0 (base invadida).
     */
    public boolean avancarInvasores() {
        for (int i = 0; i < linhas; i++) {
            // Desloca toda a linha uma posição à esquerda
            for (int j = 0; j < colunas - 1; j++) {
                matriz[i][j] = matriz[i][j + 1];
            }
            // Limpa a última coluna (ela será preenchida ao gerar novos invasores)
            matriz[i][colunas - 1] = 0;
        }
        // Verifica se o avanço trouxe inimigos até a base (coluna 0)
        return baseInvadida();
    }

    /**
     * Verifica se algum invasor ocupa a coluna 0 (base terrestre).
     *
     * @return true se a base foi atingida.
     */
    public boolean baseInvadida() {
        for (int i = 0; i < linhas; i++) {
            if (matriz[i][0] > 0) return true;
        }
        return false;
    }

    /**
     * Limpa os invasores que já atingiram a coluna 0, 
     * usado após a nave sofrer dano / usar um escudo.
     */
    public void limparBase() {
        for (int i = 0; i < linhas; i++) {
            matriz[i][0] = 0;
        }
    }

    // ──────────────── Ataque ────────────────

    /**
     * Ataca o invasor mais à frente na linha atual (menor índice de coluna).
     * Cada ataque subtrai DANO_ATAQUE pontos de energia.
     * Remove o invasor quando sua energia chega a zero ou menos.
     *
     * @param linha Índice da linha a atacar.
     * @return Mensagem descrevendo o resultado do ataque.
     */
    public String atacarLinha(int linha) {
        // Localiza o alvo via recursão (requisito obrigatório)
        int colunaAlvo = encontrarInvasorMaisFrente(linha, 0);

        if (colunaAlvo == -1) {
            return "Nenhum invasor na rota " + linha + ". Ataque no vazio!";
        }

        int energiaAntes = matriz[linha][colunaAlvo];
        matriz[linha][colunaAlvo] -= DANO_ATAQUE;

        if (matriz[linha][colunaAlvo] <= 0) {
            matriz[linha][colunaAlvo] = 0;
            invasoresEliminados++;
            return "Invasor na rota " + linha + ", posição " + colunaAlvo
                 + " ELIMINADO! (Energia era " + energiaAntes + ")";
        }

        return "Invasor na rota " + linha + ", posição " + colunaAlvo
             + " atingido! Energia: " + energiaAntes + " → " + matriz[linha][colunaAlvo];
    }

    /**
     * Localiza recursivamente o primeiro invasor (mais à frente) em uma linha.
     * Percorre da esquerda para a direita até encontrar uma célula com energia > 0.
     *
     * REQUISITO DE RECURSÃO: utilizado no ciclo de ataque.
     *
     * @param linha  Índice da linha.
     * @param coluna Coluna atual sendo verificada.
     * @return Índice da coluna do invasor mais à frente, ou -1 se não houver invasores.
     */
    public int encontrarInvasorMaisFrente(int linha, int coluna) {
        if (coluna >= colunas)         return -1; // Caso base: fim da linha sem invasor
        if (matriz[linha][coluna] > 0) return coluna; // Caso base: invasor encontrado
        return encontrarInvasorMaisFrente(linha, coluna + 1); // Chamada recursiva
    }

    // ──────────────── Ordenação (Módulos Especiais) ────────────────

    /**
     * Retorna uma cópia do array da linha especificada para os módulos de ordenação.
     *
     * @param linha Índice da linha.
     * @return Cópia do array daquela linha.
     */
    public int[] obterLinha(int linha) {
        int[] copia = new int[colunas];
        for (int j = 0; j < colunas; j++) copia[j] = matriz[linha][j];
        return copia;
    }

    /**
     * Aplica o resultado de uma ordenação de volta à matriz.
     *
     * @param linha         Índice da linha a atualizar.
     * @param linhaOrdenada Array já ordenado que substituirá a linha.
     */
    public void aplicarOrdenacao(int linha, int[] linhaOrdenada) {
        for (int j = 0; j < colunas; j++) matriz[linha][j] = linhaOrdenada[j];
    }

    // ──────────────── Recursão obrigatória – contagem ────────────────

    /**
     * Conta recursivamente o total de invasores ativos no campo de batalha.
     * Percorre toda a matriz célula por célula de forma recursiva.
     *
     * REQUISITO DE RECURSÃO: funcionalidade principal de contagem.
     *
     * @param linha  Linha atual sendo verificada.
     * @param coluna Coluna atual sendo verificada.
     * @return Quantidade total de invasores encontrados a partir desta posição.
     */
    public int contarInvasoresRecursivo(int linha, int coluna) {
        if (linha >= linhas)   return 0; // Caso base: passou de todas as linhas
        if (coluna >= colunas) return contarInvasoresRecursivo(linha + 1, 0); // Próxima linha

        int temInvasor = (matriz[linha][coluna] > 0) ? 1 : 0;
        return temInvasor + contarInvasoresRecursivo(linha, coluna + 1);
    }

    // ──────────────── Condições de término ────────────────

    /**
     * Verifica se o campo está completamente preenchido (sem espaços livres).
     *
     * @return true se todas as células estiverem ocupadas.
     */
    public boolean campoCheio() {
        for (int i = 0; i < linhas; i++)
            for (int j = 0; j < colunas; j++)
                if (matriz[i][j] == 0) return false;
        return true;
    }

    /**
     * Verifica se não há mais invasores no campo.
     *
     * @return true se todas as células forem 0.
     */
    public boolean semInvasores() {
        for (int i = 0; i < linhas; i++)
            for (int j = 0; j < colunas; j++)
                if (matriz[i][j] > 0) return false;
        return true;
    }

    // ──────────────── Getters ────────────────

    /**
     * Retorna o valor de uma célula específica da matriz.
     *
     * @param linha  Índice da linha.
     * @param coluna Índice da coluna.
     * @return Valor da célula (0 = vazio, > 0 = energia do invasor).
     */
    public int getValor(int linha, int coluna) { return matriz[linha][coluna]; }

    /** @return Total de invasores eliminados durante a partida. */
    public int getInvasoresEliminados()         { return invasoresEliminados; }

    /** @return Número de linhas do campo. */
    public int getLinhas()                      { return linhas; }

    /** @return Número de colunas do campo. */
    public int getColunas()                     { return colunas; }

    // ──────────────── Utilitários privados ────────────────

    /**
     * Gera um valor de energia aleatório entre ENERGIA_MINIMA e ENERGIA_MAXIMA.
     */
    private int energiaAleatoria() {
        return ENERGIA_MINIMA + aleatorio.nextInt(ENERGIA_MAXIMA - ENERGIA_MINIMA + 1);
    }
}
