/**
 * Quick Sort com particionamento de 3 vias (particao de Bentley-McIlroy).
 *
 * O pivo e a mediana dos valores do primeiro, do meio e do ultimo elementos.
 * Cada particao separa o trecho em TRES faixas:
 *   menores que o pivo | iguais ao pivo | maiores que o pivo.
 *
 * Por que 3 vias? Com o particionamento de Lomuto usado antes, vetores com
 * muitos valores repetidos caem em O(n^2): cada particao retira apenas um
 * elemento (o pivo) e todo o resto volta para a recursao. Com 3 vias, todos
 * os elementos iguais sao separados juntos, entao um vetor todo igual e
 * resolvido em uma unica passada O(n) e um vetor com poucos valores
 * distintos termina em poucas passadas.
 *
 * A varredura e feita pelos DOIS lados (i da esquerda, j da direita), como
 * no Hoare. Isso evita o efeito colateral de particionamentos que so
 * puxam elementos do fim, que "rotacionavam" vetores ja ordenados e
 * estragavam a escolha do pivo pela mediana de tres.
 *
 * A recursao e feita sempre no MENOR lado e o maior lado e processado por
 * um laco while, limitando a profundidade da pilha a O(log n) mesmo em
 * vetores ordenados, inversamente ordenados ou cheios de repetidos.
 *
 * Criterio de movimentacao: cada troca de dois elementos conta como
 * 2 movimentacoes (duas escritas no vetor). As comparacoes incluem as
 * comparacoes usadas para escolher o pivo e as verificacoes de igualdade
 * da particao (sao comparacoes entre elementos).
 */
public class QuickSort implements SortingAlgorithm {

    private long comparisons;
    private long movements;
    private long executionTime;

    // Limites da faixa de elementos IGUAIS ao pivo, preenchidos por particionar().
    // Ficam em campos (e nao em um vetor retornado) para que o algoritmo nao
    // aloque memoria a cada particao e continue sendo in-place de verdade.
    private int inicioIguais;
    private int fimIguais;

    @Override
    public void sort(int[] array) {
        // Os contadores sao zerados a cada execucao.
        comparisons = 0;
        movements = 0;

        long inicio = System.nanoTime();

        if (array.length > 1) {
            quickSort(array, 0, array.length - 1);
        }

        executionTime = System.nanoTime() - inicio;
    }

    private void quickSort(int[] array, int esquerda, int direita) {
        while (esquerda < direita) {
            // Trecho com 2 elementos: resolve direto (a mediana de tres
            // precisa de 3 posicoes diferentes e as sentinelas da particao
            // deixariam de valer).
            if (direita - esquerda == 1) {
                comparisons++;
                if (array[esquerda] > array[direita]) {
                    trocar(array, esquerda, direita);
                }
                return;
            }

            particionar(array, esquerda, direita);

            // Copia os limites para variaveis locais: a chamada recursiva
            // abaixo sobrescreve os campos inicioIguais/fimIguais.
            int inicio = inicioIguais;
            int fim = fimIguais;

            // Recursao no MENOR lado para manter a pilha rasa.
            if (inicio - esquerda < direita - fim) {
                quickSort(array, esquerda, inicio - 1);
                esquerda = fim + 1; // continua o laco no lado maior
            } else {
                quickSort(array, fim + 1, direita);
                direita = inicio - 1; // continua o laco no lado maior
            }
        }
    }

    /**
     * Particiona array[esquerda..direita] em tres faixas e guarda em
     * inicioIguais/fimIguais (inclusivos) os limites da faixa de iguais.
     */
    private void particionar(int[] array, int esquerda, int direita) {
        // Mediana de tres: deixa primeiro <= meio <= ultimo e leva a
        // mediana para a ultima posicao, onde o pivo e lido.
        // Sobram duas sentinelas: array[esquerda] <= pivo e array[direita] = pivo,
        // que fazem as varreduras i e j pararem sem testar limites.
        int meio = esquerda + (direita - esquerda) / 2;
        ordenarTres(array, esquerda, meio, direita);
        trocar(array, meio, direita);
        int pivo = array[direita];

        int i = esquerda - 1;      // varre da esquerda para a direita
        int j = direita;           // varre da direita para a esquerda
        int inicio = esquerda - 1; // iguais ja separados no inicio do trecho
        int fim = direita;         // iguais ja separados no fim do trecho

        while (true) {
            // Avanca i enquanto o elemento for menor que o pivo.
            do {
                comparisons++;
                i++;
            } while (array[i] < pivo);

            // Recua j enquanto o elemento for maior que o pivo.
            do {
                comparisons++;
                j--;
            } while (pivo < array[j]);

            if (i >= j) {
                break;
            }

            trocar(array, i, j);

            // Elementos iguais ao pivo vao sendo guardados nas duas pontas.
            comparisons++;
            if (array[i] == pivo) {
                inicio++;
                if (inicio != i) {
                    trocar(array, inicio, i);
                }
            }
            comparisons++;
            if (array[j] == pivo) {
                fim--;
                if (fim != j) {
                    trocar(array, fim, j);
                }
            }
        }

        // Coloca o pivo na posicao definitiva.
        if (i != direita) {
            trocar(array, i, direita);
        }

        // Traz os iguais guardados nas pontas para o meio do trecho.
        j = i - 1;
        i = i + 1;
        for (int k = esquerda; k <= inicio; k++) {
            trocar(array, k, j);
            j--;
        }
        for (int k = direita - 1; k >= fim; k--) {
            trocar(array, k, i);
            i++;
        }

        inicioIguais = j + 1;
        fimIguais = i - 1;
    }

    /** Ordena tres posicoes em ordem crescente (usado para achar a mediana). */
    private void ordenarTres(int[] array, int a, int b, int c) {
        comparisons++;
        if (array[a] > array[b]) {
            trocar(array, a, b);
        }
        comparisons++;
        if (array[b] > array[c]) {
            trocar(array, b, c);
        }
        comparisons++;
        if (array[a] > array[b]) {
            trocar(array, a, b);
        }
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