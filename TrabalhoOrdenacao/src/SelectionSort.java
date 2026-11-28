/**
 * Selection Sort.
 *
 * A cada passada, procura o menor elemento da parte ainda nao ordenada
 * e o coloca na posicao correta.
 *
 * Criterio de movimentacao: cada troca de dois elementos conta como
 * 2 movimentacoes (duas escritas no vetor). Quando o menor elemento ja
 * esta na posicao correta, nenhuma movimentacao e contada.
 */
public class SelectionSort implements SortingAlgorithm {

    private long comparisons;
    private long movements;
    private long executionTime;

    @Override
    public void sort(int[] array) {
        // Os contadores sao zerados a cada execucao.
        comparisons = 0;
        movements = 0;

        long inicio = System.nanoTime();

        for (int i = 0; i < array.length - 1; i++) {
            int indiceMenor = i;

            // Procura o menor elemento da parte nao ordenada.
            for (int j = i + 1; j < array.length; j++) {
                comparisons++;
                if (array[j] < array[indiceMenor]) {
                    indiceMenor = j;
                }
            }

            if (indiceMenor != i) {
                trocar(array, i, indiceMenor);
            }
        }

        executionTime = System.nanoTime() - inicio;
    }

    private void trocar(int[] array, int i, int j) {
        int temporario = array[i];
        array[i] = array[j];
        array[j] = temporario;
        movements += 2; // duas escritas no vetor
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