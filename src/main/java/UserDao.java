import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class UserDao {
    private SessionFactory factory;

    public UserDao() {
        this.factory = Hibernate.getSessionFactory();
    }

    public UserDao(SessionFactory factory) {
        this.factory = factory;
    }

    public User save(User user) {
        Transaction tx = null;
        try {
            Session session = factory.openSession();
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
            session.close();
            return user;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Не удалось сохранить: " + e.getMessage());
        }
    }

    public User findById(Long id) {
        try {
            Session session = factory.openSession();
            User user = session.find(User.class, id);
            session.close();
            return user;
        } catch (Exception e) {
            throw new RuntimeException("Не удалось найти: " + e.getMessage());
        }
    }

    public List<User> findAll() {
        try {
            Session session = factory.openSession();
            List<User> users = session.createQuery("FROM User ORDER BY id", User.class).getResultList();
            session.close();
            return users;
        } catch (Exception e) {
            throw new RuntimeException("Не удалось получить список: " + e.getMessage());
        }
    }

    public User update(User user) {
        Transaction tx = null;
        try {
            Session session = factory.openSession();
            tx = session.beginTransaction();
            session.merge(user);
            tx.commit();
            session.close();
            return user;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Не удалось обновить: " + e.getMessage());
        }
    }

    public boolean delete(Long id) {
        Transaction tx = null;
        try {
            Session session = factory.openSession();
            tx = session.beginTransaction();
            User user = session.find(User.class, id);
            if (user == null) {
                tx.commit();
                session.close();
                return false;
            }
            session.remove(user);
            tx.commit();
            session.close();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Не удалось удалить: " + e.getMessage());
        }
    }
}
