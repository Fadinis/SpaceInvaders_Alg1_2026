/**
 * Implementa os 6 módulos especiais de defesa da nave.
 *
 * Cada módulo é um algoritmo de ordenação clássico que reorganiza
 * os invasores da linha atual em ordem crescente de energia,
 * permitindo ações táticas mais eficientes.
 *
 * Algoritmos disponíveis:
 *   1. Selection Sort – Scanner de Prioridade
 *   2. Insertion Sort – Reorganização Tática
 *   3. Bubble Sort    – Pulso de Impacto
 *   4. Merge Sort     – Divisão de Esquadrilha (recursivo)
 *   5. Quick Sort     – Ataque Hiperluz (recursivo)
 *   6. Heap Sort      – Domínio Orbital
 *
 * IMPORTANTE: Nenhum método usa bibliotecas de ordenação prontas
 * (ex.: Arrays.sort()). Toda lógica é implementada manualmente.
 *
 * Cada execução retorna uma EstatisticaAlgoritmo com:
 *   - número de comparações;
 *   - número de trocas;
 *   - tempo de execução em nanossegundos.
 */
public class Ordenadores {

    // ────────────── Módulo 1: Selection Sort ──────────────

    /**
     * Selection Sort – "Scanner de Prioridade"
     *
     * Em cada passagem, seleciona o menor elemento ainda não ordenado
     * e o coloca na posição correta.
     * Complexidade: O(n²) comparações, O(n) trocas.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo selectionSort(int[] vetor, int linhaAtual) {
        long comparacoes = 0;
        long trocas = 0;
        long inicio = System.nanoTime();

        int tamanho = vetor.length;

        for (int i = 0; i < tamanho - 1; i++) {
            int indiceMenor = i;

            // Encontra o menor elemento no subvetor restante
            for (int j = i + 1; j < tamanho; j++) {
                comparacoes++;
                if (vetor[j] < vetor[indiceMenor]) {
                    indiceMenor = j;
                }
            }

            // Troca o menor com o elemento na posição i
            if (indiceMenor != i) {
                int temporario = vetor[i];
                vetor[i] = vetor[indiceMenor];
                vetor[indiceMenor] = temporario;
                trocas++;
            }
        }

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Selection Sort – Scanner de Prioridade",
                                        linhaAtual, comparacoes, trocas, tempo);
    }

    // ────────────── Módulo 2: Insertion Sort ──────────────

    /**
     * Insertion Sort – "Reorganização Tática"
     *
     * Percorre o vetor inserindo cada elemento na posição correta
     * em relação à parte já ordenada.
     * Complexidade: O(n²) no pior caso, eficiente para vetores quase ordenados.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo insertionSort(int[] vetor, int linhaAtual) {
        long comparacoes = 0;
        long trocas = 0;
        long inicio = System.nanoTime();

        int tamanho = vetor.length;

        for (int i = 1; i < tamanho; i++) {
            int chave = vetor[i];
            int j = i - 1;

            // Desloca elementos maiores que 'chave' uma posição à frente
            while (j >= 0 && vetor[j] > chave) {
                comparacoes++;
                vetor[j + 1] = vetor[j];
                trocas++;
                j--;
            }

            // Conta a última comparação que parou o loop (quando não entrou ou saiu)
            if (j >= 0) {
                comparacoes++;
            }

            vetor[j + 1] = chave;
        }

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Insertion Sort – Reorganização Tática",
                                        linhaAtual, comparacoes, trocas, tempo);
    }

    // ────────────── Módulo 3: Bubble Sort ──────────────

    /**
     * Bubble Sort – "Pulso de Impacto"
     *
     * Compara pares adjacentes e os troca quando estão fora de ordem,
     * "borbulhando" os maiores para o final.
     * Possui otimização com flag: encerra cedo se não houver trocas.
     * Complexidade: O(n²) no pior caso, O(n) no melhor caso.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo bubbleSort(int[] vetor, int linhaAtual) {
        long comparacoes = 0;
        long trocas = 0;
        long inicio = System.nanoTime();

        int tamanho = vetor.length;
        boolean houveTroca;

        for (int i = 0; i < tamanho - 1; i++) {
            houveTroca = false;

            for (int j = 0; j < tamanho - 1 - i; j++) {
                comparacoes++;
                if (vetor[j] > vetor[j + 1]) {
                    // Troca os elementos adjacentes
                    int temporario = vetor[j];
                    vetor[j] = vetor[j + 1];
                    vetor[j + 1] = temporario;
                    trocas++;
                    houveTroca = true;
                }
            }

            // Se não houve trocas, o vetor já está ordenado
            if (!houveTroca) {
                break;
            }
        }

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Bubble Sort – Pulso de Impacto",
                                        linhaAtual, comparacoes, trocas, tempo);
    }

    // ────────────── Módulo 4: Merge Sort ──────────────

    /**
     * Merge Sort – "Divisão de Esquadrilha" (recursivo)
     *
     * Divide o vetor ao meio recursivamente até obter subvetores de
     * tamanho 1 e os combina em ordem crescente.
     * Complexidade: O(n log n) sempre.
     *
     * Este método é o ponto de entrada público. Cria os contadores
     * compartilhados e delega para o método recursivo.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo mergeSort(int[] vetor, int linhaAtual) {
        long[] contadores = new long[2]; // [0] = comparações, [1] = trocas
        long inicio = System.nanoTime();

        mergeSortRecursivo(vetor, 0, vetor.length - 1, contadores);

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Merge Sort – Divisão de Esquadrilha",
                                        linhaAtual, contadores[0], contadores[1], tempo);
    }

    /**
     * Parte recursiva do Merge Sort.
     *
     * Divide o subvetor [esquerda..direita] ao meio,
     * ordena cada metade recursivamente e combina os resultados.
     *
     * @param vetor      Array sendo ordenado.
     * @param esquerda   Índice inicial do subvetor atual.
     * @param direita    Índice final do subvetor atual.
     * @param contadores Array com [comparações, trocas].
     */
    private void mergeSortRecursivo(int[] vetor, int esquerda, int direita, long[] contadores) {
        if (esquerda >= direita) {
            return; // Caso base: subvetor de tamanho 0 ou 1
        }

        int meio = (esquerda + direita) / 2;

        // Ordena a metade esquerda
        mergeSortRecursivo(vetor, esquerda, meio, contadores);

        // Ordena a metade direita
        mergeSortRecursivo(vetor, meio + 1, direita, contadores);

        // Combina as duas metades ordenadas
        mesclar(vetor, esquerda, meio, direita, contadores);
    }

    /**
     * Mescla dois subvetores ordenados em um único vetor ordenado.
     *
     * @param vetor      Array sendo mesclado.
     * @param esquerda   Início do primeiro subvetor.
     * @param meio       Fim do primeiro / início do segundo subvetor.
     * @param direita    Fim do segundo subvetor.
     * @param contadores Array com [comparações, trocas].
     */
    private void mesclar(int[] vetor, int esquerda, int meio, int direita, long[] contadores) {
        int tamanhoEsq = meio - esquerda + 1;
        int tamanhoDir = direita - meio;

        // Cria subvetores temporários
        int[] subEsquerda = new int[tamanhoEsq];
        int[] subDireita = new int[tamanhoDir];

        for (int i = 0; i < tamanhoEsq; i++) {
            subEsquerda[i] = vetor[esquerda + i];
        }
        for (int j = 0; j < tamanhoDir; j++) {
            subDireita[j] = vetor[meio + 1 + j];
        }

        int i = 0, j = 0, k = esquerda;

        // Mescla os dois subvetores comparando elemento a elemento
        while (i < tamanhoEsq && j < tamanhoDir) {
            contadores[0]++; // comparação
            if (subEsquerda[i] <= subDireita[j]) {
                vetor[k] = subEsquerda[i];
                i++;
            } else {
                vetor[k] = subDireita[j];
                j++;
                contadores[1]++; // "troca" = deslocamento da direita
            }
            k++;
        }

        // Copia os elementos restantes da metade esquerda
        while (i < tamanhoEsq) {
            vetor[k] = subEsquerda[i];
            i++;
            k++;
        }

        // Copia os elementos restantes da metade direita
        while (j < tamanhoDir) {
            vetor[k] = subDireita[j];
            j++;
            k++;
        }
    }

    // ────────────── Módulo 5: Quick Sort ──────────────

    /**
     * Quick Sort – "Ataque Hiperluz" (recursivo)
     *
     * Escolhe um pivô, particiona o vetor em elementos menores e maiores
     * e ordena cada partição recursivamente.
     * Complexidade: O(n log n) médio, O(n²) pior caso.
     *
     * Este método é o ponto de entrada público.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo quickSort(int[] vetor, int linhaAtual) {
        long[] contadores = new long[2]; // [0] = comparações, [1] = trocas
        long inicio = System.nanoTime();

        quickSortRecursivo(vetor, 0, vetor.length - 1, contadores);

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Quick Sort – Ataque Hiperluz",
                                        linhaAtual, contadores[0], contadores[1], tempo);
    }

    /**
     * Parte recursiva do Quick Sort.
     *
     * @param vetor      Array sendo ordenado.
     * @param inicio     Índice inicial do subvetor atual.
     * @param fim        Índice final do subvetor atual.
     * @param contadores Array com [comparações, trocas].
     */
    private void quickSortRecursivo(int[] vetor, int inicio, int fim, long[] contadores) {
        if (inicio >= fim) {
            return; // Caso base: subvetor de tamanho 0 ou 1
        }

        int indicePivo = particionar(vetor, inicio, fim, contadores);

        // Ordena a partição à esquerda do pivô
        quickSortRecursivo(vetor, inicio, indicePivo - 1, contadores);

        // Ordena a partição à direita do pivô
        quickSortRecursivo(vetor, indicePivo + 1, fim, contadores);
    }

    /**
     * Particiona o vetor em torno do pivô (último elemento).
     *
     * Todos os elementos menores ou iguais ao pivô ficam à esquerda;
     * os maiores, à direita.
     *
     * @param vetor      Array sendo particionado.
     * @param inicio     Índice inicial.
     * @param fim        Índice final (pivô).
     * @param contadores Array com [comparações, trocas].
     * @return Índice final do pivô após o particionamento.
     */
    private int particionar(int[] vetor, int inicio, int fim, long[] contadores) {
        int pivo = vetor[fim];
        int i = inicio - 1; // Índice do menor elemento

        for (int j = inicio; j < fim; j++) {
            contadores[0]++; // comparação
            if (vetor[j] <= pivo) {
                i++;
                // Troca vetor[i] com vetor[j]
                int temporario = vetor[i];
                vetor[i] = vetor[j];
                vetor[j] = temporario;
                contadores[1]++; // troca
            }
        }

        // Coloca o pivô na posição correta
        int temporario = vetor[i + 1];
        vetor[i + 1] = vetor[fim];
        vetor[fim] = temporario;
        contadores[1]++; // troca do pivô

        return i + 1;
    }

    // ────────────── Módulo 6: Heap Sort ──────────────

    /**
     * Heap Sort – "Domínio Orbital"
     *
     * Constrói um max-heap com o vetor e extrai os elementos em ordem,
     * reconstituindo o heap a cada extração.
     * Complexidade: O(n log n) sempre, in-place.
     *
     * @param vetor       Array da linha a ser ordenado (modificado in-place).
     * @param linhaAtual  Linha do campo onde o módulo está sendo aplicado.
     * @return Estatísticas de execução do algoritmo.
     */
    public EstatisticaAlgoritmo heapSort(int[] vetor, int linhaAtual) {
        long comparacoes = 0;
        long trocas = 0;
        long inicio = System.nanoTime();

        int tamanho = vetor.length;

        // Fase 1: Constrói o max-heap (heapify de baixo para cima)
        for (int i = tamanho / 2 - 1; i >= 0; i--) {
            long[] cont = heapify(vetor, tamanho, i);
            comparacoes += cont[0];
            trocas += cont[1];
        }

        // Fase 2: Extrai elementos do heap um por um
        for (int i = tamanho - 1; i > 0; i--) {
            // Move a raiz (maior elemento) para o final
            int temporario = vetor[0];
            vetor[0] = vetor[i];
            vetor[i] = temporario;
            trocas++;

            // Reconstrói o heap para o subvetor reduzido
            long[] cont = heapify(vetor, i, 0);
            comparacoes += cont[0];
            trocas += cont[1];
        }

        long tempo = System.nanoTime() - inicio;
        return new EstatisticaAlgoritmo("Heap Sort – Domínio Orbital",
                                        linhaAtual, comparacoes, trocas, tempo);
    }

    /**
     * Garante a propriedade de max-heap para a subárvore enraizada no índice 'i'.
     *
     * @param vetor   Array que representa o heap.
     * @param tamanho Tamanho do heap atual.
     * @param i       Índice da raiz da subárvore a ser ajustada.
     * @return Array long[2]: [comparações, trocas] realizadas.
     */
    private long[] heapify(int[] vetor, int tamanho, int i) {
        long comparacoes = 0;
        long trocas = 0;

        int maior = i;       // Considera a raiz como o maior
        int filho1 = 2 * i + 1; // Filho esquerdo
        int filho2 = 2 * i + 2; // Filho direito

        // Verifica se o filho esquerdo é maior que a raiz
        if (filho1 < tamanho) {
            comparacoes++;
            if (vetor[filho1] > vetor[maior]) {
                maior = filho1;
            }
        }

        // Verifica se o filho direito é maior que o atual maior
        if (filho2 < tamanho) {
            comparacoes++;
            if (vetor[filho2] > vetor[maior]) {
                maior = filho2;
            }
        }

        // Se o maior não é a raiz, troca e continua o ajuste
        if (maior != i) {
            int temporario = vetor[i];
            vetor[i] = vetor[maior];
            vetor[maior] = temporario;
            trocas++;

            // Ajusta recursivamente a subárvore afetada
            long[] cont = heapify(vetor, tamanho, maior);
            comparacoes += cont[0];
            trocas += cont[1];
        }

        return new long[]{comparacoes, trocas};
    }
}
