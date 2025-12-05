package com.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class FunctionPlotter extends JFrame {

    private int j, k, m;

    public FunctionPlotter() {
        setTitle("График функции f(x)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        // Рандомные параметры
        Random random = new Random();
        j = random.nextInt(4) + 1; // 1..4
        k = random.nextInt(4) + 1;
        m = random.nextInt(4) + 1;

        // Данные графика
        XYSeries series = new XYSeries("f(x)");
        int points = 500;
        for (int i = 0; i <= points; i++) {
            double x = -1.0 + 2.0 * i / points; // теперь от -1 до 1
            double fx = calculateFunction(x, j, k, m);
            if (!Double.isNaN(fx) && !Double.isInfinite(fx)) {
                series.add(x, fx);
            }
        }
        XYSeriesCollection dataset = new XYSeriesCollection(series);

        // Построение графика
        JFreeChart chart = ChartFactory.createXYLineChart(
                "f(x) = 1 - x^j - tan^k(pi*x^m / 4)",
                "x",
                "f(x)",
                dataset
        );

        // Панель с графиком
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        add(chartPanel, BorderLayout.CENTER);

        // Подпись с параметрами
        JLabel paramsLabel = new JLabel("j = " + j + ", k = " + k + ", m = " + m, SwingConstants.CENTER);
        paramsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(paramsLabel, BorderLayout.SOUTH);
    }

    private double calculateFunction(double x, int j, int k, int m) {
        return 1 - Math.pow(x, j) - Math.pow(Math.tan(Math.PI * Math.pow(x, m) / 4), k);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FunctionPlotter plotter = new FunctionPlotter();
            plotter.setVisible(true);
        });
    }
}
