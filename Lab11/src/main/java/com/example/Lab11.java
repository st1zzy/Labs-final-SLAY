package com.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Lab11 extends JPanel implements ActionListener {

    private static final double L = 1.0;  // Длина струны (l)
    private static final double A = 1.0;  // Фазовая скорость (a)
    private static final int N = 100;     // Число пространственных шагов (N=25-100)
    private static final double T_MAX = 10.0; // Длительность счета

    private double h;      // Пространственный шаг dx
    private double tau;    // Временной шаг dt
    private double c;      // Число Куранта

    private double[] u_prev = new double[N + 1];
    private double[] u_curr = new double[N + 1];
    private double[] u_next = new double[N + 1];

    private double currentTime = 0;
    private Timer timer;

    public Lab11() {
        h = L / N; // h = l / N

        double tau0 = h / A;
        tau = 0.5 * tau0;
        c = (tau * A) / h; //

        System.out.println("Шаг h: " + h);
        System.out.println("Шаг tau: " + tau);
        System.out.println("Число Куранта c: " + c);

        for (int j = 0; j <= N; j++) {
            double x = j * h;
            u_prev[j] = mu1(x);
        }

        for (int j = 1; j < N; j++) {
            double x = j * h;
            u_curr[j] = mu1(x) + tau * mu2(x) + (tau * tau / 2) * (0);
        }
        u_curr[0] = mu3(tau);
        u_curr[N] = mu4(tau);

        timer = new Timer(20, this);
        timer.start();
    }


    private double mu1(double x) {
        return 0; //
    }

    private double mu2(double x) {
        return (Math.PI * A / L) * Math.sin(Math.PI * x / L);
    }

    private double mu3(double t) {
        return 0; //
    }

    private double mu4(double t) {
        return 0; //
    }

    private double f(double x, double t) {
        return 0; // [cite: 29] "Ограничимся случаем, когда f = 0"
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h_panel = getHeight();
        int centerY = h_panel / 2;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h_panel);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawLine(0, centerY, w, centerY); // Ось X

        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));

        double xScale = (double) w / N;
        double yScale = 100.0; // Амплитуда для визуализации

        for (int j = 0; j < N; j++) {
            int x1 = (int) (j * xScale);
            int y1 = centerY - (int) (u_curr[j] * yScale);
            int x2 = (int) ((j + 1) * xScale);
            int y2 = centerY - (int) (u_curr[j + 1] * yScale);

            g2.drawLine(x1, y1, x2, y2);
        }

        g2.setColor(Color.BLACK);
        g2.drawString("Время t: " + String.format("%.3f", currentTime), 10, 20);
        g2.drawString("Синим цветом показано решение u(x,t)", 10, 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int stepsPerFrame = 5;

        for (int k = 0; k < stepsPerFrame; k++) {
            if (currentTime > T_MAX) {
                timer.stop();
                return;
            }

            for (int j = 1; j < N; j++) {
                double val = 2 * (1 - c * c) * u_curr[j]
                        - u_prev[j]
                        + c * c * (u_curr[j + 1] + u_curr[j - 1])
                        + tau * tau * f(j * h, currentTime);
                u_next[j] = val;
            }

            u_next[0] = mu3(currentTime + tau);
            u_next[N] = mu4(currentTime + tau);

            System.arraycopy(u_curr, 0, u_prev, 0, N + 1);
            System.arraycopy(u_next, 0, u_curr, 0, N + 1);

            currentTime += tau;
        }

        repaint();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Лабораторная работа 11: Волновое уравнение");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.add(new Lab11());
        frame.setVisible(true);
    }
}