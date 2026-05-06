# Análise de Desempenho de Algoritmos de Ordenação Paralelos

## Autores (Dupla)
* Joey Alan de Freitas Solis - 2320416
* Paulo Henrico Rabelo Costa Alves - 2312652

## Descrição do Projeto

Este projeto realiza uma análise comparativa de desempenho entre diferentes algoritmos de ordenação em suas implementações serial e paralela. O trabalho investiga como a paralelização afeta o tempo de execução de algoritmos clássicos em ambientes com múltiplas threads.

## Algoritmos Implementados

O projeto implementa e avalia os seguintes algoritmos de ordenação:

- **Merge Sort**: Algoritmo de ordenação por fusão com abordagem dividir-e-conquistar
- **Quick Sort**: Algoritmo de ordenação rápida baseado em particionamento
- **Counting Sort**: Algoritmo de ordenação por contagem, não baseado em comparação
- **Bubble Sort**: Algoritmo de ordenação por troca, incluído para análise de contraste

## Metodologia

A avaliação foi conduzida através de:

- Execução de 5 amostras para cada configuração
- Teste com tamanhos de array variados (10.000, 50.000 e 100.000 elementos)
- Paralelização com 2, 4 e 8 threads
- Medição em milissegundos do tempo de execução

## Estrutura do Projeto
```text
Algoritimos-paralerizados/
├── src/main/java/
│   ├── BenchmarkOrdenacao.java      # Framework de testes e algoritmos
│   └── VisualizadorGraficos.java    # Interface Gráfica (Swing + JFreeChart)
├── src/artefacts/
│   └── resultados_benchmark.csv     # Arquivo gerado com as amostras de tempo
├── pom.xml                          # Dependências (JFreeChart)
└── README.md