package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Lab12 extends JPanel {

    private static final int N = 35; // Размер сетки
    private static final int M = 35;
    private static final double Lx = 1.0;
    private static final double Ly = 1.0;

    private double[][] u = new double[N + 1][M + 1];
    private double[][] f = new double[N + 1][M + 1];
    private double maxU = 0.0;

    private double angleX = -0.5; // Начальный наклон
    private double angleY = 0.8;  // Начальный поворот
    private int lastMouseX, lastMouseY; // Для отслеживания мыши

    public Lab12() {
        solvePoisson();

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                angleY += dx * 0.01;
                angleX += dy * 0.01;

                lastMouseX = e.getX();
                lastMouseY = e.getY();

                repaint();
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        JFrame frame = new JFrame("Интерактивный график Пуассона");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    private void solvePoisson() {
        double hx = Lx / N;
        double hy = Ly / M;
        double hx2 = hx * hx;
        double hy2 = hy * hy;
        double d = 2 * (1.0 / hx2 + 1.0 / hy2);

        for (int i = 0; i <= N; i++) {
            for (int j = 0; j <= M; j++) {
                f[i][j] = 200.0;
                u[i][j] = 0.0;
            }
        }

        double omega = 1.8;
        int iter = 0;
        double maxDiff;
        do {
            maxDiff = 0.0;
            for (int i = 1; i < N; i++) {
                for (int j = 1; j < M; j++) {
                    double u_old = u[i][j];
                    double termX = (u[i + 1][j] + u[i - 1][j]) / hx2;
                    double termY = (u[i][j + 1] + u[i][j - 1]) / hy2;
                    double u_new = (1 - omega) * u_old + (omega / d) * (termX + termY + f[i][j]);
                    u[i][j] = u_new;
                    double diff = Math.abs(u_new - u_old);
                    if (diff > maxDiff) maxDiff = diff;
                }
            }
            iter++;
        } while (maxDiff > 1e-6 && iter < 5000);

        for (int i = 0; i <= N; i++)
            for (int j = 0; j <= M; j++)
                if (u[i][j] > maxU) maxU = u[i][j];
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        double cx = getWidth() / 2.0;
        double cy = getHeight() / 2.0;
        double scale = Math.min(getWidth(), getHeight()) / 2.5;
        double zScale = 150.0 / maxU;

        g2.setStroke(new BasicStroke(1.0f));

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < M; j++) {
                Point p1 = project3D(i, j, u[i][j], cx, cy, scale, zScale);
                Point p2 = project3D(i + 1, j, u[i + 1][j], cx, cy, scale, zScale); // Сосед справа
                Point p3 = project3D(i, j + 1, u[i][j + 1], cx, cy, scale, zScale); // Сосед снизу

                g2.setColor(getColorForHeight(u[i][j]));
                if (p2 != null) g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                if (p3 != null) g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            }
        }

        g2.setColor(Color.BLUE);
        for(int i=0; i<N; i++) {
            Point pA = project3D(i, M, u[i][M], cx, cy, scale, zScale);
            Point pB = project3D(i+1, M, u[i+1][M], cx, cy, scale, zScale);
            if(pA != null && pB != null) g2.drawLine(pA.x, pA.y, pB.x, pB.y);
        }
        for(int j=0; j<M; j++) {
            Point pA = project3D(N, j, u[N][j], cx, cy, scale, zScale);
            Point pB = project3D(N, j+1, u[N][j+1], cx, cy, scale, zScale);
            if(pA != null && pB != null) g2.drawLine(pA.x, pA.y, pB.x, pB.y);
        }

        drawAxis(g2, cx, cy, scale, zScale);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Зажмите ЛКМ и тяните для вращения графика", 10, 25);
    }

    private void drawAxis(Graphics2D g2, double cx, double cy, double scale, double zScale) {
        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(Color.DARK_GRAY);

        Point origin = project3D(0, 0, 0, cx, cy, scale, zScale); // (0,0,0) - это угол сетки, но не центр
        double mid = N/2.0;
        Point center = project3D(mid, mid, 0, cx, cy, scale, zScale);

        if (center == null) return;

        Point zTop = project3D(mid, mid, maxU * 1.5, cx, cy, scale, zScale);
        g2.drawLine(center.x, center.y, zTop.x, zTop.y);
        g2.drawString("U (Z)", zTop.x + 5, zTop.y);

        Point xEnd = project3D(N + 5, mid, 0, cx, cy, scale, zScale);
        g2.drawLine(center.x, center.y, xEnd.x, xEnd.y);
        g2.drawString("X", xEnd.x, xEnd.y);

        Point yEnd = project3D(mid, M + 5, 0, cx, cy, scale, zScale);
        g2.drawLine(center.x, center.y, yEnd.x, yEnd.y);
        g2.drawString("Y", yEnd.x, yEnd.y);
    }

    private Point project3D(double i, double j, double z, double cx, double cy, double scale, double zScale) {
        double x = (i - N / 2.0) / N;
        double y = (j - M / 2.0) / M;
        double valZ = (z * zScale) / scale; // Нормализуем Z под масштаб X и Y

        double x1 = x * Math.cos(angleY) - valZ * Math.sin(angleY);
        double z1 = x * Math.sin(angleY) + valZ * Math.cos(angleY);

        double y1 = y * Math.cos(angleX) - z1 * Math.sin(angleX);

        int screenX = (int) (cx + x1 * scale);
        int screenY = (int) (cy + y1 * scale); // Плюс, т.к. в Java Y идет вниз

        return new Point(screenX, screenY);
    }

    private Color getColorForHeight(double val) {
        float ratio = (float) (val / maxU);
        if (ratio > 1f) ratio = 1f;
        if (ratio < 0f) ratio = 0f;
        return Color.getHSBColor(0.66f * (1f - ratio), 1.0f, 1.0f);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Lab12::new);
    }
}