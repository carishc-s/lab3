import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleApp {

    private static final String EXIT_COMMAND = "exit";

    private final StatisticsService statisticsService;
    public ConsoleApp(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }
    public void run() {
        System.out.println("Программа анализа адресных справочников запущена.");
        System.out.println("Введите путь к файлу (.csv или .xml) или '" + EXIT_COMMAND + "' для выхода.");

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.print("\n> ");
                if (!scanner.hasNextLine()) {
                    System.out.println("\nВвод завершён. Выход из программы.");
                    break;
                }

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Пустой ввод. Укажите путь к файлу или '" + EXIT_COMMAND + "'.");
                    continue;
                }

                if (EXIT_COMMAND.equalsIgnoreCase(input)) {
                    System.out.println("Завершение работы...");
                    break;
                }

                processFile(input);
            }
        } catch (Exception e) {
            System.out.println("Ошибка консоли: " + e.getMessage());
        }
    }

    private void processFile(String rawPath) {
        String cleanedPath = rawPath.replaceAll("^\"|\"$", "").trim();
        long startNs = System.nanoTime();

        try {
            File file = new File(cleanedPath);
            if (!file.exists() || !file.isFile()) {
                System.out.println("Ошибка: файл не найден по пути: " + cleanedPath);
                return;
            }

            FileParser parser = resolveParser(file.getName());
            List<AddressRecord> records = parser.parse(file);

            System.out.println("Загружено записей: " + records.size());
            statisticsService.calculateAndPrintStatistics(records);
            printElapsedTime(startNs);
        } catch (Exception e) {
            System.out.println("Ошибка при обработке файла: " + e.getMessage());
        }
    }

    private FileParser resolveParser(String fileName) {
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        if (lowerName.endsWith(".csv")) {
            return new CsvFileParser();
        }
        if (lowerName.endsWith(".xml")) {
            return new XmlFileParser();
        }
        throw new IllegalArgumentException(
                "Неподдерживаемый формат файла '" + fileName + "'. Ожидается .csv или .xml");
    }

    private void printElapsedTime(long startNs) {
        double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
        System.out.printf(Locale.US, "%n3. ВРЕМЯ ОБРАБОТКИ ФАЙЛА%n%.3f мс%n", elapsedMs);
    }
}