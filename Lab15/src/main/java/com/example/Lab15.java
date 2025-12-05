package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

/**
 * Решение уравнения геоэлектрики на основе Лабораторной работы 15.
 * Реализует неявную разностную схему методом прогонки.
 * * Уравнение: εμ * u_tt + μσ * u_t = u_zz - λ^2 * u + F(z,t) [cite: 3]
 */
public class Lab15 extends JPanel implements ActionListener {

    // === Параметры задачи (можно менять) ===
    private static final double EPSILON = 1.0;
    private static final double MU = 1.0;
    private static final double SIGMA = 1.0; // Электропроводность
    private static final double LAMBDA = 1.0;

    // Параметры точного решения (для генерации F и сверки)
    private static final double ALPHA_P = 2.0;
    private static final double BETA_P = 10.0;
    private static final double GAMMA_P = 2.0;

    private static final double L = 1.0;      // -l <= z <= l
    private static final double T_MAX = 2.0;  // 0 < t <= T
    private static final int N1 = 100;        // Число шагов по пространству (от 0 до N1 в одну сторону)
    // Всего точек: 2*N1 + 1
    private static final int N2 = 2000;       // Число шагов по времени

    private double h;   // Шаг по пространству
    private double tau; // Шаг по времени
    private double rho; // Параметр схемы [cite: 23]

    private double[] y_prev; // y^{j-1}
    private double[] y_curr; // y^{j}
    private double[] y_next; // y^{j+1}

    private double[] alpha;
    private double[] beta;

    private Timer timer;
    private int timeStepIndex = 0;
    private boolean isRunning = false;

    public Lab15() {
        int totalPoints = 2 * N1 + 1;
        h = (2 * L) / (2 * N1);
        tau = T_MAX / N2;
        rho = (tau * tau) / (h * h); // [cite: 23]

        y_prev = new double[totalPoints];
        y_curr = new double[totalPoints];
        y_next = new double[totalPoints];
        alpha = new double[totalPoints];
        beta = new double[totalPoints];

        timer = new Timer(10, this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        int w = getWidth();
        int h_scr = getHeight();
        int marginLeft = 50;
        int marginBottom = 50;
        int graphW = w - 2 * marginLeft;
        int graphH = h_scr - 2 * marginBottom;

        g2.setColor(Color.BLACK);
        g2.drawLine(marginLeft, marginBottom, marginLeft, h_scr - marginBottom); // Ось Y
        g2.drawLine(marginLeft, h_scr - marginBottom, w - marginLeft, h_scr - marginBottom); // Ось Z

        g2.drawString("Время t: " + new DecimalFormat("#.###").format(timeStepIndex * tau), marginLeft, 20);
        g2.drawString("Синий: Численное решение", marginLeft + 150, 20);
        g2.drawString("Красный (пунктир): Точное решение", marginLeft + 350, 20);

        double maxVal = 0.5; // Примерный масштаб по Y
        double minVal = -0.5;

        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));
        int totalPoints = 2 * N1 + 1;

        for (int i = 0; i < totalPoints - 1; i++) {
            double z1 = -L + i * h;
            double z2 = -L + (i + 1) * h;
            double val1 = y_curr[i];
            double val2 = y_curr[i+1];

            int x1 = marginLeft + (int) ((z1 + L) / (2 * L) * graphW);
            int y1 = h_scr - marginBottom - (int) ((val1 - minVal) / (maxVal - minVal) * graphH);
            int x2 = marginLeft + (int) ((z2 + L) / (2 * L) * graphW);
            int y2 = h_scr - marginBottom - (int) ((val2 - minVal) / (maxVal - minVal) * graphH);

            g2.drawLine(x1, y1, x2, y2);
        }

        g2.setColor(Color.RED);
        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{9}, 0);
        g2.setStroke(dashed);

        double currentTime = timeStepIndex * tau;
        for (int i = 0; i < totalPoints - 1; i++) {
            double z1 = -L + i * h;
            double z2 = -L + (i + 1) * h;
            double val1 = exactU(z1, currentTime);
            double val2 = exactU(z2, currentTime);

            int x1 = marginLeft + (int) ((z1 + L) / (2 * L) * graphW);
            int y1 = h_scr - marginBottom - (int) ((val1 - minVal) / (maxVal - minVal) * graphH);
            int x2 = marginLeft + (int) ((z2 + L) / (2 * L) * graphW);
            int y2 = h_scr - marginBottom - (int) ((val2 - minVal) / (maxVal - minVal) * graphH);

            g2.drawLine(x1, y1, x2, y2);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (timeStepIndex >= N2) {
            timer.stop();
            isRunning = false;
            return;
        }

        solveStep();
        timeStepIndex++;
        repaint();
    }

    private void solveStep() {
        int M = 2 * N1; // Последний индекс массива (соответствует N1 в тексте)
        double t = (timeStepIndex + 1) * tau;
        alpha[0] = 0;
        beta[0] = 0;

        for (int i = 1; i < M; i++) {
            double z = -L + i * h;

            double f0_val = calculateF0(z, t);

            double Ai = -rho;
            double Ci = -rho;
            double Bi = EPSILON * MU + 0.5 * MU * SIGMA * tau + 2 * rho + (LAMBDA * LAMBDA * tau * tau);

            double term1 = 2 * EPSILON * MU * y_curr[i];
            double term2 = (EPSILON * MU - 0.5 * MU * SIGMA * tau) * y_prev[i];
            double Di = term1 - term2 + (tau * tau) * f0_val;

            double denominator = Bi + Ci * alpha[i - 1];
            if (Math.abs(denominator) < 1e-9) denominator = 1e-9; // Защита от деления на 0

            alpha[i] = -Ai / denominator;
            beta[i] = (Di - Ci * beta[i - 1]) / denominator;
        }

        y_next[M] = 0;

        for (int i = M - 1; i >= 0; i--) {
            y_next[i] = alpha[i] * y_next[i + 1] + beta[i];
        }

        System.arraycopy(y_curr, 0, y_prev, 0, y_curr.length);
        System.arraycopy(y_next, 0, y_curr, 0, y_next.length);
    }

    private double exactU(double z, double t) {
        double term1 = 1.0 / ALPHA_P;
        double expArg = -Math.pow(ALPHA_P, 2) * Math.pow((z * z) / (L * L) - z, 2);
        double sinArg = BETA_P * t - GAMMA_P; // В тексте ошибка скобок? sin(beta*t - gamma)
        return term1 * Math.exp(expArg) * Math.sin(BETA_P * t - GAMMA_P);
    }

    private double calculateF0(double z, double t) {
        // u(z,t) = u0
        double u0 = exactU(z, t);

        double expArg = -Math.pow(ALPHA_P, 2) * Math.pow((z * z) / (L * L) - z, 2);
        double E = (1.0/ALPHA_P) * Math.exp(expArg);
        double sinVal = Math.sin(BETA_P * t - GAMMA_P);
        double cosVal = Math.cos(BETA_P * t - GAMMA_P);

        double u1 = E * BETA_P * cosVal;
        double u2 = E * (-BETA_P * BETA_P) * sinVal;

        double term_z = (z*z)/(L*L) - z;
        double d_term_z = (2*z)/(L*L) - 1;
        double d2_term_z = 2.0/(L*L);

        double u_zz_part = E * (
                Math.pow(-ALPHA_P*ALPHA_P * 2 * term_z * d_term_z, 2) +
                        (-ALPHA_P*ALPHA_P * 2 * (d_term_z*d_term_z + term_z * d2_term_z))
        );
        double u4 = u_zz_part * sinVal;

        return EPSILON * MU * u2 + MU * SIGMA * u1 - u4 + LAMBDA * LAMBDA * u0;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Лабораторная работа 15: Уравнение геоэлектрики");
        Lab15 solver = new Lab15();

        frame.setLayout(new BorderLayout());
        frame.add(solver, BorderLayout.CENTER);

        JButton startButton = new JButton("Старт / Заново");
        startButton.addActionListener(e -> {
            solver.reset();
        });
        frame.add(startButton, BorderLayout.SOUTH);

        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public void reset() {
        int totalPoints = 2 * N1 + 1;
        for (int i = 0; i < totalPoints; i++) {
            y_prev[i] = 0;
            y_curr[i] = 0;
            y_next[i] = 0;
            alpha[i] = 0;
            beta[i] = 0;
        }
        timeStepIndex = 0;
        isRunning = true;
        timer.start();
    }
}