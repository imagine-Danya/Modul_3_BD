public class Main {
    public static void main(String[] args) {
        System.out.println("Приложение user-service запущено");
        try {
            ConsoleMenu menu = new ConsoleMenu();
            menu.start();
            System.out.println("Приложение завершено");
        } catch (Exception e) {
            System.err.println("Работа остановлена: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
