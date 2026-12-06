package attendance;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** "Клас 3": головний метод - текстове меню роботи з журналом відвідування. */
public class Program {
    private static Scanner in;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        in = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("=== Початкові дані: дисципліна ===");
        while (true) {
            try {
                AttendanceDataManager.init(new Course(ask("Код дисципліни: "), ask("Назва дисципліни: ")));
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка даних: " + e.getMessage());
                if (!in.hasNextLine()) return;
            }
        }

        boolean run = true;
        while (run) {
            System.out.println();
            System.out.println("=== Журнал відвідування занять ===");
            System.out.println("1. Зареєструвати пропуск (ввести запис з консолі)");
            System.out.println("2. Підтвердити поважну причину пропуску");
            System.out.println("3. Показати відомість (таблиця)");
            System.out.println("4. Показати підсумок пропущених годин");
            System.out.println("5. Зберегти відомість у файл");
            System.out.println("6. Завантажити відомість з файлу");
            System.out.println("7. Видалити запис");
            System.out.println("0. Вихід");
            System.out.print("Ваш вибір: ");
            if (!in.hasNextLine()) break;
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addRecord(); break;
                    case "2":
                        AttendanceDataManager.printData();
                        AttendanceDataManager.confirmExcuse(askInt("Номер запису: "),
                                ask("Причина: "), askInt("Виправдано годин: "));
                        System.out.println("Поважну причину підтверджено.");
                        break;
                    case "3": AttendanceDataManager.printData(); break;
                    case "4": AttendanceDataManager.printSummary(); break;
                    case "5":
                        AttendanceDataManager.saveData(ask("Ім'я файлу для запису: "));
                        System.out.println("Збережено записів: " + AttendanceDataManager.getJournal().getRecords().size());
                        break;
                    case "6":
                        System.out.println("Завантажено записів: " + AttendanceDataManager.readData(ask("Ім'я файлу для читання: ")));
                        break;
                    case "7":
                        AttendanceDataManager.printData();
                        AttendanceDataManager.removeRecord(askInt("Номер запису: "));
                        System.out.println("Запис видалено.");
                        break;
                    case "0": run = false; break;
                    default: System.out.println("Невідомий пункт меню.");
                }
            } catch (IOException e) {
                System.out.println("Помилка введення-виведення: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException
                     | DateTimeParseException e) {
                System.out.println("Помилка даних: " + e.getMessage());
            }
        }
        System.out.println("Роботу завершено.");
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private static int askInt(String prompt) {
        String s = ask(prompt);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + s + "' - не ціле число");
        }
    }

    private static void addRecord() {
        String name = ask("ПІБ студента: ");
        LocalDate date = LocalDate.parse(ask("Дата (РРРР-ММ-ДД): "));
        int lesson = askInt("Номер пари (1-6): ");
        int hours = askInt("Пропущено годин (1-4): ");
        AttendanceDataManager.add(name, date, lesson, hours);
        System.out.println("Пропуск зареєстровано.");
    }
}
