import java.io.*;
import java.util.*;

/**
 * Gerencia a progressão permanente do jogador entre partidas.
 *
 * Dados persistidos em arquivo "progressao.dat" na pasta raiz do jogo:
 *   - XP acumulado (não se perde ao perder)
 *   - Habilidades desbloqueadas na Árvore
 *
 * Implementada como Singleton para acesso global e consistente.
 *
 * Uso básico:
 *   Progressao p = Progressao.getInstance();
 *   p.adicionarXP(100);
 *   p.comprarHabilidade(Habilidade.TIRO_REFORCADO);
 *   boolean ativo = p.isHabilidadeAtiva(Habilidade.TIRO_REFORCADO);
 */
public class Progressao {

    /** Arquivo de persistência (criado na pasta de execução do jogo). */
    private static final String ARQUIVO = "progressao.dat";

    /** Instância única (Singleton). */
    private static Progressao INSTANCIA;

    // ─── Dados persistidos ───

    /** XP total acumulado (nunca decresce, mesmo ao perder). */
    private int xp;

    /** Conjunto de habilidades desbloqueadas. */
    private Set<Habilidade> habilidadesAtivas;

    // ─── Construtor privado ───

    private Progressao() {
        habilidadesAtivas = new HashSet<>();
        xp = 0;
        carregar();
    }

    /**
     * @return Instância única do sistema de progressão.
     */
    public static Progressao getInstance() {
        if (INSTANCIA == null) {
            INSTANCIA = new Progressao();
        }
        return INSTANCIA;
    }

    // ─── XP ───

    /**
     * Adiciona XP ao total acumulado e salva imediatamente.
     * O XP nunca é perdido ao perder uma partida.
     *
     * @param quantidade Quantidade de XP a adicionar (deve ser positiva).
     */
    public void adicionarXP(int quantidade) {
        if (quantidade > 0) {
            xp += quantidade;
            salvar();
        }
    }

    /** @return Total de XP acumulado pelo jogador. */
    public int getXP() {
        return xp;
    }

    // ─── Árvore de habilidades ───

    /**
     * Tenta comprar uma habilidade da Árvore.
     *
     * A compra falha se:
     *   - XP insuficiente
     *   - Habilidade já comprada
     *   - Pré-requisitos não atendidos
     *
     * @param h Habilidade a comprar.
     * @return true se a compra foi bem-sucedida.
     */
    public boolean comprarHabilidade(Habilidade h) {
        if (!podeComprar(h)) return false;

        xp -= h.custo;
        habilidadesAtivas.add(h);
        salvar();
        return true;
    }

    /**
     * Verifica se uma habilidade está ativa (desbloqueada).
     *
     * @param h Habilidade a verificar.
     * @return true se foi comprada.
     */
    public boolean isHabilidadeAtiva(Habilidade h) {
        return habilidadesAtivas.contains(h);
    }

    /**
     * Verifica se o jogador PODE comprar a habilidade agora:
     * XP suficiente, não comprada ainda e pré-requisitos atendidos.
     *
     * @param h Habilidade a verificar.
     * @return true se pode comprar.
     */
    public boolean podeComprar(Habilidade h) {
        if (habilidadesAtivas.contains(h)) return false;
        if (xp < h.custo)                  return false;
        for (Habilidade pre : h.prerequisitos) {
            if (!habilidadesAtivas.contains(pre)) return false;
        }
        return true;
    }

    /**
     * Verifica se todos os pré-requisitos de uma habilidade foram atendidos.
     *
     * @param h Habilidade a verificar.
     * @return true se todos os pré-requisitos estão ativos.
     */
    public boolean prereqAtendidos(Habilidade h) {
        for (Habilidade pre : h.prerequisitos) {
            if (!habilidadesAtivas.contains(pre)) return false;
        }
        return true;
    }

    /**
     * @return Conjunto imutável de habilidades ativas (para exibição).
     */
    public Set<Habilidade> getHabilidadesAtivas() {
        return Collections.unmodifiableSet(habilidadesAtivas);
    }

    // ─── Cálculo de XP por kill ───

    /**
     * Calcula o XP ganho por eliminar um invasor,
     * incluindo bônus da habilidade CACADOR se ativa.
     *
     * @return XP por kill (10 base + 1 se CACADOR ativo).
     */
    public int xpPorKill() {
        return 10 + (isHabilidadeAtiva(Habilidade.CACADOR) ? 1 : 0);
    }

    // ─── Persistência ───

    /**
     * Salva o estado atual em "progressao.dat".
     * Chamado automaticamente após qualquer mudança.
     */
    private void salvar() {
        Properties props = new Properties();
        props.setProperty("xp", String.valueOf(xp));
        for (Habilidade h : Habilidade.values()) {
            props.setProperty("hab." + h.name(),
                String.valueOf(habilidadesAtivas.contains(h)));
        }
        try (FileWriter fw = new FileWriter(ARQUIVO)) {
            props.store(fw, "Space Invaders – Progressao do Jogador");
        } catch (IOException e) {
            // Ignora silenciosamente — não crítico para o jogo
        }
    }

    /**
     * Carrega o estado salvo de "progressao.dat".
     * Se o arquivo não existir ou estiver corrompido, começa do zero.
     */
    private void carregar() {
        Properties props = new Properties();
        try (FileReader fr = new FileReader(ARQUIVO)) {
            props.load(fr);
            xp = Integer.parseInt(props.getProperty("xp", "0"));
            for (Habilidade h : Habilidade.values()) {
                if ("true".equals(props.getProperty("hab." + h.name()))) {
                    habilidadesAtivas.add(h);
                }
            }
        } catch (IOException | NumberFormatException e) {
            // Arquivo inexistente ou inválido — começa do zero
        }
    }
}
