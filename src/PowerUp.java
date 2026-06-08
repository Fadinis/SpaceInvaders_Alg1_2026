import java.awt.Color;

/**
 * Representa um power-up que cai do topo da grade ou um buff ativo na nave.
 *
 * Ciclo de vida:
 *   1. Spawna no topo da grade em uma rota (coluna) aleatória.
 *   2. Cai uma posição por rodada (profundidade decresce).
 *   3. Quando sai pela base da grade (profundidade < 0):
 *      - Se o canhão está na mesma rota → COLETADO (torna-se buff ativo).
 *      - Caso contrário → desaparece (MISS).
 *   4. O buff permanece ativo pelo número de rodadas definido em Tipo.
 */
public class PowerUp {

    // ─────────── Tipos de power-up ───────────

    /**
     * Enum com todos os tipos de power-up do jogo.
     * Cada tipo define: id (rótulo no ícone), nome, descrição do efeito,
     * duração em rodadas (-1 = consumo único por evento) e cor visual.
     */
    public enum Tipo {

        /** Tiros atingem a rota atual e as duas adjacentes simultaneamente. */
        DISPARO_DUPLO(
            "DUPLO", "Disparo Duplo",
            "Próximos tiros atingem sua rota e as 2 rotas vizinhas!",
            5, new Color(255, 230, 0)          // amarelo
        ),

        /** Multiplicador de dano ×3 por 4 rodadas. */
        OVERDRIVE(
            "OVER", "Overdrive",
            "Dano triplicado (15 por tiro) durante 4 rodadas!",
            4, new Color(255, 100, 0)          // laranja
        ),

        /** Absorve uma invasão de base (consumido no uso). */
        ESCUDO(
            "SHIELD", "Escudo",
            "Próxima invasão da base é absorvida pelo escudo!",
            -1, new Color(60, 145, 255)        // azul
        ),

        /** Tiro atravessa todos os invasores da rota. */
        PERFURADOR(
            "PIERCE", "Perfurador",
            "Tiro atravessa TODOS os invasores da rota!",
            3, new Color(140, 255, 80)         // verde-limão
        ),

        /** Intervalo de avançar rodada reduzido à metade. */
        TURBO(
            "TURBO", "Turbo",
            "Velocidade de rodada dobrada por 6 rodadas!",
            6, new Color(0, 220, 200)          // ciano
        );

        /** Código curto exibido no ícone que cai na tela. */
        public final String id;

        /** Nome completo exibido no HUD e na mensagem de coleta. */
        public final String nome;

        /** Descrição do efeito exibida no HUD. */
        public final String descricao;

        /**
         * Duração padrão em rodadas.
         * -1 indica "até ser consumido por um evento" (ex.: ESCUDO absorve 1 invasão).
         */
        public final int duracaoPadrao;

        /** Cor de identidade do power-up (ícone + modificação da nave). */
        public final Color cor;

        Tipo(String id, String nome, String descricao, int duracao, Color cor) {
            this.id = id;
            this.nome = nome;
            this.descricao = descricao;
            this.duracaoPadrao = duracao;
            this.cor = cor;
        }
    }

    // ─────────── Estado do power-up ───────────

    /** Coluna visual (rota) onde o item está caindo. */
    private final int   rota;

    /** Profundidade atual: começa em COLUNAS-1 (topo) e decresce até -1 (sai da grade). */
    private int   profundidade;

    /** Tipo do power-up. */
    private final Tipo  tipo;

    /** Rodadas restantes de duração do buff (-1 = permanente até evento). */
    private int   duracaoRestante;

    /** true se este item já foi coletado pela nave e está ativo como buff. */
    private boolean coletado;

    // ─────────── Construtor ───────────

    /**
     * Cria um novo power-up pronto para cair na grade.
     *
     * @param rota         Rota (coluna visual) onde aparece.
     * @param profundidade Profundidade inicial (use COLUNAS-1 para o topo).
     * @param tipo         Tipo do power-up.
     */
    public PowerUp(int rota, int profundidade, Tipo tipo) {
        this.rota           = rota;
        this.profundidade   = profundidade;
        this.tipo           = tipo;
        this.duracaoRestante = tipo.duracaoPadrao;
        this.coletado       = false;
    }

    /**
     * Cria um power-up com duração inicial customizada.
     * Usado pelas habilidades permanentes que ativam buffs no início da partida.
     *
     * @param rota           Rota fictícia (-1 para buffs criados fora de tela).
     * @param profundidade   Profundidade fictícia (-1 para fora de tela).
     * @param tipo           Tipo do power-up.
     * @param duracaoInicial Duração inicial em rodadas (-1 = permanente até evento).
     */
    public PowerUp(int rota, int profundidade, Tipo tipo, int duracaoInicial) {
        this.rota           = rota;
        this.profundidade   = profundidade;
        this.tipo           = tipo;
        this.duracaoRestante = duracaoInicial;
        this.coletado       = false;
    }

    // ─────────── Ciclo de vida ───────────

    /**
     * Move o item uma posição para baixo (simula a queda por uma rodada).
     * Chame uma vez por rodada enquanto o item estiver na tela.
     */
    public void cair() {
        profundidade--;
    }

    /**
     * Reduz a duração do buff em 1 rodada.
     * Para buffs de consumo único (duracaoPadrao == -1), não decrementa.
     *
     * @return true se o buff ainda tem duração restante.
     */
    public boolean decrementarDuracao() {
        if (duracaoRestante < 0) return true; // permanente até evento
        return --duracaoRestante > 0;
    }

    /**
     * Consome imediatamente o buff (para buffs de uso único como ESCUDO).
     * A duração é zerada, tornando o buff inativo.
     */
    public void consumir() {
        duracaoRestante = 0;
    }

    /**
     * Marca o item como coletado pela nave.
     * Após a coleta, o PowerUp passa a representar um buff ativo.
     */
    public void coletar() {
        coletado = true;
    }

    // ─────────── Consultas de estado ───────────

    /**
     * @return true se o item foi coletado E ainda tem duração de buff ativa.
     */
    public boolean isBuffAtivo() {
        return coletado && (duracaoRestante < 0 || duracaoRestante > 0);
    }

    /**
     * @return true se o item saiu da grade sem ser coletado
     *         (profundidade < -1), ou se o buff já expirou.
     */
    public boolean expirou() {
        return (!coletado && profundidade < -1)
            || (coletado && duracaoRestante == 0);
    }

    // ─────────── Getters ───────────

    /** @return Rota (coluna visual) atual do power-up. */
    public int    getRota()            { return rota; }

    /** @return Profundidade atual (negativa = saiu da grade pela base). */
    public int    getProfundidade()    { return profundidade; }

    /** @return Tipo do power-up. */
    public Tipo   getTipo()            { return tipo; }

    /** @return Rodadas restantes do buff (-1 = permanente até evento). */
    public int    getDuracaoRestante() { return duracaoRestante; }

    /** @return true se já foi coletado pela nave. */
    public boolean isColetado()        { return coletado; }
}
