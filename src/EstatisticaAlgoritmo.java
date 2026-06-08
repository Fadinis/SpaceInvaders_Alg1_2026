/**
 * Armazena as estatísticas coletadas durante a execução
 * de um módulo especial de ordenação (algoritmo de ordenação).
 *
 * Guarda: nome do algoritmo, linha em que foi aplicado,
 * número de comparações, número de trocas e tempo de execução.
 */
public class EstatisticaAlgoritmo {

    // Nome do algoritmo de ordenação utilizado
    private String nomeAlgoritmo;

    // Linha da matriz em que o algoritmo foi aplicado
    private int linhaAplicada;

    // Quantidade de comparações realizadas pelo algoritmo
    private long comparacoes;

    // Quantidade de trocas realizadas pelo algoritmo
    private long trocas;

    // Tempo de execução em nanossegundos
    private long tempoNanosegundos;

    /**
     * Construtor completo de EstatisticaAlgoritmo.
     *
     * @param nomeAlgoritmo     Nome do algoritmo usado.
     * @param linhaAplicada     Linha da matriz onde foi aplicado.
     * @param comparacoes       Número de comparações realizadas.
     * @param trocas            Número de trocas realizadas.
     * @param tempoNanosegundos Tempo de execução em nanossegundos.
     */
    public EstatisticaAlgoritmo(String nomeAlgoritmo, int linhaAplicada,
                                 long comparacoes, long trocas, long tempoNanosegundos) {
        this.nomeAlgoritmo = nomeAlgoritmo;
        this.linhaAplicada = linhaAplicada;
        this.comparacoes = comparacoes;
        this.trocas = trocas;
        this.tempoNanosegundos = tempoNanosegundos;
    }

    // ──────────────── Getters ────────────────

    public String getNomeAlgoritmo() {
        return nomeAlgoritmo;
    }

    public int getLinhaAplicada() {
        return linhaAplicada;
    }

    public long getComparacoes() {
        return comparacoes;
    }

    public long getTrocas() {
        return trocas;
    }

    public long getTempoNanosegundos() {
        return tempoNanosegundos;
    }

    /**
     * Retorna o tempo de execução convertido para milissegundos.
     *
     * @return Tempo em milissegundos (double para maior precisão).
     */
    public double getTempoMillisegundos() {
        return tempoNanosegundos / 1_000_000.0;
    }

    /**
     * Exibe as estatísticas do algoritmo de forma legível.
     *
     * @return String formatada com todas as estatísticas.
     */
    @Override
    public String toString() {
        return String.format(
            "  Algoritmo    : %s%n" +
            "  Linha        : %d%n" +
            "  Comparações  : %d%n" +
            "  Trocas       : %d%n" +
            "  Tempo        : %.4f ms",
            nomeAlgoritmo,
            linhaAplicada,
            comparacoes,
            trocas,
            getTempoMillisegundos()
        );
    }
}
