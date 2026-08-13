package data;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CbrClient
{
    private final HttpClient client;

    public CbrClient()
    {
        client = HttpClient.newHttpClient();
    }

    public String fetchTodayRates()
    {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String formattedDate = currentDate.format(formatter);

        String url = "http://www.cbr.ru/scripts/XML_daily.asp?date_req=" + formattedDate;

        try
        {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Получены данные о текущих курсах валют");
            return response.body();

        } catch (Exception e)
        {
            throw new RuntimeException("Не удалось получить данные", e);
        }
    }
}