package data;

import models.CurrencyRate;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;


public class DbManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/CurrencyRates";
    private static String user;
    private static String password;

    public static void init(String inputUser, String inputPassword)
    {
        user = inputUser;
        password = inputPassword;

        String createCurrenciesTable = """
                CREATE TABLE IF NOT EXISTS Currencies (
                    CharCode VARCHAR(3) PRIMARY KEY,
                    NumCode VARCHAR(3) NOT NULL UNIQUE,
                    Name VARCHAR(100) NOT NULL
                )
                """;

        String createRatesTable = """
                CREATE TABLE IF NOT EXISTS Rates (
                    Id BIGSERIAL PRIMARY KEY,
                    CharCode VARCHAR(3) NOT NULL,
                    Nominal INTEGER NOT NULL,
                    Value NUMERIC(15, 6) NOT NULL,
                    VunitRate NUMERIC(15, 6) NOT NULL,
                    RateDate DATE NOT NULL,

                    CONSTRAINT fk_rates_currency
                        FOREIGN KEY (CharCode)
                        REFERENCES Currencies(CharCode),

                    CONSTRAINT uq_rates_currency_date
                        UNIQUE (CharCode, RateDate)
                )
                """;

        try (Connection connection = DriverManager.getConnection(URL, user, password);
             Statement statement = connection.createStatement())
        {
            statement.executeUpdate(createCurrenciesTable);
            statement.executeUpdate(createRatesTable);
            System.out.println("База данных инициализирована.");

        } catch (SQLException e)
        {
            if ("3D000".equals(e.getSQLState()))
                throw new RuntimeException("База данных CurrencyRates не существует");

            if ("28P01".equals(e.getSQLState()))
                throw new RuntimeException("Неверное имя пользователя или пароль");

            throw new RuntimeException("Не удалось подключиться к базе данных", e);
        }
    }
    public static void saveRates(List<CurrencyRate> rates)
    {
        // Если нет валюты в Rates, то добавляем ее. Если она есть, то добавится только запись в Rates
        String insertCurrency = """
                INSERT INTO Currencies (CharCode, NumCode, Name)
                VALUES (?, ?, ?)
                ON CONFLICT (CharCode) DO NOTHING
                """;

        String insertRate = """
                INSERT INTO Rates (CharCode, Nominal, Value, VunitRate, RateDate)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (CharCode, RateDate) DO NOTHING
                """;

        try (Connection connection = DriverManager.getConnection(URL, user, password);
             PreparedStatement currencyStatement = connection.prepareStatement(insertCurrency);
             PreparedStatement rateStatement = connection.prepareStatement(insertRate))
        {
            connection.setAutoCommit(false);
            for (CurrencyRate rate : rates)
            {
                currencyStatement.setString(1, rate.charCode());
                currencyStatement.setString(2, rate.numCode());
                currencyStatement.setString(3, rate.name());

                currencyStatement.executeUpdate();

                rateStatement.setString(1, rate.charCode());
                rateStatement.setInt(2, rate.nominal());
                rateStatement.setBigDecimal(3, rate.value());
                rateStatement.setBigDecimal(4, rate.vunitRate());
                rateStatement.setDate(5, java.sql.Date.valueOf(rate.date()));

                rateStatement.executeUpdate();
            }
            connection.commit();
            System.out.println("Данные о текущих курсах валют успешно загружены в БД");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Не удалось загрузить новые данные в БД", e);
        }
    }

    public static List<CurrencyRate> getRatesForDate(LocalDate date)
    {
        String getRates = """
            SELECT r.CharCode, c.NumCode, c.Name, r.Nominal, r.Value, r.VunitRate, r.RateDate FROM Rates r
            JOIN Currencies c ON r.CharCode = c.CharCode
            WHERE r.RateDate = ?
            ORDER BY c.Name
            """;

        List<CurrencyRate> rates = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(URL, user, password);
             PreparedStatement statement = connection.prepareStatement(getRates))
        {
            statement.setDate(
                    1,
                    java.sql.Date.valueOf(date)
            );

            try (ResultSet resultSet = statement.executeQuery())
            {
                while (resultSet.next())
                {
                    CurrencyRate rate = new CurrencyRate(
                            resultSet.getString("CharCode"),
                            resultSet.getString("NumCode"),
                            resultSet.getString("Name"),
                            resultSet.getInt("Nominal"),
                            resultSet.getBigDecimal("Value"),
                            resultSet.getBigDecimal("VunitRate"),
                            resultSet.getDate("RateDate").toLocalDate()
                    );

                    rates.add(rate);
                }
            }
            return rates;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Не удалось получить курсы за дату " + date, e);
        }
    }

    public static BigDecimal getRateFromDb(String charCode, LocalDate date)
    {
        String sql = """
            SELECT VunitRate
            FROM Rates
            WHERE CharCode = ?
              AND RateDate = ?
            """;

        try (Connection connection = DriverManager.getConnection(URL, user, password);
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, charCode);
            statement.setDate(
                    2,
                    java.sql.Date.valueOf(date)
            );

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (!resultSet.next())
                    throw new RuntimeException("Курс валюты " + charCode + " за " + date + " не найден");

                return resultSet.getBigDecimal("VunitRate");
            }

        }
        catch (SQLException e)
        {
            throw new RuntimeException( "Не удалось получить курс валюты " + charCode, e);
        }
    }
}