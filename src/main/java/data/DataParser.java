package data;

import models.CurrencyRate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DataParser {

    public List<CurrencyRate> parse(String xml)
    {
        try
        {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource inputSource = new InputSource(new StringReader(xml));
            Document document = builder.parse(inputSource);

            Element root = document.getDocumentElement();
            String dateString = root.getAttribute("Date");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate date = LocalDate.parse(dateString, formatter);
            NodeList nodeList = document.getElementsByTagName("Valute");

            List<CurrencyRate> rates = new ArrayList<>();

            for (int i = 0; i < nodeList.getLength(); i++)
            {
                Element valute = (Element) nodeList.item(i);
                String charCode = valute.getElementsByTagName("CharCode").item(0).getTextContent();
                String numCode =valute.getElementsByTagName("NumCode").item(0).getTextContent();
                String name = valute.getElementsByTagName("Name").item(0).getTextContent();
                int nominal = Integer.parseInt(valute.getElementsByTagName("Nominal").item(0).getTextContent());
                BigDecimal value = new BigDecimal(valute.getElementsByTagName("Value").item(0)
                                        .getTextContent().replace(',', '.') );
                BigDecimal vunitRate = new BigDecimal(valute.getElementsByTagName("VunitRate").item(0)
                                        .getTextContent().replace(',', '.'));
                rates.add(new CurrencyRate(charCode, numCode, name, nominal, value, vunitRate, date));
            }

            return rates;
        }
        catch (Exception e)
        {
            throw new RuntimeException("Не удалось обработать полученные данные", e);
        }
    }
}