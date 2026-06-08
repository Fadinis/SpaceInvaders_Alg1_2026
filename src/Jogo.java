import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Controlador do jogo Space Invaders – Algorithmic Defense.
 *
 * Gerencia o estado completo da partida sem realizar nenhuma I/O de console.
 *
 * Integração com Progressao (habilidades permanentes):
 *   - Aplica efeitos das habilidades no construtor (ESCUDO_INICIAL, COMANDO_SUPREMO)
 *   - Aplica bônus passivos de ataque (TIRO_REFORCADO, ARTILHEIRO, PERFURADOR_PASSIVO)
 *   - Concede XP (base 10 + 1 se CACADOR) para cada invasor eliminado
 *   - Respeita RADAR para intervalo de spawn de power-ups
 *   - ESCUDO_DUPLO: escudo inicial aguenta 2 invasões
 *
 * Buffs temporários (PowerUp coletados em jogo):
 *   - DISPARO_DUPLO, OVERDRIVE, ESCUDO, PERFURADOR, TURBO
 *   - Duram N rodadas após coleta, então expiram
 *
 * Timer de power-up: independente dos rounds — chamado por JanelaJogo
 *   a cada 2 000ms via `avancarQuedaPowerUps()`.
 */
public class Jogo {

    // ─────────── Configurações da partida ───────────

    /** Número de linhas (rotas) do campo de batalha. */
    public static final int LINHAS             = 8;

    /** Número de colunas (profundidade) do campo de batalha. (Maior para progressão mais lenta) */
    public static final int COLUNAS            = 16;

    /** Quantidade de rodadas que o jogador precisa sobreviver para vencer. */
    public static final int RODADAS_PARA_VENCER = 25;

    /** Intervalo padrão de rodadas entre cada spawn de power-up. */
    private static final int RODADAS_POR_POWERUP_PADRAO = 4;

    /** Intervalo com habilidade RADAR ativa. */
    private static final int RODADAS_POR_POWERUP_RADAR  = 3;

    /** Máximo de power-ups caindo simultaneamente. */
    private static final int MAX_POWERUPS_TELA = 2;

    /** Dano base por tiro (sem nenhum buff ou habilidade). */
    public static final int DANO_BASE = 5;

    // ─────────── Nomes dos módulos ───────────

    /** Nomes dos 6 módulos de defesa, exibidos na interface. */
    public static final String[] NOMES_MODULOS = {
        "Selection Sort – Scanner de Prioridade",
        "Insertion Sort – Reorganização Tática",
        "Bubble Sort    – Pulso de Impacto",
        "Merge Sort     – Divisão de Esquadrilha",
        "Quick Sort     – Ataque Hiperluz",
        "Heap Sort      – Domínio Orbital"
    };

    // ─────────── Componentes do jogo ───────────
    private CampoBatalha campo;
    private Nave         nave;
    private Ordenadores  ordenadores;
    private Random       rng;

    // ─────────── Estado da partida ───────────
    private List<EstatisticaAlgoritmo> estatisticas;
    private boolean[] modulosUsados;
    private int       rodada;
    private int       vidas; // vidas/pontos de integridade da base
    private boolean   jogoAtivo;
    private boolean   vitoria;
    private String    ultimaMensagem;
    private int       xpGanhoPartida; // XP acumulado nesta sessão de partida

    // ─────────── Posição do último ataque (para animação) ───────────
    private int ultimoAtaqueRow = -1;
    private int ultimoAtaqueCol = -1;

    // ─────────── Power-ups ───────────
    private List<PowerUp> powerUpsNaTela;
    private List<PowerUp> buffsAtivos;

    // ─────────── Construtor ───────────

    /**
     * Constrói e inicializa uma nova partida.
     * Aplica habilidades permanentes da Progressao e popula o campo.
     */
    public Jogo() {
        campo         = new CampoBatalha(LINHAS, COLUNAS);
        nave          = new Nave(LINHAS / 2, LINHAS);
        ordenadores   = new Ordenadores();
        rng           = new Random();
        estatisticas  = new ArrayList<>();
        modulosUsados = new boolean[6];
        powerUpsNaTela = new ArrayList<>();
        buffsAtivos    = new ArrayList<>();
        rodada        = 1;
        vidas         = 3; // três vidas por padrão
        jogoAtivo     = true;
        vitoria       = false;
        xpGanhoPartida = 0;
        ultimaMensagem = "Missão iniciada! Defenda a Terra, Comandante!";

        campo.popularCampoInicial();

        // Aplica habilidades permanentes desbloqueadas na Árvore
        aplicarHabilidadesIniciais();
    }

    /**
     * Aplica os efeitos de habilidades permanentes que entram em vigor
     * no início da partida (ex.: ESCUDO_INICIAL, COMANDO_SUPREMO).
     */
    private void aplicarHabilidadesIniciais() {
        Progressao prog = Progressao.getInstance();

        // ESCUDO_INICIAL: começa com escudo ativo
        if (prog.isHabilidadeAtiva(Habilidade.ESCUDO_INICIAL)) {
            // ESCUDO_DUPLO: escudo aguenta 2 invasões
            int hits = prog.isHabilidadeAtiva(Habilidade.ESCUDO_DUPLO) ? 2 : 1;
            adicionarBuff(PowerUp.Tipo.ESCUDO, hits);
        }

        // COMANDO_SUPREMO: começa com Overdrive (5 rodadas) + Turbo (6 rodadas)
        if (prog.isHabilidadeAtiva(Habilidade.COMANDO_SUPREMO)) {
            adicionarBuff(PowerUp.Tipo.OVERDRIVE, 5);
            adicionarBuff(PowerUp.Tipo.TURBO,     6);
        }
    }

    /**
     * Cria e ativa um buff diretamente (usado para habilidades iniciais).
     *
     * @param tipo     Tipo do power-up a ativar.
     * @param duracao  Duração em rodadas (-1 = até evento).
     */
    private void adicionarBuff(PowerUp.Tipo tipo, int duracao) {
        // Usa rota/prof fictícios pois o item não aparece na tela
        PowerUp buff = new PowerUp(-1, -1, tipo, duracao);
        buff.coletar();
        buffsAtivos.add(buff);
    }

    // ─────────── Ações do jogador ───────────

    /**
     * Move a nave uma posição à esquerda (rota anterior).
     * @return Mensagem de resultado.
     */
    public String moverCima() {
        ultimaMensagem = nave.subirLinha();
        return ultimaMensagem;
    }

    /**
     * Move a nave uma posição à direita (próxima rota).
     * @return Mensagem de resultado.
     */
    public String moverBaixo() {
        ultimaMensagem = nave.descerLinha();
        return ultimaMensagem;
    }

    /**
     * Ataca os invasores na rota atual da nave.
     *
     * Aplica buffs temporários e habilidades passivas:
     *   - TIRO_REFORCADO     (hab): +2 dano base (5→7)
     *   - OVERDRIVE          (buf): multiplicador ×3
     *   - PERFURADOR_PASSIVO (hab): atinge todos da rota
     *   - PERFURADOR         (buf): atinge todos da rota
     *   - ARTILHEIRO         (hab): disparo duplo passivo
     *   - DISPARO_DUPLO      (buf): disparo duplo temporário
     *
     * Concede XP pela quantidade de inimigos eliminados.
     *
     * @return Mensagem de resultado do ataque.
     */
    public String atacar() {
        Progressao prog = Progressao.getInstance();

        // ── Calcular dano efetivo ──
        int danoBase = DANO_BASE;
        if (prog.isHabilidadeAtiva(Habilidade.TIRO_REFORCADO)) danoBase += 2; // 5→7

        int mult = isBuffAtivo(PowerUp.Tipo.OVERDRIVE) ? 3 : 1;
        int danoFinal = danoBase * mult;

        int rotaAtual = nave.getLinha();

        // Registra alvo para animação
        ultimoAtaqueRow = rotaAtual;
        ultimoAtaqueCol = campo.encontrarInvasorMaisFrente(rotaAtual, 0);

        // Contagem de eliminados antes do ataque (para XP)
        int eliminadosAntes = campo.getInvasoresEliminados();

        StringBuilder resultado = new StringBuilder();

        boolean perfurador = isBuffAtivo(PowerUp.Tipo.PERFURADOR)
                          || prog.isHabilidadeAtiva(Habilidade.PERFURADOR_PASSIVO);
        boolean duplo = isBuffAtivo(PowerUp.Tipo.DISPARO_DUPLO)
                     || prog.isHabilidadeAtiva(Habilidade.ARTILHEIRO);

        // ── Ataque principal ──
        if (perfurador) {
            resultado.append(campo.atacarLinhaInteira(rotaAtual, mult, danoBase));
            ultimoAtaqueCol = Math.max(0, COLUNAS / 3); // laser mais visível
        } else if (danoFinal > DANO_BASE) {
            resultado.append(campo.atacarLinhaComDano(rotaAtual, mult, danoBase));
        } else {
            resultado.append(campo.atacarLinha(rotaAtual));
        }

        // ── Disparo duplo (rotas adjacentes) ──
        if (duplo) {
            if (rotaAtual > 0) {
                resultado.append(" │ ");
                if (perfurador) {
                    resultado.append(campo.atacarLinhaInteira(rotaAtual - 1, mult, danoBase));
                } else if (danoFinal > DANO_BASE) {
                    resultado.append(campo.atacarLinhaComDano(rotaAtual - 1, mult, danoBase));
                } else {
                    resultado.append(campo.atacarLinha(rotaAtual - 1));
                }
            }
            if (rotaAtual < LINHAS - 1) {
                resultado.append(" │ ");
                if (perfurador) {
                    resultado.append(campo.atacarLinhaInteira(rotaAtual + 1, mult, danoBase));
                } else if (danoFinal > DANO_BASE) {
                    resultado.append(campo.atacarLinhaComDano(rotaAtual + 1, mult, danoBase));
                } else {
                    resultado.append(campo.atacarLinha(rotaAtual + 1));
                }
            }
        }

        // ── Calcular e conceder XP ──
        int novosEliminados = campo.getInvasoresEliminados() - eliminadosAntes;
        if (novosEliminados > 0) {
            int xpGanho = novosEliminados * prog.xpPorKill();
            xpGanhoPartida += xpGanho;
            prog.adicionarXP(xpGanho);
            resultado.append("  [+").append(xpGanho).append(" XP]");
        }

        ultimaMensagem = resultado.toString();
        verificarFimDeJogo();
        return ultimaMensagem;
    }

    /**
     * Avança para a próxima rodada.
     *
     * Sequência:
     *   1. Incrementa contador de rodadas
     *   2. Decrementa buffs temporários ativos
     *   3. Invasores avançam (verifica ESCUDO antes de decretar derrota)
     *   4. Novos invasores surgem
     *   5. Spawna power-up conforme intervalo (RADAR reduz de 4 para 3)
     *   6. Verifica condições de fim de jogo
     */
    public String proximaRodada() {
        rodada++;

        // Buffs temporários perdem 1 rodada de duração
        decrementarBuffs();

        // Invasores avançam
        boolean invadida = campo.avancarInvasores();
        if (invadida) {
            if (isBuffAtivo(PowerUp.Tipo.ESCUDO)) {
                usarUmaCarregaEscudo();
                campo.limparBase(); // limpa a base pois o escudo destruiu a ameaça
            } else {
                vidas--;
                campo.limparBase(); // limpa a base pra o jogador tentar consertar
                
                if (vidas > 0) {
                    ultimaMensagem = "💥 BASE ATINGIDA! Restam " + vidas + " vidas!";
                } else {
                    jogoAtivo      = false;
                    vitoria        = false;
                    ultimaMensagem = "DERROTA! A Base Terrestre foi destruída!";
                    return ultimaMensagem;
                }
            }
        }

        campo.gerarInvasores();

        // Spawn de power-up
        Progressao prog = Progressao.getInstance();
        int intervalo = prog.isHabilidadeAtiva(Habilidade.RADAR)
                      ? RODADAS_POR_POWERUP_RADAR
                      : RODADAS_POR_POWERUP_PADRAO;
        if (rodada % intervalo == 0) {
            gerarPowerUp();
        }

        verificarFimDeJogo();

        if (jogoAtivo && !invadida) {
            ultimaMensagem = "Rodada " + rodada + " — Invasores avançando!";
        }
        return ultimaMensagem;
    }

    /**
     * Consome uma carga do escudo ativo.
     * - Se escudo tem duração fixa (>0): decrementa 1 carga
     * - Se escudo tem duração -1 (power-up): consome totalmente
     */
    private void usarUmaCarregaEscudo() {
        for (PowerUp buff : buffsAtivos) {
            if (buff.getTipo() == PowerUp.Tipo.ESCUDO && buff.isBuffAtivo()) {
                int dur = buff.getDuracaoRestante();
                if (dur < 0) {
                    buff.consumir(); // power-up de escudo: uso único
                    ultimaMensagem = "🛡 ESCUDO absorveu 1 invasão!";
                } else if (dur > 0) {
                    buff.decrementarDuracao(); // ESCUDO_DUPLO: perde 1 das N cargas
                    int restantes = buff.getDuracaoRestante();
                    ultimaMensagem = "🛡 ESCUDO! " + (restantes > 0
                        ? restantes + " carga(s) restante(s)."
                        : "Escudo quebrado!");
                }
                return;
            }
        }
    }

    /**
     * Ativa um módulo especial de ordenação na rota atual da nave.
     * Cada módulo só pode ser usado uma vez por partida.
     */
    public String usarModulo(int indice) {
        if (indice < 0 || indice >= 6) {
            ultimaMensagem = "Módulo inválido.";
            return ultimaMensagem;
        }
        if (modulosUsados[indice]) {
            ultimaMensagem = "Módulo [" + NOMES_MODULOS[indice].split("–")[0].trim()
                           + "] já foi utilizado nesta missão!";
            return ultimaMensagem;
        }

        int    rotaAtual    = nave.getLinha();
        int[]  linhaOrdenar = campo.obterLinha(rotaAtual);
        EstatisticaAlgoritmo stat = aplicarAlgoritmo(indice, linhaOrdenar, rotaAtual);
        if (stat == null) {
            ultimaMensagem = "Erro ao ativar módulo.";
            return ultimaMensagem;
        }

        campo.aplicarOrdenacao(rotaAtual, linhaOrdenar);
        modulosUsados[indice] = true;
        estatisticas.add(stat);

        String nomeAbrev = NOMES_MODULOS[indice].split("–")[0].trim();
        ultimaMensagem = "Módulo [" + nomeAbrev + "] ativado — Rota " + rotaAtual + " reorganizada!";
        return ultimaMensagem;
    }

    // ─────────── Sistema de power-ups ───────────

    /**
     * Gera um novo power-up no topo de uma rota aleatória.
     * Não gera se o limite na tela foi atingido ou o buff já está ativo.
     */
    private void gerarPowerUp() {
        if (powerUpsNaTela.size() >= MAX_POWERUPS_TELA) return;
        PowerUp.Tipo[] tipos = PowerUp.Tipo.values();
        PowerUp.Tipo tipo    = tipos[rng.nextInt(tipos.length)];
        if (isBuffAtivo(tipo)) return;

        int rota = rng.nextInt(LINHAS);
        powerUpsNaTela.add(new PowerUp(rota, COLUNAS - 1, tipo));
        ultimaMensagem = "⭐ POWER-UP [" + tipo.nome + "] na R" + rota
                       + "! Mova o canhão para coletar!";
    }

    /**
     * Avança a queda dos power-ups na tela (chamado pelo timer independente 2s).
     * Coleta automaticamente ao sair da grade se o canhão está no mesmo rota.
     *
     * @return Mensagem de coleta, ou null.
     */
    public String avancarQuedaPowerUps() {
        if (!jogoAtivo) return null;

        String mensagemColeta = null;
        Iterator<PowerUp> it = powerUpsNaTela.iterator();
        while (it.hasNext()) {
            PowerUp pu = it.next();
            pu.cair();

            if (pu.getProfundidade() < 0) {
                if (pu.getRota() == nave.getLinha()) {
                    pu.coletar();
                    buffsAtivos.add(pu);
                    mensagemColeta = "⭐ " + pu.getTipo().nome.toUpperCase()
                                   + " COLETADO! " + pu.getTipo().descricao;
                    ultimaMensagem = mensagemColeta;
                }
                it.remove();
            }
        }
        return mensagemColeta;
    }

    /** Decrementa a duração de todos os buffs ativos; remove os expirados. */
    private void decrementarBuffs() {
        Iterator<PowerUp> it = buffsAtivos.iterator();
        while (it.hasNext()) {
            PowerUp buff = it.next();
            // Não decrementa buffs de escudo (eles são gerenciados por uso)
            if (buff.getTipo() == PowerUp.Tipo.ESCUDO) continue;
            if (!buff.decrementarDuracao()) {
                it.remove();
            }
        }
        // Remove buffs de escudo já consumidos
        buffsAtivos.removeIf(b -> b.getTipo() == PowerUp.Tipo.ESCUDO && !b.isBuffAtivo());
    }

    /**
     * Verifica se um buff temporário do tipo está ativo.
     * Considera apenas buffs coletados em jogo (não habilidades passivas, que
     * são verificadas diretamente via Progressao.getInstance()).
     *
     * @param tipo Tipo do power-up.
     * @return true se ativo.
     */
    public boolean isBuffAtivo(PowerUp.Tipo tipo) {
        for (PowerUp buff : buffsAtivos) {
            if (buff.getTipo() == tipo && buff.isBuffAtivo()) return true;
        }
        return false;
    }

    /**
     * @return Tipo de buff dominante para compatibilidade com código legado.
     */
    public PowerUp.Tipo getBuffVisualAtivo() {
        List<PowerUp.Tipo> todos = getBuffsVisuaisAtivos();
        return todos.isEmpty() ? null : todos.get(0);
    }

    /**
     * Retorna TODOS os buffs visuais ativos simultaneamente.
     *
     * Inclui buffs temporários coletados em jogo (PowerUp) E os efeitos
     * de habilidades passivas da Árvore (ARTILHEIRO → DISPARO_DUPLO,
     * PERFURADOR_PASSIVO → PERFURADOR).
     *
     * Usado pelo PainelCampo para empilhar todos os efeitos visuais
     * sobre o canhão e misturar as cores proporcionalmente.
     *
     * @return Lista ordenada de tipos de buff visuais ativos.
     */
    public List<PowerUp.Tipo> getBuffsVisuaisAtivos() {
        Progressao prog = Progressao.getInstance();
        List<PowerUp.Tipo> resultado = new ArrayList<>();

        // Buffs temporários coletados em jogo
        for (PowerUp.Tipo t : PowerUp.Tipo.values()) {
            if (isBuffAtivo(t)) resultado.add(t);
        }

        // Habilidades passivas da Árvore (adiciona visual correspondente se não redundante)
        if (prog.isHabilidadeAtiva(Habilidade.ARTILHEIRO)
                && !resultado.contains(PowerUp.Tipo.DISPARO_DUPLO)) {
            resultado.add(PowerUp.Tipo.DISPARO_DUPLO);
        }
        if (prog.isHabilidadeAtiva(Habilidade.PERFURADOR_PASSIVO)
                && !resultado.contains(PowerUp.Tipo.PERFURADOR)) {
            resultado.add(PowerUp.Tipo.PERFURADOR);
        }

        return resultado;
    }

    // ─────────── Algoritmos de ordenação ───────────

    private EstatisticaAlgoritmo aplicarAlgoritmo(int indice, int[] vetor, int linha) {
        switch (indice) {
            case 0: return ordenadores.selectionSort(vetor, linha);
            case 1: return ordenadores.insertionSort(vetor, linha);
            case 2: return ordenadores.bubbleSort(vetor,    linha);
            case 3: return ordenadores.mergeSort(vetor,     linha);
            case 4: return ordenadores.quickSort(vetor,     linha);
            case 5: return ordenadores.heapSort(vetor,      linha);
            default: return null;
        }
    }

    // ─────────── Fim de jogo ───────────

    private void verificarFimDeJogo() {
        if (!jogoAtivo) return;
        if (campo.campoCheio()) {
            jogoAtivo = false; vitoria = false;
            ultimaMensagem = "DERROTA! O campo foi completamente tomado pelos invasores!";
        } else if (campo.semInvasores()) {
            jogoAtivo = true; vitoria = false; // limpar campo: gerar nova onda
            ultimaMensagem = "Campo limpo! Nova onda de invasores chegando!";
        } else if (rodada > RODADAS_PARA_VENCER) {
            jogoAtivo = false; vitoria = false;
            ultimaMensagem = "DERROTA! O tempo acabou — os invasores persistem no setor!";
        }
    }

    // ─────────── Getters ───────────

    public CampoBatalha getCampo()                        { return campo; }
    public Nave getNave()                                 { return nave; }
    public int getRodada()                                { return rodada; }
    public int getVidas()                                 { return vidas; }
    public boolean isJogoAtivo()                          { return jogoAtivo; }
    public boolean isVitoria()                            { return vitoria; }
    public String getUltimaMensagem()                     { return ultimaMensagem; }
    public boolean[] getModulosUsados()                   { return modulosUsados; }
    public List<EstatisticaAlgoritmo> getEstatisticas()   { return estatisticas; }
    public int getUltimoAtaqueRow()                       { return ultimoAtaqueRow; }
    public int getUltimoAtaqueCol()                       { return ultimoAtaqueCol; }
    public List<PowerUp> getPowerUpsNaTela()              { return powerUpsNaTela; }
    public List<PowerUp> getBuffsAtivos()                 { return buffsAtivos; }

    /** @return XP ganho nesta partida (para exibição no HUD). */
    public int getXPGanhoPartida()                        { return xpGanhoPartida; }
}
