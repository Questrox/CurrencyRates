package services;

import data.CbrClient;
import data.DataParser;
import data.DbManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RateScheduler
{
    private final ScheduledExecutorService scheduler;

    public RateScheduler()
    {
        scheduler = Executors.newScheduledThreadPool(1);
    }

    public void start()
    {
        // В первый раз вычисляется время до первого запуска
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = LocalDateTime.of(now.toLocalDate(), LocalTime.of(12, 0));

        if (!nextRun.isAfter(now))
            nextRun = nextRun.plusDays(1);

        long initialDelay = Duration.between(now, nextRun).toSeconds();

        // Потом выполняется с задержкой в день
        scheduler.scheduleAtFixedRate(this::updateRates, initialDelay, TimeUnit.DAYS.toSeconds(1), TimeUnit.SECONDS);
    }

    private void updateRates()
    {
        try
        {
            System.out.println("Начинается запланированное обновление курсов");
            CbrClient client = new CbrClient();
            DataParser parser = new DataParser();

            String xml = client.fetchTodayRates();

            var rates = parser.parse(xml);

            DbManager.saveRates(rates);
        }
        catch (Exception e)
        {
            System.err.println("Не удалось обновить курсы: " + e.getMessage());
        }
    }

    public void stop()
    {
        scheduler.shutdown();
    }
}