/**
 * Representa a nave de defesa controlada pelo jogador.
 *
 * A nave se posiciona em uma linha do campo de batalha e pode
 * mover-se verticalmente entre as linhas da matriz.
 */
public class Nave {

    // Índice da linha atual em que a nave está posicionada
    private int linhaAtual;

    // Número total de linhas do campo de batalha
    private int totalLinhas;

    /**
     * Cria a nave posicionada na linha inicial do campo.
     *
     * @param linhaInicial Linha de início (normalmente a linha central).
     * @param totalLinhas  Total de linhas do campo de batalha.
     */
    public Nave(int linhaInicial, int totalLinhas) {
        this.linhaAtual = linhaInicial;
        this.totalLinhas = totalLinhas;
    }

    /**
     * Move a nave uma linha acima.
     * Não ultrapassa o limite superior (linha 0).
     *
     * @return Mensagem informando o resultado do movimento.
     */
    public String subirLinha() {
        if (linhaAtual > 0) {
            linhaAtual--;
            return "Nave subiu para a linha " + linhaAtual + ".";
        }
        return "Já está na linha superior! Impossível subir.";
    }

    /**
     * Move a nave uma linha abaixo.
     * Não ultrapassa o limite inferior.
     *
     * @return Mensagem informando o resultado do movimento.
     */
    public String descerLinha() {
        if (linhaAtual < totalLinhas - 1) {
            linhaAtual++;
            return "Nave desceu para a linha " + linhaAtual + ".";
        }
        return "Já está na linha inferior! Impossível descer.";
    }

    /**
     * Retorna a linha atual da nave.
     *
     * @return Índice da linha atual.
     */
    public int getLinha() {
        return linhaAtual;
    }
}
