package org.example.dao;

import org.example.entities.Country;
import org.example.entities.City;
import org.example.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class CountryDAO {

    public List<Country> getAllCountries() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Country ORDER BY name", Country.class).list();
        }
    }

    public List<City> getCitiesByCountry(Long countryId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM City c WHERE c.country.id = :countryId ORDER BY c.name";
            return session.createQuery(hql, City.class)
                    .setParameter("countryId", countryId)
                    .list();
        }
    }


    public List<String> getAllCapitals() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.capital FROM Country c WHERE c.capital IS NOT NULL ORDER BY c.capital";
            return session.createQuery(hql, String.class).list();
        }
    }

    public String getCapitalByCountry(String countryName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.capital FROM Country c WHERE c.name = :countryName";
            return session.createQuery(hql, String.class)
                    .setParameter("countryName", countryName)
                    .uniqueResult();
        }
    }


    public List<Object[]> getTop3CountriesByCityCount() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.name, COUNT(city) as cityCount " +
                    "FROM Country c LEFT JOIN c.cities city " +
                    "GROUP BY c.id, c.name " +
                    "ORDER BY cityCount DESC, c.name";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setMaxResults(3);
            return query.list();
        }
    }

    public List<Country> getTop3CountriesByPopulation() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Country c WHERE c.population IS NOT NULL " +
                    "ORDER BY c.population DESC";

            Query<Country> query = session.createQuery(hql, Country.class);
            query.setMaxResults(3);
            return query.list();
        }
    }

    public List<Country> getBottom3CountriesByPopulation() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Country c WHERE c.population IS NOT NULL " +
                    "ORDER BY c.population ASC";

            Query<Country> query = session.createQuery(hql, Country.class);
            query.setMaxResults(3);
            return query.list();
        }
    }

    public Double getAverageCityPopulation(Long countryId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT AVG(c.population) " +
                    "FROM City c " +
                    "WHERE c.country.id = :countryId AND c.population IS NOT NULL";

            return session.createQuery(hql, Double.class)
                    .setParameter("countryId", countryId)
                    .uniqueResult();
        }
    }

    public List<Object[]> getDuplicateCityNames() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.name, COUNT(DISTINCT c.country.id) as countryCount " +
                    "FROM City c " +
                    "GROUP BY c.name " +
                    "HAVING COUNT(DISTINCT c.country.id) > 1 " +
                    "ORDER BY countryCount DESC, c.name";

            return session.createQuery(hql, Object[].class).list();
        }
    }

    public List<String> getUniqueCityNames() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT c.name FROM City c ORDER BY c.name";
            return session.createQuery(hql, String.class).list();
        }
    }


    public List<Object[]> getCountriesByCityRange(int minCities, int maxCities) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.name, COUNT(city) as cityCount " +
                    "FROM Country c LEFT JOIN c.cities city " +
                    "GROUP BY c.id, c.name " +
                    "HAVING COUNT(city) BETWEEN :min AND :max " +
                    "ORDER BY cityCount DESC, c.name";

            return session.createQuery(hql, Object[].class)
                    .setParameter("min", minCities)
                    .setParameter("max", maxCities)
                    .list();
        }
    }

    public Long addCountry(Country country) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        Long id = null;

        try {
            transaction = session.beginTransaction();
            id = (Long) session.save(country);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
        return id;
    }


    public void updateCountry(Country country) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            session.update(country);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public void deleteCountry(Long countryId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            Country country = session.get(Country.class, countryId);
            if (country != null) {
                session.delete(country);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    // Поиск страны по имени
    public Country findCountryByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Country c WHERE c.name = :name";
            return session.createQuery(hql, Country.class)
                    .setParameter("name", name)
                    .uniqueResult();
        }
    }


    public Country getCountryById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Country.class, id);
        }
    }
}