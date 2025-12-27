package org.example.utils;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.example.entities.Country;
import org.example.entities.City;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            configuration.addAnnotatedClass(Country.class);
            configuration.addAnnotatedClass(City.class);

            sessionFactory = configuration.buildSessionFactory();
            System.out.println(" SessionFactory создана успешно!");

        } catch (Throwable ex) {
            System.err.println(" Ошибка создания SessionFactory: " + ex);
            ex.printStackTrace();
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            System.out.println(" SessionFactory закрыта.");
        }
    }


    public static void testConnection() {
        try (var session = sessionFactory.openSession()) {

            String version = (String) session.createNativeQuery("SELECT version()").uniqueResult();
            System.out.println(" Подключение к: " + version.split(",")[0]);

            System.out.println(" Зарегистрированные сущности:");
            var metamodel = sessionFactory.getMetamodel();
            metamodel.getEntities().forEach(entity ->
                    System.out.println("  • " + entity.getName())
            );
        } catch (Exception e) {
            System.err.println(" Ошибка при тестировании: " + e.getMessage());
        }
    }
}