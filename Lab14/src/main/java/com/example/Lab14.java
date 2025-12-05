package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

public class Lab14 extends JPanel implements ActionListener {

    private static final int N = 50; // Количество точек по пространству (Z)
    private static final int M = 500; // Количество точек по времени (T)
    private static final double L = 1.0; // Длина стержня [cite: 4]
    private static final double T_end = 2.0; // Конечное время [cite: 4]

    private double h = L / N; // Шаг по пространству
    private double tau = T_end / M; // Шаг по времени

    private double epsilon = 1.0;
    private double mu = 1.0;

    private double[] z = new double[N + 1]; // Координаты узлов
    private double[] p_true = new double[N + 1]; // Истинное значение sigma(z) (которое ищем)
    private double[] p_curr = new double[N + 1]; // Текущее приближение sigma(z) [cite: 10]

    private double[] f_target = new double[M + 1]; // Измеренные данные u(0, t) [cite: 8]
    private double[] u0_curr = new double[M + 1];  // Текущие данные u(0, t)

    private double[][] u; // Решение прямой задачи u(z,t)
    private double[][] phi; // Решение сопряженной задачи phi(z,t) [cite: 18]

    private double alpha = 0.5; // Коэффициент спуска (alpha_n) [cite: 14]
    private int iteration = 0;
    private Timer timer;

    public Lab14() {
        for (int i = 0; i <= N; i++) z[i] = i * h;

        for (int i = 0; i <= N; i++) {
            p_true[i] = 2.0 + 5.0 * Math.exp(-Math.pow((z[i] - 0.5), 2) / 0.05);
        }

        Arrays.fill(p_curr, 1.0);

        u = new double[M + 1][N + 1];
        solveDirectProblem(p_true, u);
        // Сохраняем след на границе z=0 как целевую функцию f(t) [cite: 8]
        for (int j = 0; j <= M; j++) {
            f_target[j] = u[j][0];
        }

        phi = new double[M + 1][N + 1];

        timer = new Timer(50, this); // Обновление каждые 50 мс
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        solveDirectProblem(p_curr, u);

        for (int j = 0; j <= M; j++) u0_curr[j] = u[j][0];

        solveAdjointProblem(p_curr, u, phi);

        double[] gradient = calculateGradient(u, phi);

        for (int i = 0; i <= N; i++) {
            p_curr[i] = p_curr[i] - alpha * gradient[i];

            if (p_curr[i] < 0) p_curr[i] = 0;
        }

        iteration++;
        repaint(); // Перерисовка графиков
    }

    private void solveDirectProblem(double[] p, double[][] uVal) {
        for (double[] row : uVal) Arrays.fill(row, 0.0);

        double r = (tau * tau) / (h * h * mu * epsilon);

        for (int j = 1; j < M; j++) {
            for (int i = 1; i < N; i++) {
                double damping = p[i] * tau / (2.0 * epsilon); // член p(z)*u_t

                double laplacian = (uVal[j][i+1] - 2*uVal[j][i] + uVal[j][i-1]);

                double term1 = 2 * uVal[j][i] - uVal[j-1][i];
                double term2 = r * laplacian;
                double term3 = (p[i] * tau / (2.0 * epsilon)) * uVal[j-1][i]; // часть от центральной разности u_t

                uVal[j+1][i] = (term1 + term2 + term3) / (1.0 + damping);
            }

            uVal[j+1][N] = uVal[j+1][N-1];

            double source = Math.sin(10 * j * tau) * Math.exp(-j*tau*2);
            uVal[j+1][0] = uVal[j+1][1] - h * source;
        }
    }

    private void solveAdjointProblem(double[] p, double[][] uVal, double[][] phiVal) {
        for (double[] row : phiVal) Arrays.fill(row, 0.0);


        double r = (tau * tau) / (h * h * mu * epsilon);

        for (int j = M - 1; j > 0; j--) {
            for (int i = 1; i < N; i++) {

                double damping = p[i] * tau / (2.0 * epsilon);

                double laplacian = (phiVal[j][i+1] - 2*phiVal[j][i] + phiVal[j][i-1]);

                double term1 = 2 * phiVal[j][i] - phiVal[j+1][i];
                double term2 = r * laplacian;
                double term3 = - (p[i] * tau / (2.0 * epsilon)) * phiVal[j+1][i]; // Знак меняется из-за направления времени

                phiVal[j-1][i] = (term1 + term2 - term3) / (1.0 - damping);
            }

            phiVal[j-1][N] = 0.0;
            double residual = 2.0 * (uVal[j][0] - f_target[j]);
            phiVal[j-1][0] = phiVal[j-1][1] - h * mu * residual;
        }
    }

    private double[] calculateGradient(double[][] uVal, double[][] phiVal) {
        double[] grad = new double[N + 1];

        for (int i = 0; i <= N; i++) {
            double sum = 0.0;
            for (int j = 1; j < M; j++) {
                // Центральная разность для u_t
                double u_t = (uVal[j+1][i] - uVal[j-1][i]) / (2.0 * tau);
                sum += u_t * phiVal[j][i];
            }
            grad[i] = sum * tau; // Интеграл по времени (метод прямоугольников)
        }
        return grad;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h_panel = getHeight();
        int halfW = w / 2;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h_panel);

        drawGraph(g2, 0, 0, halfW, h_panel, z, p_true, Color.GREEN, "Коэф. Sigma (Z)");
        drawGraph(g2, 0, 0, halfW, h_panel, z, p_curr, Color.RED, "Восстановленный p(z) (Ит: " + iteration + ")");

        // Легенда слева
        g2.setColor(Color.BLACK);
        g2.drawString("Зеленый: Истина, Красный: Расчет", 20, 20);

        double[] t_axis = new double[M + 1];
        for(int j=0; j<=M; j++) t_axis[j] = j * tau;

        drawGraph(g2, halfW, 0, halfW, h_panel, t_axis, f_target, Color.GREEN, "Сигнал u(0, t)");
        drawGraph(g2, halfW, 0, halfW, h_panel, t_axis, u0_curr, Color.RED, "");

        g2.setColor(Color.BLACK);
        g2.drawString("Минимизация невязки на границе", halfW + 20, 20);
    }

    private void drawGraph(Graphics2D g2, int x, int y, int w, int h, double[] xData, double[] yData, Color c, String title) {
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(x + 10, y + 30, w - 20, h - 40);

        if (xData.length == 0) return;

        // Масштабирование
        double maxVal = -1e9; double minVal = 1e9;
        for (double v : yData) {
            if (v > maxVal) maxVal = v;
            if (v < minVal) minVal = v;
        }
        if (Math.abs(maxVal - minVal) < 1e-5) { maxVal += 1.0; minVal -= 1.0; }

        double xStep = (double)(w - 40) / (xData.length - 1);
        double yScale = (h - 60) / (maxVal - minVal);

        g2.setColor(c);
        g2.setStroke(new BasicStroke(2));

        for (int i = 0; i < xData.length - 1; i++) {
            int x1 = x + 20 + (int)(i * xStep);
            int y1 = y + h - 20 - (int)((yData[i] - minVal) * yScale);
            int x2 = x + 20 + (int)((i + 1) * xStep);
            int y2 = y + h - 20 - (int)((yData[i + 1] - minVal) * yScale);
            g2.drawLine(x1, y1, x2, y2);
        }

        g2.setColor(Color.BLACK);
        g2.drawString(title, x + w/2 - 50, y + 15);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Inverse Problem 2 Solver [Lab 14]");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 500);
        frame.add(new Lab14());
        frame.setVisible(true);
    }
}