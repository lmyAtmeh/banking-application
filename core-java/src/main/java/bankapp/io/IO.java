package bankapp.io;

import java.util.Scanner;

public class IO {

    private final Scanner scanner = new Scanner(System.in);

    public void print(String message) {
        System.out.print(message);
    }

    public void printLine(String message) {
        System.out.println(message);
    }

    public void printLine() {
        System.out.println();
    }

    public String readLine(String prompt) {
        print(prompt);
        return scanner.nextLine();
    }

    public int readInt(String prompt) {
        return Integer.parseInt(readLine(prompt).trim());
    }

    public double readDouble(String prompt) {
        return Double.parseDouble(readLine(prompt).trim());
    }

    public void close() {
        scanner.close();
    }
}