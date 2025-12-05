import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Угол синуса: ");
        double gradus = sc.nextDouble();

        double radians = Math.toRadians(gradus);
        double result = Math.sin(radians);

        System.out.println("sin(" + gradus + ") = " + result);

    }

}