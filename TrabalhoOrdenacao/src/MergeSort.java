/**
 * Merge Sort.
 *
 * Divide o vetor em duas metades, ordena cada metade recursivamente e
 * depois intercala as duas partes ja ordenadas em um vetor auxiliar.
 *
 * Criterio de movimentacao: cada elemento copiado de volta do vetor
 * auxiliar para o vetor original conta como 1 movimentacao. As copias
 * para o vetor auxiliar nao sao contadas, para manter um criterio
 * simples e uniforme (uma escrita no vetor original por elemento e por
 * nivel de intercalacao).
 */
public class MergeSort implements SortingAlgorithm {

    private long comparisons;
    private long movements;
    private long executionTime;

    @Override
    public void sort(int[] array) {
        // Os contadores sao zerados a cada execucao.
        comparisons = 0;
        movements = 0;

        long inicio = System.nanoTime();

        if (array.length > 1) {
            // O vetor auxiliar e criado uma unica vez e reaproveitado.
            int[] auxiliar = new int[array.length];
            mergeSort(array, auxiliar, 0, array.length - 1);
        }

        executionTime = System.nanoTime() - inicio;
    }

    private void mergeSort(int[] array, int[] auxiliar, int esquerda, int direita) {
        if (esquerda >= direita) {
            return; // vetor de zero ou um elemento ja esta ordenado
        }

        int meio = (esquerda + direita) / 2;
        mergeSort(array, auxiliar, esquerda, meio);
        mergeSort(array, auxiliar, meio + 1, direita);
        intercalar(array, auxiliar, esquerda, meio, direita);
    }

    /** Junta as partes array[esquerda..meio] e array[meio+1..direita]. */
    private void intercalar(int[] array, int[] auxiliar, int esquerda, int meio, int direita) {
        int i = esquerda;   // ponteiro da primeira metade
        int j = meio + 1;   // ponteiro da segunda metade
        int k = esquerda;   // posicao atual no vetor auxiliar

        while (i <= meio && j <= direita) {
            comparisons++;
            if (array[i] <= array[j]) {
                auxiliar[k] = array[i];
                i++;
            } else {
                auxiliar[k] = array[j];
                j++;
            }
            k++;
        }

        // Copia o que restou de qualquer uma das metades.
        while (i <= meio) {
            auxiliar[k] = array[i];
            i++;
            k++;
        }
        while (j <= direita) {
            auxiliar[k] = array[j];
            j++;
            k++;
        }

        // Devolve a parte ordenada para o vetor original.
        for (k = esquerda; k <= direita; k++) {
            array[k] = auxiliar[k];
            movements++;
        }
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