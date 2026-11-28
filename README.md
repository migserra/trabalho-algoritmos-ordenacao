[README.md](https://github.com/user-attachments/files/35548771/README.md)
# Trabalho de Ordenação — Projeto e Análise de Algoritmos

Projeto acadêmico em Java puro (sem bibliotecas externas) que implementa, testa e compara
cinco algoritmos de ordenação: **Bubble Sort**, **Insertion Sort**, **Selection Sort**,
**Merge Sort** e **Quick Sort**.

## Objetivo

Comparar o comportamento dos algoritmos de ordenação em diferentes tamanhos de entrada e
diferentes tipos de vetor, medindo **tempo de execução**, **número de comparações**,
**número de movimentações** e **memória extra alocada**, além de validar se o resultado
está realmente ordenado.

## Estrutura do projeto

```text
TrabalhoOrdenacao/
├── src/
│   ├── SortingAlgorithm.java   (interface comum)
│   ├── BubbleSort.java
│   ├── InsertionSort.java
│   ├── SelectionSort.java
│   ├── MergeSort.java
│   ├── QuickSort.java
│   └── Main.java               (experimentos + geração do CSV)
├── resultados/
│   └── resultados.csv          (gerado automaticamente ao executar)
└── README.md
```

## Algoritmos e critério de movimentação

Todos os algoritmos ordenam um vetor de `int` em ordem crescente e implementam a interface:

```java
public interface SortingAlgorithm {
    void sort(int[] array);
    long getComparisons();
    long getSwaps();
    long getExecutionTime();
    boolean isSorted(int[] array);
}
```

O enunciado pede que o critério de movimentação seja documentado, pois cada algoritmo
movimenta elementos de forma diferente. O critério adotado é **uma movimentação = uma
escrita de elemento no vetor**:

| Algoritmo | Como conta comparações | Como conta movimentações |
|---|---|---|
| Bubble Sort | Cada comparação entre vizinhos | Cada troca = 2 movimentações (duas escritas) |
| Insertion Sort | Cada comparação da chave com o vizinho | Cada deslocamento para a direita = 1; a escrita final da chave = 1 |
| Selection Sort | Cada comparação na busca do menor | Cada troca = 2 movimentações; não conta quando o menor já está na posição |
| Merge Sort | Cada comparação durante a intercalação | Cada elemento copiado de volta do vetor auxiliar para o original = 1 (cópias para o auxiliar não são contadas) |
| Quick Sort | Cada comparação de elementos, incluindo as comparações da mediana de três e as verificações de igualdade da partição | Cada troca = 2 movimentações; posições que não mudam não são contadas |

Os contadores são **zerados no início de cada chamada de `sort()`**, e o tempo é medido com
`System.nanoTime()` apenas em volta da ordenação (sem gerar dados e sem imprimir nada).

## Como compilar e executar

Requisito: **JDK 17 ou superior** (`java -version`).

No terminal, a partir da pasta `TrabalhoOrdenacao`:

```bash
# 1. Compilar (cria a pasta out/)
javac -encoding UTF-8 -d out src/*.java

# 2. Executar (a partir desta pasta, para que o CSV caia em resultados/)
java -cp out Main
```

No **VS Code**:

1. Abra a pasta `TrabalhoOrdenacao` (File → Open Folder).
2. Instale a extensão **Extension Pack for Java** (Microsoft).
3. Abra `src/Main.java` e clique em **Run** (ou no triângulo ▶ "Run Java").
4. O arquivo `resultados/resultados.csv` é criado na raiz do projeto.

> Observação: o caminho do CSV é relativo (`resultados/resultados.csv`). Se o programa for
> executado de outra pasta de trabalho, o arquivo será criado lá. A pasta é criada
> automaticamente caso não exista.

## Como os experimentos funcionam

Para cada combinação de **algoritmo × tamanho × tipo de entrada**:

1. **Vetor base**: gerado de forma determinística.
   - **Aleatório**: `new Random(42 + tamanho).nextInt()`.
   - **Ordenado**: valores `1, 2, 3, ..., n`.
   - **Inversamente ordenado**: valores `n, n-1, ..., 1`.
   - Como a geração é determinística, **todos os algoritmos recebem exatamente os mesmos
     valores** para o mesmo tamanho e tipo.
2. **Proteção do vetor base**: cada execução recebe uma cópia nova
   (`Arrays.copyOf`), portanto nenhum algoritmo altera o vetor usado pelos outros.
3. **Aquecimento**: 1 execução descartada, para aquecer a JVM (compilação JIT).
4. **Execuções válidas**: 5 execuções, sempre em uma cópia nova do vetor base.
5. **Médias**: tempo, comparações, movimentações e memória são somados e divididos por 5.
6. **Validação** (em toda execução válida):
   - `isSorted(copia)` deve retornar `true`;
   - `copia` deve ser **igual** ao resultado de `Arrays.sort()` aplicado a uma cópia do
     vetor base.
   - A coluna `Validacao` do CSV recebe `OK` somente se **todas** as 5 execuções passaram.

Tamanhos testados: **100, 1.000, 5.000, 10.000, 50.000 e 100.000** elementos.

- **Bubble, Insertion e Selection Sort**: até **50.000** (algoritmos O(n²)).
- **Merge e Quick Sort**: todos os tamanhos, incluindo **100.000**.

## Estimativa de memória

A memória é estimada com o contador de alocação de heap por thread do JDK
(`com.sun.management.ThreadMXBean.getCurrentThreadAllocatedBytes()`). É uma API que faz
parte do próprio JDK (sem biblioteca externa) e devolve o total acumulado de bytes que a
thread atual já alocou. Em volta de cada ordenação:

1. lê-se o total de bytes alocados pela thread antes do `sort()`;
2. executa-se o algoritmo;
3. lê-se o total depois; a diferença é a memória extra alocada naquela execução.

A cópia do vetor base (`Arrays.copyOf`) e os objetos usados na validação ficam **fora** da
medição, assim como o tempo. O valor registrado no CSV é a média das 5 execuções válidas,
em bytes.

**Limitações da medição:**

- Mede **bytes alocados no heap**, não o pico de memória viva: objetos liberados durante a
  execução continuam contando, e alocações da JIT/GC podem aparecer como ruído (o
  aquecimento reduz isso).
- **Não enxerga a pilha de recursão**: o Quick Sort usa O(log n) de pilha, mas nenhuma
  alocação de heap extra — por isso aparece com ~0 byte. O mesmo vale para os algoritmos
  in-place.
- O Merge Sort aloca um vetor auxiliar de `n` inteiros: 4·n bytes + cabeçalho do vetor.
  Em 100.000 elementos o valor medido foi de 400.016 bytes.
- Se a JVM não suportar o contador (raro), a coluna recebe `-1`, o console avisa e a
  análise fica restrita à complexidade espacial teórica.
- A contagem é por thread e cumulativa; por isso a média é feita apenas nas execuções
  válidas, depois do aquecimento.

A complexidade espacial **teórica** de cada algoritmo está na seção
"Complexidade teórica" — a medição experimental serve como confirmação prática dela.

## Como interpretar o CSV

O arquivo `resultados/resultados.csv` é gerado em **UTF-8**, com separador **`;`**
e decimais com **vírgula** — o padrão que o Excel em português abre diretamente.
(Ao ler em Python: `pandas.read_csv("resultados.csv", sep=";", decimal=",")`.)

| Coluna | Significado |
|---|---|
| `Algoritmo` | Nome do algoritmo |
| `Tipo_Entrada` | `Aleatorio`, `Ordenado` ou `Inversamente Ordenado` |
| `Tamanho` | Quantidade de elementos do vetor |
| `Media_Tempo_ns` | Média do tempo de execução em nanossegundos |
| `Media_Tempo_ms` | Média do tempo de execução em milissegundos |
| `Media_Comparacoes` | Média de comparações entre elementos |
| `Media_Movimentacoes` | Média de movimentações (escritas no vetor) |
| `Media_Memoria_Bytes` | Média de bytes de heap alocados durante a ordenação (`0` para algoritmos in-place; `-1` se a JVM não suportou a medição) |
| `Validacao` | `OK` ou `FALHA` |

Cada linha do CSV é uma combinação completa. Para montar gráficos no Excel, o mais comum é
filtrar por `Tipo_Entrada`, usar `Tamanho` no eixo X e `Media_Tempo_ms` (ou
`Media_Comparacoes`) no eixo Y, uma série por algoritmo. Também é possível comparar o mesmo
algoritmo nos três tipos de entrada.

## Complexidade teórica

| Algoritmo | Melhor caso | Caso médio | Pior caso | Memória extra | Estável? |
|---|---|---|---|---|---|
| Bubble Sort | O(n) | O(n²) | O(n²) | O(1) | Sim |
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) | Sim |
| Selection Sort | O(n²) | O(n²) | O(n²) | O(1) | Não |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) | Sim |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) (pilha) | Não |

O Bubble Sort implementado usa a otimização de parada antecipada (se não houve trocas na
passada, o vetor já está ordenado), por isso é O(n) em vetores já ordenados.

No Quick Sort, a partição de 3 vias reduz o custo quando há repetidos: um vetor todo
igual termina em O(n) e, com k valores distintos, o custo tende a O(n log k). O pior caso
O(n²) continua teoricamente possível apenas para entradas adversárias construídas de
propósito; os vetores ordenados, inversos e aleatórios usados aqui ficam em O(n log n)
(ver a seção do Quick Sort).

Na prática, a medição de memória confirma a tabela: em 100.000 elementos o Merge Sort
alocou ~400 mil bytes (um `int` auxiliar por elemento) e os demais algoritmos alocaram
0 byte de heap — eles são in-place. O Quick Sort ainda usa memória de pilha O(log n),
que o contador de heap não enxerga (ver "Estimativa de memória").

## Quick Sort: pilha, pivô e valores repetidos

Vetores ordenados ou inversamente ordenados são o pior caso clássico do Quick Sort quando
o pivô é o primeiro ou o último elemento (recursão degenerada em O(n) níveis e possível
`StackOverflowError`). O projeto combina três proteções:

1. **Pivô pela mediana de três** (primeiro, meio e último elementos).
2. **Partição de 3 vias, no estilo Bentley-McIlroy**: cada partição separa o trecho em
   menores | iguais | maiores, varrendo pelos dois lados. Os elementos iguais ao pivô são
   retirados da recursão de uma vez.
3. **Recursão somente no menor lado**: o lado maior é processado por um laço `while`
   (eliminação de recursão de cauda), garantindo profundidade de pilha O(log n) mesmo em
   casos ruins. Trechos de 2 elementos são ordenados diretamente na base da recursão.

### Comportamento com muitos valores repetidos

Este era o ponto fraco da versão anterior (partição de Lomuto): com muitos valores iguais,
cada partição retirava apenas o pivô, e um vetor todo igual exigia n partições — O(n²).

Uma primeira tentativa de partição de 3 vias no estilo "holandesa" (Dijkstra) melhorou os
repetidos, mas piorou vetores ordenados: ela empurra elementos para o fim e "rotaciona" o
vetor, e a mediana de três passa a escolher pivôs ruins (medido: ~4·10¹⁰ comparações em
200.000 elementos ordenados). A partição de Bentley-McIlroy resolve os dois problemas
porque varre o trecho pelos dois lados (sem rotação) e ainda agrupa os iguais.

Medições feitas com um teste à parte (100.000 elementos, vetor gerado, comparado com
`Arrays.sort`):

| Cenário | Comparações | Comportamento |
|---|---|---|
| Todos iguais | 200.001 (≈ 2n) | O(n): uma única partição resolve tudo |
| Apenas 2 valores aleatórios | 266.597 | poucas passadas, sem degeneração |
| 10 valores aleatórios | 530.810 | idem |
| 50 valores em blocos já ordenados | 586.112 | idem |
| 200.000 ordenados / inversos | 3.482.515 / 3.682.513 | O(n log n), sem estouro de pilha |

Nos vetores de 200.000 ordenados e inversos a profundidade da pilha fica em O(log n) por
causa da recursão no menor lado. Como a partição agrupa iguais, os 200.000 elementos
"todos iguais" também terminam em uma única passada.

Os experimentos oficiais do CSV continuam usando os mesmos três tipos de entrada do
enunciado (sem repetidos), para permitir a comparação justa entre algoritmos.

## Resultados obtidos

Os resultados abaixo foram gerados pela execução real do programa (`java -cp out Main`)
neste computador, com JDK 17. Valores de tempo variam de máquina para máquina; as
comparações e movimentações são determinísticas para os mesmos dados.

- Execução completa: **81 combinações**, todas com validação **OK**, em **77,17 s**.
- Tempos médios de 5 execuções válidas, após 1 aquecimento.

### Tamanho 50.000 (todos os algoritmos)

| Algoritmo | Entrada | Tempo médio (ms) | Comparações | Movimentações | Memória (bytes) |
|---|---|---|---|---|---|
| Bubble Sort | Aleatório | 4.993,343 | 1.249.951.347 | 1.252.851.706 | 0 |
| Bubble Sort | Ordenado | 0,025 | 49.999 | 0 | 0 |
| Bubble Sort | Inversamente ordenado | 1.954,103 | 1.249.975.000 | 2.499.950.000 | 0 |
| Insertion Sort | Aleatório | 807,798 | 626.475.839 | 626.475.852 | 0 |
| Insertion Sort | Ordenado | 0,082 | 49.999 | 49.999 | 0 |
| Insertion Sort | Inversamente ordenado | 1.301,539 | 1.249.975.000 | 1.250.024.999 | 0 |
| Selection Sort | Aleatório | 1.175,757 | 1.249.975.000 | 99.988 | 0 |
| Selection Sort | Ordenado | 1.099,186 | 1.249.975.000 | 0 | 0 |
| Selection Sort | Inversamente ordenado | 1.153,015 | 1.249.975.000 | 50.000 | 0 |
| Merge Sort | Aleatório | 6,158 | 718.001 | 784.464 | 200.016 |
| Merge Sort | Ordenado | 3,026 | 401.952 | 784.464 | 200.016 |
| Merge Sort | Inversamente ordenado | 3,662 | 382.512 | 784.464 | 200.016 |
| Quick Sort | Aleatório | 4,787 | 1.188.336 | 467.054 | 0 |
| Quick Sort | Ordenado | 0,992 | 770.641 | 68.928 | 0 |
| Quick Sort | Inversamente ordenado | 0,781 | 820.639 | 118.932 | 0 |

### Tamanho 100.000 (somente Merge e Quick Sort)

| Algoritmo | Entrada | Tempo médio (ms) | Comparações | Movimentações | Memória (bytes) |
|---|---|---|---|---|---|
| Merge Sort | Aleatório | 11,777 | 1.536.364 | 1.668.928 | 400.016 |
| Merge Sort | Ordenado | 4,073 | 853.904 | 1.668.928 | 400.016 |
| Merge Sort | Inversamente ordenado | 4,052 | 815.024 | 1.668.928 | 400.016 |
| Quick Sort | Aleatório | 13,924 | 2.641.296 | 970.080 | 0 |
| Quick Sort | Ordenado | 1,219 | 1.641.266 | 137.856 | 0 |
| Quick Sort | Inversamente ordenado | 1,589 | 1.741.264 | 237.860 | 0 |

### Leitura dos resultados

- **O(n²) × O(n log n)**: em 50.000 elementos aleatórios, o Bubble Sort levou ~4.993 ms,
  enquanto o Quick Sort levou ~5 ms — cerca de mil vezes mais rápido. O crescimento das
  comparações dos três algoritmos quadráticos (≈ 1,25 bilhão) confirma o comportamento
  teórico.
- **Entrada já ordenada**: Bubble Sort fica instantâneo graças à parada antecipada
  (apenas 49.999 comparações) e Insertion Sort também (nada a deslocar). O Selection
  Sort, por outro lado, faz o mesmo número de comparações em qualquer entrada,
  confirmando que ele não se beneficia da ordem dos dados.
- **Entrada inversamente ordenada**: é o pior cenário para Bubble e Insertion, que
  chegam ao teto de ~1,25 bilhão de comparações e muitos milhões de escritas. O Bubble
  Sort movimenta quase 2,5 bilhões de elementos (cada troca = 2 escritas).
- **Merge Sort**: comparações quase constantes (~380–720 mil) e movimentações sempre
  iguais (uma escrita por elemento por nível de intercalação), como esperado de um
  algoritmo estável O(n log n) que sempre percorre todas as etapas.
- **Quick Sort**: o mais rápido na prática. Com a mediana de três, a partição de 3 vias e
  a recursão no menor lado, ele fica em O(n log n) também nos vetores ordenados e
  inversos (770 mil e 820 mil comparações em 50.000). O número de comparações é maior
  que o do Merge Sort em dados aleatórios porque a partição de 3 vias compara cada
  elemento com o pivô mais de uma vez nas verificações de igualdade, mas ele compensa
  sendo in-place.
- **Memória**: o Merge Sort é o único que aloca um vetor auxiliar — 4·n + 16 bytes
  (200.016 bytes em 50.000 e 400.016 em 100.000, exatamente `4n` mais o cabeçalho do
  vetor). Os demais aparecem com 0 byte alocado no heap; Bubble/Insertion/Selection são
  O(1) e o Quick Sort usa apenas a pilha de recursão O(log n), que o contador de heap não
  mede.
- **Validação**: 81 de 81 combinações terminaram com vetor ordenado e idêntico ao
  `Arrays.sort()`.

> Observação de desenvolvimento (revisão): a versão original usava partição de Lomuto com
> mediana de três. O teste com valores repetidos mostrou que vetores com muitos iguais
> caíam em O(n²) (cada partição removia só o pivô). A troca para partição de 3 vias
> resolveu o caso. Uma tentativa intermediária no estilo Dijkstra passou nos repetidos,
> mas "rotacionava" vetores ordenados e voltava a O(n²) (~4·10¹⁰ comparações em 200.000);
> a versão final, Bentley-McIlroy, varre o trecho pelos dois lados e mantém O(n log n)
> nos três tipos de entrada, além de O(n) para vetores todos iguais. Os números acima já
> refletem a versão final.

## Limitações encontradas

- **Tempo é ruidoso**: apesar do aquecimento e das 5 repetições, tempos de poucos
  microssegundos variam bastante entre execuções e entre máquinas; comparações e
  movimentações são mais confiáveis para análises.
- **Repetidos**: os vetores do experimento principal não possuem valores repetidos (o
  aleatório é praticamente livre de repetições e os ordenados usam `1..n`), para manter a
  comparação justa entre algoritmos. O comportamento do Quick Sort com repetidos foi
  medido à parte e está documentado na seção própria; agora ele usa partição de 3 vias,
  sem degradação quadrática nesses cenários.
- **Memória**: a coluna `Media_Memoria_Bytes` mede apenas alocações de heap. A pilha de
  recursão (Quick e Merge) não é contabilizada e o valor pode variar alguns bytes entre
  execuções por causa de alocações internas da JVM; por isso os algoritmos in-place
  aparecem com 0 byte.
- **Custo alto dos O(n²)** em 50.000 elementos: são cerca de 1,25 bilhão de comparações por
  execução, então o programa completo leva alguns minutos. Esse limite foi pedido no
  enunciado e é respeitado (Bubble, Insertion e Selection não rodam em 100.000).
- **Uma única JVM**: os resultados refletem a máquina onde o programa foi executado; a JVM
  pode otimizar laços de formas diferentes em máquinas diferentes.
- O critério de movimentação do Merge Sort conta apenas as escritas de volta no vetor
  original; se o objetivo fosse comparar "custo total de cópias", seria necessário contar
  também as cópias para o vetor auxiliar (o que dobraria o número).
