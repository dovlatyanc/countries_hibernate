package org.example;

import org.example.dao.CountryDAO;
import org.example.entities.Country;
import org.example.entities.City;
import org.example.utils.HibernateUtil;

import java.util.List;
import java.util.Scanner;

public class MenuApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CountryDAO countryDAO = new CountryDAO();

    public static void main(String[] args) {

        HibernateUtil.testConnection();

        boolean exit = false;
        while (!exit) {
            printMenu();
            int choice = getIntInput("Выберите пункт меню: ");

            switch (choice) {
                case 1 -> showAllCountries();
                case 2 -> showCitiesByCountry();
                case 3 -> showAllCapitals();
                case 4 -> showCapitalByCountry();
                case 5 -> showTop3ByCityCount();
                case 6 -> showTop3ByPopulation();
                case 7 -> showBottom3ByPopulation();
                case 8 -> showAverageCityPopulation();
                case 9 -> showDuplicateCityNames();
                case 10 -> showUniqueCityNames();
                case 11 -> showCountriesByCityRange();
                case 12 -> addCountry();
                case 13 -> updateCountry();
                case 14 -> deleteCountry();
                case 0 -> exit = true;
                default -> System.out.println("Неверный выбор!");
            }

            if (!exit) {
                System.out.println("\nНажмите Enter для продолжения...");
                scanner.nextLine();
            }
        }

        HibernateUtil.shutdown();
        System.out.println("Программа завершена.");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\nГЛАВНОЕ МЕНЮ ");
        System.out.println("Задание 2");
        System.out.println("1. Показать все страны");
        System.out.println("2. Показать города страны");
        System.out.println("3. Показать все столицы");
        System.out.println("4. Показать столицу страны");

        System.out.println("Задание 3");
        System.out.println("5. Топ-3 страны по количеству городов");
        System.out.println("6. Топ-3 страны по населению");
        System.out.println("7. Топ-3 страны с наименьшим населением");
        System.out.println("8. Среднее население городов страны");

        System.out.println("Задание 4");
        System.out.println("9. Города с одинаковыми названиями");
        System.out.println("10. Уникальные названия городов");
        System.out.println("11. Страны по диапазону городов");

        System.out.println("Задание 5");
        System.out.println("12. Добавить страну");
        System.out.println("13. Обновить страну");
        System.out.println("14. Удалить страну");

        System.out.println("0. Выход");
    }

    private static void showAllCountries() {
        System.out.println("\nВсе страны");
        List<Country> countries = countryDAO.getAllCountries();
        if (countries.isEmpty()) {
            System.out.println("Стран нет в базе данных.");
        } else {
            countries.forEach(c -> {
                System.out.printf("ID: %d, Название: %s, Столица: %s, Население: %,d%n",
                        c.getId(), c.getName(), c.getCapital(), c.getPopulation());
            });
        }
    }

    private static void showCitiesByCountry() {
        System.out.println("\nГорода страны");
        showAllCountries();

        Long countryId = getLongInput("Введите ID страны: ");
        List<City> cities = countryDAO.getCitiesByCountry(countryId);

        if (cities.isEmpty()) {
            System.out.println("У этой страны нет городов в базе данных.");
        } else {
            System.out.println("Города:");
            cities.forEach(c -> {
                System.out.printf("  - %s (Население: %,d, Столица: %s)%n",
                        c.getName(), c.getPopulation(), c.getIsCapital() ? "Да" : "Нет");
            });
        }
    }

    private static void showAllCapitals() {
        System.out.println("\nВсе столицы");
        List<String> capitals = countryDAO.getAllCapitals();
        if (capitals.isEmpty()) {
            System.out.println("Столиц нет в базе данных.");
        } else {
            capitals.forEach(System.out::println);
        }
    }

    private static void showCapitalByCountry() {
        System.out.println("\nСтолица страны");
        scanner.nextLine(); // Очистка буфера
        System.out.print("Введите название страны: ");
        String countryName = scanner.nextLine();

        String capital = countryDAO.getCapitalByCountry(countryName);
        if (capital == null) {
            System.out.println("Страна не найдена или столица не указана.");
        } else {
            System.out.println("Столица: " + capital);
        }
    }

    private static void showTop3ByCityCount() {
        System.out.println("\nТоп-3 страны по количеству городов");
        List<Object[]> results = countryDAO.getTop3CountriesByCityCount();
        if (results.isEmpty()) {
            System.out.println("Нет данных.");
        } else {
            for (int i = 0; i < results.size(); i++) {
                Object[] row = results.get(i);
                System.out.printf("%d. %s - %d городов%n", i + 1, row[0], row[1]);
            }
        }
    }

    private static void showTop3ByPopulation() {
        System.out.println("\nТоп-3 страны по населению");
        List<Country> countries = countryDAO.getTop3CountriesByPopulation();
        if (countries.isEmpty()) {
            System.out.println("Нет данных.");
        } else {
            for (int i = 0; i < countries.size(); i++) {
                Country c = countries.get(i);
                System.out.printf("%d. %s - %,d жителей%n", i + 1, c.getName(), c.getPopulation());
            }
        }
    }

    private static void showBottom3ByPopulation() {
        System.out.println("\nТоп-3 страны с наименьшим населением");
        List<Country> countries = countryDAO.getBottom3CountriesByPopulation();
        if (countries.isEmpty()) {
            System.out.println("Нет данных.");
        } else {
            for (int i = 0; i < countries.size(); i++) {
                Country c = countries.get(i);
                System.out.printf("%d. %s - %,d жителей%n", i + 1, c.getName(), c.getPopulation());
            }
        }
    }

    private static void showAverageCityPopulation() {
        System.out.println("\nСреднее население городов страны");
        showAllCountries();

        Long countryId = getLongInput("Введите ID страны: ");
        Double average = countryDAO.getAverageCityPopulation(countryId);

        if (average == null) {
            System.out.println("Нет данных о городах в этой стране.");
        } else {
            System.out.printf("Среднее население городов: %.0f жителей%n", average);
        }
    }

    private static void showDuplicateCityNames() {
        System.out.println("\nГорода с одинаковыми названиями");
        List<Object[]> results = countryDAO.getDuplicateCityNames();
        if (results.isEmpty()) {
            System.out.println("Нет городов с одинаковыми названиями.");
        } else {
            results.forEach(row -> {
                System.out.printf("Город '%s' встречается в %d странах%n", row[0], row[1]);
            });
        }
    }

    private static void showUniqueCityNames() {
        System.out.println("\nУникальные названия городов");
        List<String> cities = countryDAO.getUniqueCityNames();
        if (cities.isEmpty()) {
            System.out.println("Нет городов в базе данных.");
        } else {
            cities.forEach(System.out::println);
        }
    }

    private static void showCountriesByCityRange() {
        System.out.println("\nСтраны по диапазону городов");
        int min = getIntInput("Минимальное количество городов: ");
        int max = getIntInput("Максимальное количество городов: ");

        List<Object[]> results = countryDAO.getCountriesByCityRange(min, max);
        if (results.isEmpty()) {
            System.out.println("Стран с таким количеством городов не найдено.");
        } else {
            results.forEach(row -> {
                System.out.printf("%s - %d городов%n", row[0], row[1]);
            });
        }
    }

    private static void addCountry() {
        System.out.println("\nДобавление страны");
        scanner.nextLine(); // Очистка буфера

        System.out.print("Название страны: ");
        String name = scanner.nextLine();

        System.out.print("Столица: ");
        String capital = scanner.nextLine();

        long population = getLongInput("Население: ");

        Country country = new Country(name, capital, population);
        Long id = countryDAO.addCountry(country);

        System.out.println("Страна добавлена с ID: " + id);
    }

    private static void updateCountry() {
        System.out.println("\nОбновление страны");
        showAllCountries();

        Long id = getLongInput("Введите ID страны для обновления: ");
        Country country = countryDAO.getCountryById(id);

        if (country == null) {
            System.out.println("Страна не найдена.");
            return;
        }

        scanner.nextLine(); // Очистка буфера
        System.out.println("Текущие данные: " + country);

        System.out.print("Новое название : ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) country.setName(name);

        System.out.print("Новая столица : ");
        String capital = scanner.nextLine();
        if (!capital.isEmpty()) country.setCapital(capital);

        System.out.print("Новое население (введите 0 для без изменений): ");
        long population = getLongInput("");
        if (population > 0) country.setPopulation(population);

        countryDAO.updateCountry(country);
        System.out.println("Страна обновлена.");
    }

    private static void deleteCountry() {
        System.out.println("\nУдаление страны");
        showAllCountries();

        Long id = getLongInput("Введите ID страны для удаления: ");

        System.out.print("Вы уверены? (да/нет): ");
        scanner.nextLine();
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            countryDAO.deleteCountry(id);
            System.out.println("Страна удалена.");
        } else {
            System.out.println("Удаление отменено.");
        }
    }
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Введите число: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // Очистка буфера
        return value;
    }

    private static Long getLongInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextLong()) {
            System.out.print("Введите число: ");
            scanner.next();
        }
        long value = scanner.nextLong();
        scanner.nextLine(); // Очистка буфера
        return value;
    }
}