package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;

public class Lab10 extends JPanel {

    // --- Параметры задачи ---
    private static final int N = 40; // Количество узлов сетки
    private double[][] u = new double[N][N]; // Решение
    private double[][] f = new double[N][N]; // Правая часть
    private double h = 1.0 / (N - 1); // Шаг сетки

    // --- Параметры 3D отображения ---
    private double angleX = -0.8; // Угол поворота
    private double angleY = -0.6;
    private int startX, startY;   // Для мыши
    private double scaleZ = 80.0; // Масштаб по высоте
    private double scaleView = 300.0; // Общий масштаб

    public Lab10() {
        initializeData();
        Timer timer = new Timer(10, e -> {
            for(int k=0; k<100; k++) solveStep();
            repaint();
        });
        timer.start();

        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                startX = e.getX();
                startY = e.getY();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                angleY += (e.getX() - startX) * 0.01;
                angleX += (e.getY() - startY) * 0.01;
                startX = e.getX();
                startY = e.getY();
                repaint();
            }
        });

        setBackground(Color.WHITE);
    }

    private void initializeData() {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                double x = i * h;
                double y = j * h;

                f[i][j] = 500 * (Math.exp(-20 * ((x-0.25)*(x-0.25) + (y-0.5)*(y-0.5)))
                        - Math.exp(-20 * ((x-0.75)*(x-0.75) + (y-0.5)*(y-0.5))));

                u[i][j] = 0; // Начальное приближение
            }
        }
    }

    private void solveStep() {
        for (int i = 1; i < N - 1; i++) {
            for (int j = 1; j < N - 1; j++) {
                u[i][j] = 0.25 * (u[i+1][j] + u[i-1][j] + u[i][j+1] + u[i][j-1] - h*h*f[i][j]);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        for (int i = 0; i < N - 1; i++) {
            for (int j = 0; j < N - 1; j++) {
                Point3D p1 = new Point3D(i - N/2, j - N/2, u[i][j]);
                Point3D p2 = new Point3D((i+1) - N/2, j - N/2, u[i+1][j]);
                Point3D p3 = new Point3D((i+1) - N/2, (j+1) - N/2, u[i+1][j+1]);
                Point3D p4 = new Point3D(i - N/2, (j+1) - N/2, u[i][j+1]);

                Point2D s1 = project(p1, cx, cy);
                Point2D s2 = project(p2, cx, cy);
                Point2D s3 = project(p3, cx, cy);
                Point2D s4 = project(p4, cx, cy);

                Color color = getColorForValue(u[i][j]);
                g2.setColor(color);

                g2.drawLine((int)s1.x, (int)s1.y, (int)s2.x, (int)s2.y);
                g2.drawLine((int)s1.x, (int)s1.y, (int)s4.x, (int)s4.y);

                if (i == N - 2) g2.drawLine((int)s2.x, (int)s2.y, (int)s3.x, (int)s3.y);
                if (j == N - 2) g2.drawLine((int)s4.x, (int)s4.y, (int)s3.x, (int)s3.y);
            }
        }

        g2.setColor(Color.BLACK);
        g2.drawString("ЛКМ + Перетаскивание: Вращать график", 10, 20);
        g2.drawString("Решение задачи Дирихле (Метод сеток)", 10, 35);
    }

    private Point2D project(Point3D p, int cx, int cy) {
        double y1 = p.y * Math.cos(angleX) - p.z * scaleZ * Math.sin(angleX);
        double z1 = p.y * Math.sin(angleX) + p.z * scaleZ * Math.cos(angleX);
        double x2 = p.x * Math.cos(angleY) + z1 * Math.sin(angleY);

        double xProj = x2 * (scaleView / N);
        double yProj = y1 * (scaleView / N);

        return new Point2D(cx + xProj, cy + yProj);
    }

    private Color getColorForValue(double val) {
        float hue = (float) (0.7 - (val + 1.5) / 3.0 * 0.7); // Подгонка спектра
        if (hue < 0) hue = 0;
        if (hue > 1) hue = 1;
        return Color.getHSBColor(hue, 0.9f, 0.9f);
    }

    static class Point3D {
        double x, y, z;
        Point3D(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }
    static class Point2D {
        double x, y;
        Point2D(double x, double y) { this.x = x; this.y = y; }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Лабораторная 10: 3D График");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new Lab10());
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}