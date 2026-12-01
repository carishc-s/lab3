public class Main {
    public static void main(String[] args) {
        StatisticsService statisticsService = new StatisticsService();
        ConsoleApp app = new ConsoleApp(statisticsService);
        app.run();
    }
}