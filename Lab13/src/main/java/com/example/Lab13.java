package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.awt.geom.Ellipse2D;

public class Lab13 extends JPanel implements MouseMotionListener {

    private static final double L = 1.0;            // Длина отрезка
    private static final int N = 100;               // Количество интервалов (увеличили для плавности)
    private static final double h = L / N;          // Шаг сетки

    private double sourcePos = 0.5;   // Текущая позиция источника (0.0 to 1.0)
    private double[] x;               // Узлы сетки
    private double[] y;               // Решение
    private int activeSourceIndex;    // Индекс узла, где сейчас источник

    public Lab13() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);

        addMouseMotionListener(this);
        setFocusable(true);

        activeSourceIndex = N / 2;
        solve();
    }

    private void solve() {
        x = new double[N + 1];
        y = new double[N + 1];

        for (int i = 0; i <= N; i++) {
            x[i] = i * h;
        }

        double[] A = new double[N + 1];
        double[] B = new double[N + 1];
        double[] C = new double[N + 1];
        double[] F = new double[N + 1];

        for (int i = 1; i < N; i++) {
            double k = 1.0;
            double q = 0.0;

            A[i] = k / (h * h);
            B[i] = k / (h * h);
            C[i] = 2 * k / (h * h) + q;

            if (i == activeSourceIndex) {
                F[i] = 1.0 / h;
            } else {
                F[i] = 0.0;
            }
        }

        y[0] = 0;
        y[N] = 0;

        double[] alpha = new double[N + 1];
        double[] beta = new double[N + 1];

        alpha[1] = 0;
        beta[1] = 0;

        for (int i = 1; i < N; i++) {
            double denom = C[i] - A[i] * alpha[i];
            if (Math.abs(denom) < 1e-15) denom = 1e-15;

            alpha[i + 1] = B[i] / denom;
            beta[i + 1] = (F[i] + A[i] * beta[i]) / denom;
        }

        for (int i = N - 1; i > 0; i--) {
            y[i] = alpha[i + 1] * y[i + 1] + beta[i + 1];
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h_panel = getHeight();
        int margin = 60;

        g2.setColor(Color.GRAY);
        g2.drawString("Двигайте мышью по горизонтали, чтобы перемещать источник тепла", 20, 20);

        g2.setColor(Color.BLACK);
        g2.drawLine(margin, h_panel - margin, w - margin, h_panel - margin); // X
        g2.drawLine(margin, margin, margin, h_panel - margin); // Y

        double maxPossibleY = 0.3; // Примерный максимум для этой задачи (0.25 при центре)
        double xScale = (double)(w - 2 * margin) / L;
        double yScale = (double)(h_panel - 2 * margin) / maxPossibleY;

        g2.setColor(new Color(0, 100, 200));
        g2.setStroke(new BasicStroke(3f));

        for (int i = 0; i < N; i++) {
            int x1 = margin + (int) (x[i] * xScale);
            int y1 = h_panel - margin - (int) (y[i] * yScale);
            int x2 = margin + (int) (x[i + 1] * xScale);
            int y2 = h_panel - margin - (int) (y[i + 1] * yScale);
            g2.drawLine(x1, y1, x2, y2);
        }

        int sourceScreenX = margin + (int)(x[activeSourceIndex] * xScale);
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{10f}, 0f));
        g2.drawLine(sourceScreenX, margin, sourceScreenX, h_panel - margin);
        g2.fillOval(sourceScreenX - 5, h_panel - margin - 5, 10, 10);
        g2.drawString("Источник (x=" + String.format("%.2f", x[activeSourceIndex]) + ")", sourceScreenX + 5, h_panel - margin - 10);
    }


    @Override
    public void mouseMoved(MouseEvent e) {
        int w = getWidth();
        int margin = 60;

        double mouseX = e.getX();
        if (mouseX < margin) mouseX = margin;
        if (mouseX > w - margin) mouseX = w - margin;

        double relativeX = (mouseX - margin) / (double)(w - 2 * margin);

        activeSourceIndex = (int) Math.round(relativeX * N);
        if (activeSourceIndex < 1) activeSourceIndex = 1;
        if (activeSourceIndex >= N) activeSourceIndex = N - 1;

        solve();
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e); // Поддержка перетаскивания
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Лабораторная 13: Интерактивный режим");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new Lab13());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}