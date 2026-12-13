package com.stagecraft.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reusable utility class for robust console input handling, validation,
 * and error recovery. Prevents common CLI input pitfalls such as scanner delimiter bugs.
 */
public class InputUtil {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static String readString(String prompt) {
        System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.RESET);
        String input = scanner.nextLine().trim();
        while (input.isEmpty()) {
            ConsoleUI.printWarning("Input cannot be empty.");
            System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.RESET);
            input = scanner.nextLine().trim();
        }
        return input;
    }

    public static String readOptionalString(String prompt, String defaultValue) {
        String suffix = (defaultValue != null && !defaultValue.isEmpty()) ? " [" + defaultValue + "]: " : ": ";
        System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.GRAY + suffix + ConsoleUI.RESET);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        return input;
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.RESET);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                ConsoleUI.printWarning(String.format("Please enter an integer between %d and %d.", min, max));
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid number format. Please enter a valid integer.");
            }
        }
    }

    public static double readDouble(String prompt, double min) {
        while (true) {
            System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.RESET);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= min) {
                    return value;
                }
                ConsoleUI.printWarning(String.format("Value must be at least %.2f.", min));
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid decimal format. Please enter a valid number.");
            }
        }
    }

    public static LocalDate readLocalDate(String prompt) {
        while (true) {
            System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.GRAY + " (YYYY-MM-DD): " + ConsoleUI.RESET);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                ConsoleUI.printError("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-15).");
            }
        }
    }

    public static LocalTime readLocalTime(String prompt) {
        while (true) {
            System.out.print(ConsoleUI.BRIGHT_CYAN + prompt + ConsoleUI.GRAY + " (HH:mm in 24-hr): " + ConsoleUI.RESET);
            String input = scanner.nextLine().trim();
            try {
                return LocalTime.parse(input, TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                ConsoleUI.printError("Invalid time format. Please use HH:mm (e.g., 14:30).");
            }
        }
    }

    public static boolean readConfirmation(String prompt) {
        System.out.print(ConsoleUI.BRIGHT_YELLOW + prompt + " (y/n): " + ConsoleUI.RESET);
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    public static void pressEnterToContinue() {
        System.out.print(ConsoleUI.DIM + "\nPress Enter to continue..." + ConsoleUI.RESET);
        scanner.nextLine();
    }
}
