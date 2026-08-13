import data.CbrClient;
import data.DataParser;
import data.DbManager;
import services.CurrencyService;
import services.RateScheduler;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите имя пользователя: ");
        String user = scanner.nextLine();

        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();
        try
        {
            DbManager.init(user, password);
        }
        catch (Exception e)
        {
            System.err.println(e.getMessage());
            return;
        }

        // При запуске сразу делается запрос
        CbrClient client = new CbrClient();
        DataParser parser = new DataParser();

        var fetchResult = client.fetchTodayRates();
        var parseResult = parser.parse(fetchResult);
        DbManager.saveRates(parseResult);

        // Обновление по расписанию каждый день в 12:00
        RateScheduler scheduler = new RateScheduler();
        scheduler.start();

        // Пример получения данных о валютах на дату
        var selectResult = DbManager.getRatesForDate(LocalDate.now());
        System.out.println("\nДанные на " + selectResult.getFirst().date() + ":");
        for (var res : selectResult)
        {
            System.out.println(res.name() + " (" + res.charCode() + ")" +": " + res.vunitRate() + " за ед.");
        }

        // Пример конвертации валют
        String fromCurrency = "AUD", toCurrency = "AZN";
        BigDecimal amount = BigDecimal.valueOf(100);
        var convertResult = CurrencyService.convert(fromCurrency, amount, toCurrency, LocalDate.now());
        System.out.println("\n" + amount + " " + fromCurrency + " = " + convertResult + " " + toCurrency);

        // Программа будет работать до ввода энтера
        System.out.println("\nПрограмма работает, нажмите Enter для выхода");
        scanner.nextLine();

        scheduler.stop();
    }
}