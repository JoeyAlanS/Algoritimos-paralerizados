package org.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;

public class VisualizadorGraficos extends JFrame {

    public VisualizadorGraficos() {
        // Título da Janela
        super("Análise de Desempenho - Algoritmos de Ordenação");

        // 1. Criar o conjunto de dados lendo o CSV
        DefaultCategoryDataset dataset = criarDataset();

        // 2. Criar o gráfico de linhas
        JFreeChart grafico = ChartFactory.createLineChart(
                "Tempo de Execução vs Tamanho do Array", // Título do Gráfico
                "Tamanho do Array (Qtd de Elementos)",   // Rótulo do Eixo X
                "Tempo Médio (ms)",                      // Rótulo do Eixo Y
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // 3. Configurar o painel e a janela do Swing
        ChartPanel painelGrafico = new ChartPanel(grafico);
        painelGrafico.setPreferredSize(new Dimension(1000, 700));
        setContentPane(painelGrafico);

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private DefaultCategoryDataset criarDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String arquivoCSV = "src/artefacts/resultados_benchmark.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(arquivoCSV))) {
            String linha = br.readLine();

            while ((linha = br.readLine()) != null) {
                String[] colunas = linha.split(",");


                String algoritmo = colunas[0];
                String modo = colunas[1];
                String threads = colunas[2];
                String tamanhoArray = colunas[3];
                double mediaMs = Double.parseDouble(colunas[9]); // A média está na coluna de índice 9


                String nomeSerie = algoritmo + " " + modo;
                if (modo.equals("Paralelo")) {
                    nomeSerie += " (" + threads + "T)";
                }

                // Adiciona o valor no gráfico (Eixo Y = mediaMs, Linha = nomeSerie, Eixo X = tamanhoArray)
                dataset.addValue(mediaMs, nomeSerie, tamanhoArray);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao ler o arquivo CSV.\nCertifique-se de rodar a classe BenchmarkOrdenacao primeiro!\n\nErro: " + e.getMessage(),
                    "Erro de Leitura", JOptionPane.ERROR_MESSAGE);
        }

        return dataset;
    }

    public static void main(String[] args) {
        // Inicializa o Swing de forma segura
        SwingUtilities.invokeLater(() -> {
            new VisualizadorGraficos().setVisible(true);
        });
    }
}