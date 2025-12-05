package com.example;
import java.util.Random;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.ui.ApplicationFrame;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;

public class RootVisualization extends ApplicationFrame {
    static int j, k, m;
    static {
        Random rand = new Random();
        j = rand.nextInt(5) + 1;
        k = rand.nextInt(5) + 1;
        m = rand.nextInt(5) + 1;
    }

    static double eps = 1e-6;
    static int imax = 30;

    public RootVisualization(String title) {
        super(title);

        // === график функции ===
        XYSeries series = new XYSeries("f(x)");
        int n = 500;
        for (int i = 0; i <= n; i++) {
            double x = i / (double) n;
            try {
                double y = f(x);
                if (Math.abs(y) < 10) series.add(x, y);
            } catch (Exception e) {
                // пропуск асимптот
            }
        }

        // === корни разными методами ===
        double rootBis = bisection(0, 1, eps, imax);
        double rootNewt = newton(0.2, eps, imax);
        double rootSec = secant(0.2, 0.21, eps, imax);

        System.out.printf("Бисекция: x = %.10f, f(x)=%.3e%n", rootBis, f(rootBis));
        System.out.printf("Ньютон:   x = %.10f, f(x)=%.3e%n", rootNewt, f(rootNewt));
        System.out.printf("Секущие:  x = %.10f, f(x)=%.3e%n", rootSec, f(rootSec));

        // === точки корней ===
        XYSeries rootBisSeries = new XYSeries("Бисекция");
        rootBisSeries.add(rootBis, f(rootBis));

        XYSeries rootNewtSeries = new XYSeries("Ньютон");
        rootNewtSeries.add(rootNewt, f(rootNewt));

        XYSeries rootSecSeries = new XYSeries("Секущие");
        rootSecSeries.add(rootSec, f(rootSec));

        // === собираем датасет ===
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);
        dataset.addSeries(rootBisSeries);
        dataset.addSeries(rootNewtSeries);
        dataset.addSeries(rootSecSeries);

        // === строим график ===
        JFreeChart chart = ChartFactory.createXYLineChart(
                "f(x) и корни на [0,1]",
                "x", "f(x)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        // === кастомизация цветов ===
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // f(x) — синяя линия
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, false);
        renderer.setSeriesPaint(0, Color.BLUE);

        // бисекция — красная точка
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShapesVisible(1, true);
        renderer.setSeriesPaint(1, Color.RED);

        // Ньютон — зелёная точка
        renderer.setSeriesLinesVisible(2, false);
        renderer.setSeriesShapesVisible(2, true);
        renderer.setSeriesPaint(2, Color.GREEN);

        // секущие — фиолетовая точка
        renderer.setSeriesLinesVisible(3, false);
        renderer.setSeriesShapesVisible(3, true);
        renderer.setSeriesPaint(3, new Color(128, 0, 128));

        plot.setRenderer(renderer);

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new java.awt.Dimension(800, 600));
        setContentPane(panel);
    }

    // === функция ===
    static double f(double x) {
        return 1 - Math.pow(x, j) - Math.pow(Math.tan(Math.PI * Math.pow(x, m) / 4), k) ;
    }

    // === производная для Ньютона ===
    static double fPrime(double x) {
        double inner = Math.PI * Math.pow(x, m) / 4;
        double tan = Math.tan(inner);
        double sec2 = 1.0 / Math.cos(inner);
        sec2 *= sec2;
        return -j * Math.pow(x, j - 1)
                - k * Math.pow(tan, k - 1) * sec2 * (Math.PI * m / 4.0) * Math.pow(x, m - 1);
    }

    // === метод бисекции ===
    static double bisection(double a, double b, double tol, int maxIter) {
        double fa = f(a), fb = f(b);
        if (fa * fb > 0) throw new IllegalArgumentException("Функция одного знака на концах!");
        double c = a;
        for (int i = 0; i < maxIter; i++) {
            c = (a + b) / 2.0;
            double fc = f(c);
            if (Math.abs(fc) < tol || (b - a) / 2 < tol) break;
            if (fa * fc <= 0) { b = c; fb = fc; } else { a = c; fa = fc; }
        }
        return c;
    }

    // === метод Ньютона ===
    static double newton(double x0, double tol, int maxIter) {
        double x = x0;
        for (int i = 0; i < maxIter; i++) {
            double fx = f(x);
            double dfx = fPrime(x);
            if (Math.abs(dfx) < 1e-12) break;
            double xNext = x - fx / dfx;
            if (Math.abs(xNext - x) < tol) return xNext;
            x = xNext;
        }
        return x;
    }

    // === метод секущих ===
    static double secant(double x0, double x1, double tol, int maxIter) {
        double f0 = f(x0), f1 = f(x1);
        for (int i = 0; i < maxIter; i++) {
            if (Math.abs(f1 - f0) < 1e-12) break;
            double x2 = x1 - f1 * (x1 - x0) / (f1 - f0);
            if (Math.abs(x2 - x1) < tol) return x2;
            x0 = x1; f0 = f1;
            x1 = x2; f1 = f(x1);
        }
        return x1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RootVisualization example = new RootVisualization("Методы: бисекция, Ньютон, секущие");
            example.pack();
            example.setLocationRelativeTo(null);
            example.setVisible(true);
        });
    }
}
