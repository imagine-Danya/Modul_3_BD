import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Hibernate {
    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                sessionFactory = new Configuration().configure().buildSessionFactory();
            } catch (Exception e) {
                System.err.println("НЕ УДАЛОСЬ ПОДКЛЮЧИТЬСЯ К PostgreSQL");
                System.err.println("Ошибка: " + e.getMessage());
                throw new RuntimeException("Ошибка подключения к PostgreSQL", e);
            }
        }
        return sessionFactory;
    }
}
