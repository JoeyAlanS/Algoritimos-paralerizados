package org.example;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class BenchmarkOrdenacao {

    private static final int AMOSTRAS = 5;
    // Tamanhos dos arrays para testar. Mantidos moderados devido ao Bubble Sort (O(n^2))
    private static final int[] TAMANHOS = {10000, 50000, 100000};
    private static final int[] THREADS = {2, 4, 8}; // Variação de núcleos

    public static void main(String[] args) {
        System.out.println("Iniciando o Benchmark de Ordenação...");

        try (PrintWriter writer = new PrintWriter(new FileWriter("src/artefacts/resultados_benchmark.csv"))) {
            // Cabeçalho do CSV
            writer.println("Algoritmo,Modo,Threads,TamanhoArray,Amostra1_ms,Amostra2_ms,Amostra3_ms,Amostra4_ms,Amostra5_ms,Media_ms");

            for (int tamanho : TAMANHOS) {
                System.out.println("\nGerando array de tamanho: " + tamanho);
                int[] arrayOriginal = gerarArrayAleatorio(tamanho);

                // 1. Merge Sort
                executarTestes("MergeSort", arrayOriginal, writer, new MergeSortImpl());

                // 2. Quick Sort
                executarTestes("QuickSort", arrayOriginal, writer, new QuickSortImpl());

                // 3. Counting Sort
                executarTestes("CountingSort", arrayOriginal, writer, new CountingSortImpl());

                // 4. Bubble Sort
                executarTestes("BubbleSort", arrayOriginal, writer, new BubbleSortImpl());
            }

            System.out.println("\nBenchmark concluído! Arquivo 'resultados_benchmark.csv' gerado com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao escrever arquivo CSV: " + e.getMessage());
        }
    }

    private static void executarTestes(String nomeAlgoritmo, int[] arrayOriginal, PrintWriter writer, Sorter sorter) {
        // Execução Serial
        System.out.println("Testando " + nomeAlgoritmo + " (Serial)...");
        long[] temposSeriais = new long[AMOSTRAS];
        for (int i = 0; i < AMOSTRAS; i++) {
            int[] arrayTeste = arrayOriginal.clone();
            long inicio = System.nanoTime();
            sorter.sortSerial(arrayTeste);
            long fim = System.nanoTime();
            temposSeriais[i] = (fim - inicio) / 1000000;
        }
        salvarResultadoCSV(writer, nomeAlgoritmo, "Serial", 1, arrayOriginal.length, temposSeriais);

        // Execuções Paralelas
        for (int numThreads : THREADS) {
            System.out.println("Testando " + nomeAlgoritmo + " (Paralelo - " + numThreads + " threads)...");
            long[] temposParalelos = new long[AMOSTRAS];
            ForkJoinPool pool = new ForkJoinPool(numThreads);

            for (int i = 0; i < AMOSTRAS; i++) {
                int[] arrayTeste = arrayOriginal.clone();
                long inicio = System.nanoTime();
                sorter.sortParallel(arrayTeste, pool);
                long fim = System.nanoTime();
                temposParalelos[i] = (fim - inicio) / 1000000;
            }
            pool.shutdown();
            salvarResultadoCSV(writer, nomeAlgoritmo, "Paralelo", numThreads, arrayOriginal.length, temposParalelos);
        }
    }

    private static void salvarResultadoCSV(PrintWriter writer, String alg, String modo, int threads, int tamanho, long[] tempos) {
        long soma = 0;
        StringBuilder linha = new StringBuilder(String.format("%s,%s,%d,%d", alg, modo, threads, tamanho));
        for (long t : tempos) {
            linha.append(",").append(t);
            soma += t;
        }
        linha.append(",").append(soma / AMOSTRAS); // Média
        writer.println(linha.toString());
    }

    private static int[] gerarArrayAleatorio(int tamanho) {
        Random rand = new Random();
        int[] array = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            array[i] = rand.nextInt(tamanho);
        }
        return array;
    }

    interface Sorter {
        void sortSerial(int[] array);
        void sortParallel(int[] array, ForkJoinPool pool);
    }

    // 1. MERGE SORT
    static class MergeSortImpl implements Sorter {
        @Override
        public void sortSerial(int[] array) { mergeSort(array, 0, array.length - 1); }

        @Override
        public void sortParallel(int[] array, ForkJoinPool pool) { pool.invoke(new MergeSortTask(array, 0, array.length - 1)); }

        private void mergeSort(int[] array, int esq, int dir) {
            if (esq < dir) {
                int meio = (esq + dir) / 2;
                mergeSort(array, esq, meio);
                mergeSort(array, meio + 1, dir);
                merge(array, esq, meio, dir);
            }
        }

        private void merge(int[] array, int esq, int meio, int dir) {
            int n1 = meio - esq + 1;
            int n2 = dir - meio;
            int[] L = new int[n1];
            int[] R = new int[n2];
            System.arraycopy(array, esq, L, 0, n1);
            System.arraycopy(array, meio + 1, R, 0, n2);
            int i = 0, j = 0, k = esq;
            while (i < n1 && j < n2) {
                if (L[i] <= R[j]) { array[k] = L[i]; i++; }
                else { array[k] = R[j]; j++; }
                k++;
            }
            while (i < n1) { array[k] = L[i]; i++; k++; }
            while (j < n2) { array[k] = R[j]; j++; k++; }
        }

        class MergeSortTask extends RecursiveAction {
            int[] array; int esq, dir;
            MergeSortTask(int[] array, int esq, int dir) { this.array = array; this.esq = esq; this.dir = dir; }
            @Override
            protected void compute() {
                if (esq < dir) {
                    int meio = (esq + dir) / 2;
                    MergeSortTask leftTask = new MergeSortTask(array, esq, meio);
                    MergeSortTask rightTask = new MergeSortTask(array, meio + 1, dir);
                    invokeAll(leftTask, rightTask);
                    merge(array, esq, meio, dir);
                }
            }
        }
    }

    // 2. QUICK SORT
    static class QuickSortImpl implements Sorter {
        @Override
        public void sortSerial(int[] array) { quickSort(array, 0, array.length - 1); }

        @Override
        public void sortParallel(int[] array, ForkJoinPool pool) { pool.invoke(new QuickSortTask(array, 0, array.length - 1)); }

        private void quickSort(int[] array, int esq, int dir) {
            if (esq < dir) {
                int pi = partition(array, esq, dir);
                quickSort(array, esq, pi - 1);
                quickSort(array, pi + 1, dir);
            }
        }

        private int partition(int[] array, int esq, int dir) {
            int pivo = array[dir];
            int i = (esq - 1);
            for (int j = esq; j < dir; j++) {
                if (array[j] < pivo) {
                    i++;
                    int temp = array[i]; array[i] = array[j]; array[j] = temp;
                }
            }
            int temp = array[i + 1]; array[i + 1] = array[dir]; array[dir] = temp;
            return i + 1;
        }

        class QuickSortTask extends RecursiveAction {
            int[] array; int esq, dir;
            QuickSortTask(int[] array, int esq, int dir) { this.array = array; this.esq = esq; this.dir = dir; }
            @Override
            protected void compute() {
                if (esq < dir) {
                    int pi = partition(array, esq, dir);
                    invokeAll(new QuickSortTask(array, esq, pi - 1), new QuickSortTask(array, pi + 1, dir));
                }
            }
        }
    }

    // 3. COUNTING SORT
    static class CountingSortImpl implements Sorter {
        @Override
        public void sortSerial(int[] array) {
            int max = Arrays.stream(array).max().orElse(0);
            int[] count = new int[max + 1];
            for (int j : array) count[j]++;
            int k = 0;
            for (int i = 0; i <= max; i++) {
                while (count[i]-- > 0) array[k++] = i;
            }
        }

        @Override
        public void sortParallel(int[] array, ForkJoinPool pool) {
            // Paralelização simples do Counting via Streams paralelos no Java
            int max = Arrays.stream(array).parallel().max().orElse(0);
            int[] count = new int[max + 1];
            // Preenchimento atômico/sincronizado das frequências
            Arrays.stream(array).parallel().forEach(val -> {
                synchronized (count) { count[val]++; }
            });
            int k = 0;
            for (int i = 0; i <= max; i++) {
                while (count[i]-- > 0) array[k++] = i;
            }
        }
    }

    // 4. BUBBLE SORT
    static class BubbleSortImpl implements Sorter {
        @Override
        public void sortSerial(int[] array) {
            int n = array.length;
            for (int i = 0; i < n - 1; i++) {
                for (int j = 0; j < n - i - 1; j++) {
                    if (array[j] > array[j + 1]) {
                        int temp = array[j]; array[j] = array[j + 1]; array[j + 1] = temp;
                    }
                }
            }
        }

        @Override
        public void sortParallel(int[] array, ForkJoinPool pool) {
            int n = array.length;
            boolean isSorted = false;
            while (!isSorted) {
                isSorted = true;
                // Fase ímpar
                boolean finalIsSortedOdd = isSorted;
                pool.invoke(new OddEvenTask(array, 1, n - 1, finalIsSortedOdd));
                // Fase par
                boolean finalIsSortedEven = isSorted; // Atualizado internamente na task
                pool.invoke(new OddEvenTask(array, 0, n - 1, finalIsSortedEven));

                isSorted = true;
            }
            for(int i=0; i<n; i++) {
                pool.invoke(new OddEvenTask(array, i%2, n-1, false));
            }
        }

        class OddEvenTask extends RecursiveAction {
            int[] array; int start; int end; boolean isSorted;
            OddEvenTask(int[] array, int start, int end, boolean isSorted) {
                this.array = array; this.start = start; this.end = end; this.isSorted = isSorted;
            }
            @Override
            protected void compute() {
                for (int i = start; i < end; i += 2) {
                    if (array[i] > array[i + 1]) {
                        int temp = array[i]; array[i] = array[i + 1]; array[i + 1] = temp;
                        isSorted = false;
                    }
                }
            }
        }
    }
}