/**
 * Enum de todas as habilidades disponíveis na Árvore de Habilidades.
 *
 * Habilidades são upgrades passivos e PERMANENTES desbloqueados com XP.
 * Os efeitos de cada habilidade persistem entre partidas.
 *
 * Organização em 3 tiers:
 *   Tier 1 – Sem pré-requisitos
 *   Tier 2 – Requer 1 habilidade do Tier 1
 *   Tier 3 – Requer 1 ou mais habilidades do Tier 2
 *
 * IMPORTANTE: Declare os pré-requisitos ANTES das habilidades que os usam
 *              para que as referências no enum sejam válidas em Java.
 */
public enum Habilidade {

    // ═══════════════════════════════════════════
    //   TIER 1 – Habilidades básicas
    // ═══════════════════════════════════════════

    /**
     * Aumenta o dano de cada tiro de 5 para 7.
     * Efeito simples e consistente ao longo de toda a partida.
     */
    TIRO_REFORCADO(
        "Tiro Reforçado",
        "+2 de dano por tiro (5 → 7). "
        + "Efeito permanente em todas as partidas.",
        20
    ),

    /**
     * Cada nova partida começa com o buff ESCUDO já ativo.
     * Se combinado com ESCUDO_DUPLO, o escudo inicial aguenta 2 invasões.
     */
    ESCUDO_INICIAL(
        "Escudo Inicial",
        "Começa cada partida com o Escudo ativo, "
        + "absorvendo 1 invasão da base.",
        30
    ),

    /**
     * +1 XP extra por invasor eliminado.
     * Sem esta habilidade: 10 XP/kill. Com ela: 11 XP/kill.
     */
    CACADOR(
        "Caçador",
        "+1 XP extra por invasor eliminado "
        + "(base 10 XP → 11 XP por morte).",
        25
    ),

    // ═══════════════════════════════════════════
    //   TIER 2 – Habilidades avançadas
    //   (requerem pelo menos 1 habilidade Tier 1)
    // ═══════════════════════════════════════════

    /**
     * Disparo Duplo sempre ativo: todo tiro atinge a rota atual
     * e as duas rotas adjacentes simultaneamente.
     * Pré-requisito: TIRO_REFORCADO.
     */
    ARTILHEIRO(
        "Artilheiro",
        "Disparo Duplo permanente: tiros atingem a rota "
        + "atual e as adjacentes.",
        55,
        TIRO_REFORCADO
    ),

    /**
     * O buff ESCUDO (obtido por power-up ou ESCUDO_INICIAL)
     * aguenta 2 invasões antes de ser quebrado.
     * Pré-requisito: ESCUDO_INICIAL.
     */
    ESCUDO_DUPLO(
        "Escudo Duplo",
        "O Escudo aguenta 2 invasões da base antes de quebrar.",
        65,
        ESCUDO_INICIAL
    ),

    /**
     * Power-ups caem a cada 3 rodadas em vez de 4.
     * Pré-requisito: CACADOR.
     */
    RADAR(
        "Radar",
        "Power-ups aparecem a cada 3 rodadas "
        + "(antes: a cada 4 rodadas).",
        45,
        CACADOR
    ),

    // ═══════════════════════════════════════════
    //   TIER 3 – Habilidades élite
    //   (requerem habilidades Tier 2)
    // ═══════════════════════════════════════════

    /**
     * Perfurador sempre ativo: tiros atravessam TODOS os invasores
     * da rota atual em vez de só o da frente.
     * Pré-requisito: ARTILHEIRO.
     */
    PERFURADOR_PASSIVO(
        "Canhão Perfurador",
        "Perfurador permanente: tiros atravessam "
        + "TODOS os invasores da rota.",
        110,
        ARTILHEIRO
    ),

    /**
     * Cada partida começa com os buffs OVERDRIVE (5 rodadas)
     * e TURBO (6 rodadas) já ativos.
     * Pré-requisitos: ESCUDO_DUPLO e RADAR.
     */
    COMANDO_SUPREMO(
        "Comando Supremo",
        "Começa cada partida com Overdrive (5 rod.) "
        + "e Turbo (6 rod.).",
        140,
        ESCUDO_DUPLO, RADAR
    );

    // ───────── Campos ─────────

    /** Nome legível exibido na interface. */
    public final String nome;

    /** Descrição detalhada do efeito. */
    public final String descricao;

    /** Custo em XP para desbloquear. */
    public final int custo;

    /** Habilidades que devem ser desbloqueadas antes desta. */
    public final Habilidade[] prerequisitos;

    // ───────── Construtores ─────────

    /** Tier 1: sem pré-requisitos. */
    Habilidade(String nome, String descricao, int custo) {
        this.nome = nome;
        this.descricao = descricao;
        this.custo = custo;
        this.prerequisitos = new Habilidade[0];
    }

    /** Tier 2/3: com pré-requisitos. */
    Habilidade(String nome, String descricao, int custo, Habilidade... prereqs) {
        this.nome = nome;
        this.descricao = descricao;
        this.custo = custo;
        this.prerequisitos = prereqs;
    }

    // ───────── Consultas ─────────

    /**
     * @return Tier desta habilidade (1, 2 ou 3)
     *         baseado na profundidade dos pré-requisitos.
     */
    public int getTier() {
        if (prerequisitos.length == 0) return 1;
        int maxPrereqTier = 0;
        for (Habilidade pre : prerequisitos) {
            maxPrereqTier = Math.max(maxPrereqTier, pre.getTier());
        }
        return maxPrereqTier + 1;
    }
}
