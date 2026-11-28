/**
 * Bubble Sort.
 *
 * Compara elementos vizinhos e troca os que estao fora de ordem,
 * "empurrando" o maior elemento para o fim a cada passada.
 *
 * Criterio de movimentacao: cada troca de dois elementos conta como
 * 2 movimentacoes (duas escritas no vetor).
 */
public class BubbleSort implements SortingAlgorithm {

    private long comparisons;
    private long movements;
    private long executionTime;

    @Override
    public void sort(int[] array) {
        // Os contadores sao zerados a cada execucao.
        comparisons = 0;
        movements = 0;

        long inicio = System.nanoTime();

        boolean houveTroca = true;
        // Se nenhuma troca ocorrer em uma passada, o vetor ja esta ordenado.
        for (int i = 0; i < array.length - 1 && houveTroca; i++) {
            houveTroca = false;
            for (int j = 0; j < array.length - 1 - i; j++) {
                comparisons++;
                if (array[j] > array[j + 1]) {
                    trocar(array, j, j + 1);
                    houveTroca = true;
                }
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