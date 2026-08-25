import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private UserService userService;
    private Scanner scanner;

    public ConsoleMenu() {
        this.userService = new UserService();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            System.out.println();
            System.out.println("     МЕНЮ     ");
            System.out.println("1 - создать пользователя");
            System.out.println("2 - найти по ID");
            System.out.println("3 - показать всех");
            System.out.println("4 - обновить");
            System.out.println("5 - удалить");
            System.out.println("0 - выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> create();
                    case "2" -> find();
                    case "3" -> list();
                    case "4" -> update();
                    case "5" -> delete();
                    case "0" -> {
                        System.out.println("Пока!");
                        return;
                    }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void create() {
        System.out.print("Имя: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Возраст: ");
        int age = readInt();

        UserResponseDTO response = userService.createUser(new UserCreateRequest(name, email, age));
        System.out.println("Создан: " + response);
    }

    private void find() {
        System.out.print("ID: ");
        long id = readLong();
        UserResponseDTO user = userService.getUserById(id);
        if (user == null) {
            System.out.println("Не найден");
        } else {
            System.out.println(user);
        }
    }

    private void list() {
        List<UserResponseDTO> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Список пуст");
        } else {
            for (UserResponseDTO user : users) {
                System.out.println(user);
            }
        }
    }

    private void update() {
        System.out.print("ID: ");
        long id = readLong();
        System.out.print("Новое имя: ");
        String name = scanner.nextLine();
        System.out.print("Новый email: ");
        String email = scanner.nextLine();
        System.out.print("Новый возраст: ");
        int age = readInt();

        UserResponseDTO response = userService.updateUser(id, new UserUpdateRequest(name, email, age));
        System.out.println("Обновлён: " + response);
    }

    private void delete() {
        System.out.print("ID: ");
        long id = readLong();
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            System.out.println("Удалён");
        } else {
            System.out.println("Не найден");
        }
    }

    private int readInt() {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Введите число: ");
            }
        }
    }

    private long readLong() {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.print("Введите число (ID): ");
            }
        }
    }
}
