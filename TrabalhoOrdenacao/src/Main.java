import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Programa principal do trabalho.
 *
 * Para cada algoritmo, tamanho de vetor e tipo de entrada:
 *   - gera o vetor base (sempre com a mesma semente, para todos os
 *     algoritmos receberem exatamente os mesmos valores);
 *   - faz 1 execucao de aquecimento (descartada);
 *   - faz 5 execucoes validas, sempre em uma copia nova do vetor base;
 *   - valida o resultado com isSorted e com Arrays.sort em uma copia;
 *   - calcula as medias de tempo, comparacoes, movimentacoes e memoria.
 *
 * A memoria e estimada pelo total de bytes que a thread aloca no heap
 * durante o sort (ver os metodos de medicao mais abaixo).
 *
 * Ao final grava o arquivo resultados/resultados.csv.
 */
public class Main {

    // Tamanhos de vetor pedidos no enunciado.
    private static final int[] TAMANHOS = {100, 1_000, 5_000, 10_000, 50_000, 100_000};

    // Algoritmos O(n^2) nao sao executados acima deste tamanho.
    private static final int LIMITE_ALGORITMOS_QUADRATICOS = 50_000;

    private static final int EXECUCOES_AQUECIMENTO = 1;
    private static final int EXECUCOES_VALIDAS = 5;

    // Semente fixa: os vetores aleatorios sao reproduziveis.
    private static final long SEMENTE = 42L;

    private static final String ALEATORIO = "Aleatorio";
    private static final String ORDENADO = "Ordenado";
    private static final String INVERSO = "Inversamente Ordenado";
    private static final String[] TIPOS_ENTRADA = {ALEATORIO, ORDENADO, INVERSO};

    private static final String CAMINHO_CSV = "resultados/resultados.csv";
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    /**
     * Contador de memoria do HotSpot. Cada thread da JVM mantem um total de
     * bytes ja alocados no heap; a diferenca antes/depois do sort estima a
     * memoria extra usada pelo algoritmo, sem precisar de System.gc().
     * E uma API que vem dentro do proprio JDK (pacote com.sun.management),
     * nao sendo necessaria nenhuma biblioteca externa.
     */
    private static final com.sun.management.ThreadMXBean BEAN_MEMORIA = obterBeanMemoria();

    /** Retorna o bean de memoria ou null se a JVM nao suportar a medicao. */
    private static com.sun.management.ThreadMXBean obterBeanMemoria() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean) {
            com.sun.management.ThreadMXBean detalhado = (com.sun.management.ThreadMXBean) bean;
            if (detalhado.isThreadAllocatedMemorySupported()) {
                return detalhado;
            }
        }
        return null;
    }

    /** Bytes alocados pela thread atual ate agora; -1 se nao houver suporte. */
    private static long bytesAlocados() {
        if (BEAN_MEMORIA == null) {
            return -1;
        }
        return BEAN_MEMORIA.getCurrentThreadAllocatedBytes();
    }

    public static void main(String[] args) throws IOException {
        Locale.setDefault(LOCALE_BR);

        System.out.println("==========================================================");
        System.out.println(" Trabalho de Ordenacao - Projeto e Analise de Algoritmos");
        System.out.println("==========================================================");
        System.out.println("Semente dos dados aleatorios: " + SEMENTE);
        System.out.println("Execucoes de aquecimento (descartadas): " + EXECUCOES_AQUECIMENTO);
        System.out.println("Execucoes validas por combinacao: " + EXECUCOES_VALIDAS);
        System.out.println("Medicao de memoria: "
                + (BEAN_MEMORIA != null ? "ativa (bytes alocados no heap)" : "indisponivel nesta JVM"));
        System.out.println();

        SortingAlgorithm[] algoritmos = {
                new BubbleSort(),
                new InsertionSort(),
                new SelectionSort(),
                new MergeSort(),
                new QuickSort()
        };
        String[] nomes = {
                "Bubble Sort",
                "Insertion Sort",
                "Selection Sort",
                "Merge Sort",
                "Quick Sort"
        };
        // Indica quais algoritmos sao O(n^2) e devem parar no limite de 50.000.
        boolean[] quadratico = {true, true, true, false, false};

        List<Resultado> resultados = new ArrayList<>();
        long inicioTotal = System.nanoTime();

        for (int a = 0; a < algoritmos.length; a++) {
            System.out.println(">>> Executando " + nomes[a] + " ...");

            for (int tamanho : TAMANHOS) {
                if (quadratico[a] && tamanho > LIMITE_ALGORITMOS_QUADRATICOS) {
                    continue; // Bubble, Insertion e Selection param em 50.000
                }

                for (String tipo : TIPOS_ENTRADA) {
                    int[] vetorBase = gerarVetor(tamanho, tipo);
                    Resultado resultado = executarExperimento(
                            algoritmos[a], nomes[a], tipo, vetorBase);
                    resultados.add(resultado);
                    System.out.println("    " + resultado);
                }
            }
            System.out.println();
        }

        salvarCsv(resultados);

        double totalSegundos = (System.nanoTime() - inicioTotal) / 1_000_000_000.0;
        System.out.println("----------------------------------------------------------");
        System.out.println("Experimentos concluidos em " + String.format("%.2f", totalSegundos) + " segundos.");
        System.out.println("Arquivo CSV gerado em: " + CAMINHO_CSV);
        System.out.println("Total de linhas de resultado: " + resultados.size());
    }

    /**
     * Gera um vetor base de forma deterministica: a mesma combinacao de
     * tamanho e tipo sempre produz os mesmos valores.
     */
    private static int[] gerarVetor(int tamanho, String tipo) {
        int[] vetor = new int[tamanho];

        if (tipo.equals(ALEATORIO)) {
            Random sorteio = new Random(SEMENTE + tamanho);
            for (int i = 0; i < tamanho; i++) {
                vetor[i] = sorteio.nextInt();
            }
        } else if (tipo.equals(ORDENADO)) {
            for (int i = 0; i < tamanho; i++) {
                vetor[i] = i + 1;
            }
        } else { // INVERSO
            for (int i = 0; i < tamanho; i++) {
                vetor[i] = tamanho - i;
            }
        }

        return vetor;
    }

    /** Executa o aquecimento, as 5 repeticoes validas e calcula as medias. */
    private static Resultado executarExperimento(SortingAlgorithm algoritmo,
                                                 String nomeAlgoritmo,
                                                 String tipoEntrada,
                                                 int[] vetorBase) {
        // Referencia ordenada (Arrays.sort em uma copia) usada na validacao.
        int[] referencia = Arrays.copyOf(vetorBase, vetorBase.length);
        Arrays.sort(referencia);

        // Aquecimento: executa e descarta os resultados.
        for (int i = 0; i < EXECUCOES_AQUECIMENTO; i++) {
            int[] copiaAquecimento = Arrays.copyOf(vetorBase, vetorBase.length);
            algoritmo.sort(copiaAquecimento);
        }

        long somaTempo = 0;
        long somaComparacoes = 0;
        long somaMovimentacoes = 0;
        long somaMemoria = 0;
        boolean todasCorretas = true;
        boolean todasOrdenadas = true;
        boolean memoriaDisponivel = BEAN_MEMORIA != null;

        for (int i = 0; i < EXECUCOES_VALIDAS; i++) {
            // Copia nova a cada execucao: o vetor base nunca e alterado.
            int[] copia = Arrays.copyOf(vetorBase, vetorBase.length);

            // A copia acima fica FORA da medicao: memoria e tempo medem so o sort.
            long memoriaAntes = bytesAlocados();
            algoritmo.sort(copia); // o tempo medido cobre apenas a ordenacao
            long memoriaDepois = bytesAlocados();

            somaTempo += algoritmo.getExecutionTime();
            somaComparacoes += algoritmo.getComparisons();
            somaMovimentacoes += algoritmo.getSwaps();
            if (memoriaDisponivel) {
                somaMemoria += memoriaDepois - memoriaAntes;
            }

            // Validacao 1: isSorted.
            if (!algoritmo.isSorted(copia)) {
                todasOrdenadas = false;
            }
            // Validacao 2: resultado igual ao de Arrays.sort.
            if (!Arrays.equals(copia, referencia)) {
                todasCorretas = false;
            }
        }

        double mediaTempoNs = (double) somaTempo / EXECUCOES_VALIDAS;
        double mediaComparacoes = (double) somaComparacoes / EXECUCOES_VALIDAS;
        double mediaMovimentacoes = (double) somaMovimentacoes / EXECUCOES_VALIDAS;
        double mediaMemoriaBytes = memoriaDisponivel
                ? (double) somaMemoria / EXECUCOES_VALIDAS
                : -1;

        return new Resultado(nomeAlgoritmo, tipoEntrada, vetorBase.length,
                mediaTempoNs, mediaComparacoes, mediaMovimentacoes,
                mediaMemoriaBytes, todasOrdenadas && todasCorretas);
    }

    /** Grava o arquivo CSV (separador ";" e decimal com virgula, padrao do Excel em pt-BR). */
    private static void salvarCsv(List<Resultado> resultados) throws IOException {
        Path caminho = Paths.get(CAMINHO_CSV);
        Path pasta = caminho.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(caminho, StandardCharsets.UTF_8)) {
            escritor.write("Algoritmo;Tipo_Entrada;Tamanho;Media_Tempo_ns;Media_Tempo_ms;"
                    + "Media_Comparacoes;Media_Movimentacoes;Media_Memoria_Bytes;Validacao");
            escritor.newLine();

            for (Resultado resultado : resultados) {
                escritor.write(resultado.paraCsv());
                escritor.newLine();
            }
        }
    }

    /** Guarda o resultado medio de uma combinacao algoritmo + entrada + tamanho. */
    private static class Resultado {
        private final String algoritmo;
        private final String tipoEntrada;
        private final int tamanho;
        private final double mediaTempoNs;
        private final double mediaComparacoes;
        private final double mediaMovimentacoes;
        private final double mediaMemoriaBytes;
        private final boolean valido;

        Resultado(String algoritmo, String tipoEntrada, int tamanho,
                  double mediaTempoNs, double mediaComparacoes,
                  double mediaMovimentacoes, double mediaMemoriaBytes,
                  boolean valido) {
            this.algoritmo = algoritmo;
            this.tipoEntrada = tipoEntrada;
            this.tamanho = tamanho;
            this.mediaTempoNs = mediaTempoNs;
            this.mediaComparacoes = mediaComparacoes;
            this.mediaMovimentacoes = mediaMovimentacoes;
            this.mediaMemoriaBytes = mediaMemoriaBytes;
            this.valido = valido;
        }

        /** "-1" significa que a JVM nao suportou a medicao de memoria. */
        String paraCsv() {
            double mediaTempoMs = mediaTempoNs / 1_000_000.0;
            return String.format(LOCALE_BR, "%s;%s;%d;%.0f;%.3f;%.0f;%.0f;%.0f;%s",
                    algoritmo,
                    tipoEntrada,
                    tamanho,
                    mediaTempoNs,
                    mediaTempoMs,
                    mediaComparacoes,
                    mediaMovimentacoes,
                    mediaMemoriaBytes,
                    valido ? "OK" : "FALHA");
        }

        String memoriaFormatada() {
            if (mediaMemoriaBytes < 0) {
                return "n/d";
            }
            return String.format(LOCALE_BR, "%.0f B", mediaMemoriaBytes);
        }

        @Override
        public String toString() {
            double mediaTempoMs = mediaTempoNs / 1_000_000.0;
            return String.format(LOCALE_BR,
                    "%-15s | %-22s | n=%6d | tempo=%10.3f ms | comparacoes=%12.0f | movimentacoes=%12.0f | memoria=%10s | %s",
                    algoritmo, tipoEntrada, tamanho, mediaTempoMs,
                    mediaComparacoes, mediaMovimentacoes, memoriaFormatada(),
                    valido ? "OK" : "FALHA");
        }
    }
}