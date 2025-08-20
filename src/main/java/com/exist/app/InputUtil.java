package com.exist.app;

import java.util.Scanner;

class InputUtil {
    private static final Scanner scanner = new Scanner(System.in);

    public static String getStringInput(String printOut) {
        System.out.print(printOut);
        return scanner.nextLine();
    }

    public static int getIntInput(String printOut) {
        System.out.print(printOut);
        int input = scanner.nextInt();
        scanner.nextLine();
        return input;
    }

    public static String getOptionMenu() {
        System.out.println("============================");
        System.out.println("[ search ] - Search");
        System.out.println("[ edit ] - Edit");
        System.out.println("[ add_row ] - Add Row");
        System.out.println("[ sort ] - Sort");
        System.out.println("[ print ] - Print");
        System.out.println("[ reset ] - Reset");
        System.out.println("[ x ] - Exit");
        System.out.println("============================");
        return scanner.nextLine();
    }

    public static void closeScanner() {
        scanner.close();
    }
}
