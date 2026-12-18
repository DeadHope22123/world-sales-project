package ru.urfu.sales;

import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Sale> salesFromCsv = CsvReader.read(Paths.get("data", "world_sales.csv"));
        System.out.println("Прочитано из CSV: " + salesFromCsv.size());

        Database db = new Database("sales.db");
        db.saveAll(salesFromCsv);
        List<Sale> sales = db.loadAll();
        System.out.println("Загружено из SQLite (3НФ): " + sales.size());

        System.out.println("\nЗадача 1. Продано товаров по регионам:");
        Map<String, Long> byRegion = SalesAnalyzer.getUnitsByRegion(sales);
        for (Map.Entry<String, Long> e : byRegion.entrySet()) {
            System.out.printf(Locale.US, "  %-36s : %,d шт.%n", e.getKey(), e.getValue());
        }

        Sale topEurAsia = SalesAnalyzer.getTopEuropeAsiaOrder(sales);
        System.out.println("\nЗадача 2. Макс. доход в Европе и Азии:");
        System.out.printf(Locale.US, "  По записи Total Profit: %s (%s) — %,.2f%n",
                topEurAsia.getCountry(), topEurAsia.getRegion(), topEurAsia.getTotalProfit());
        System.out.println("  По сумме заказов страны: " + SalesAnalyzer.getTopEuropeAsiaSum(sales));

        Sale topAfrica = SalesAnalyzer.getTopAfricaInRange(sales);
        System.out.println("\nЗадача 3. Макс. доход 420–440 тыс. (Ближний Восток и Африка):");
        System.out.printf(Locale.US, "  Ответ: %s (%s) — %,.2f (%s)%n",
                topAfrica.getCountry(), topAfrica.getRegion(), topAfrica.getTotalProfit(), topAfrica.getItemType());

        System.out.println("\nПроверка SQL-запросами:");
        System.out.println("  SQL Задача 1 (регионов): " + db.queryUnitsByRegion().size());
        System.out.println("  SQL Задача 2: " + db.queryTopEuropeAsia());
        System.out.println("  SQL Задача 3: " + db.queryTopAfricaInRange());

        ChartMaker.savePng(byRegion, Paths.get("screenshots", "chart.png"));
        System.out.println("\nГрафик сохранён: screenshots/chart.png");
    }
}
