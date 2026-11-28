/**
 * Insertion Sort.
 *
 * Percorre o vetor da esquerda para a direita e insere cada elemento
 * na posicao correta dentro da parte que ja esta ordenada.
 *
 * Criterio de movimentacao: cada deslocamento de um elemento para a
 * direita conta como 1 movimentacao, e a escrita final do elemento na
 * sua posicao tambem conta como 1 movimentacao.
 */
public class InsertionSort implements SortingAlgorithm {

    private long comparisons;
    private long movements;
    private long executionTime;

    @Override
    public void sort(int[] array) {
        // Os contadores sao zerados a cada execucao.
        comparisons = 0;
        movements = 0;

        long inicio = System.nanoTime();

        for (int i = 1; i < array.length; i++) {
            int chave = array[i];
            int j = i - 1;

            // Desloca para a direita todos os elementos maiores que a chave.
            while (j >= 0) {
                comparisons++;
                if (array[j] > chave) {
                    array[j + 1] = array[j];
                    movements++;
                    j--;
                } else {
                    break;
                }
            }

            // Coloca a chave na posicao livre.
            array[j + 1] = chave;
            movements++;
        }

        executionTime = System.nanoTime() - inicio;
    }

    @Override
    public long getComparisons() {
        return comparisons;
    }

    @Override
    public long getSwaps() {
        return movements;
    }

    @Override
    public long getExecutionTime() {
        return executionTime;
    }

    @Override
    public boolean isSorted(int[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }
}