/**
 * Interface comum a todos os algoritmos de ordenacao do projeto.
 * Toda classe de algoritmo deve implementar estes cinco metodos.
 */
public interface SortingAlgorithm {

    /** Ordena o vetor recebido em ordem crescente. */
    void sort(int[] array);

    /** Retorna o numero de comparacoes feitas na ultima execucao. */
    long getComparisons();

    /** Retorna o numero de movimentacoes (trocas/escritas) da ultima execucao. */
    long getSwaps();

    /** Retorna o tempo da ultima execucao em nanossegundos. */
    long getExecutionTime();

    /** Verifica se o vetor esta em ordem crescente. */
    boolean isSorted(int[] array);
}