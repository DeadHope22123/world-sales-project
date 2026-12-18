package ru.urfu.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesAnalyzer {

    public static Map<String, Long> getUnitsByRegion(List<Sale> sales) {
        Map<String, Long> totals = new HashMap<>();
        for (Sale s : sales) {
            long sum = totals.getOrDefault(s.getRegion(), 0L);
            totals.put(s.getRegion(), sum + s.getUnitsSold());
        }

        List<Map.Entry<String, Long>> list = new ArrayList<>(totals.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        Map<String, Long> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Long> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    public static Sale getTopEuropeAsiaOrder(List<Sale> sales) {
        Sale best = null;
        for (Sale s : sales) {
            if (s.getRegion().equals("Europe") || s.getRegion().equals("Asia")) {
                if (best == null || s.getTotalProfit() > best.getTotalProfit()) {
                    best = s;
                }
            }
        }
        return best;
    }

    public static String getTopEuropeAsiaSum(List<Sale> sales) {
        Map<String, Double> sumByCountry = new HashMap<>();
        Map<String, String> regionByCountry = new HashMap<>();
        for (Sale s : sales) {
            if (s.getRegion().equals("Europe") || s.getRegion().equals("Asia")) {
                double sum = sumByCountry.getOrDefault(s.getCountry(), 0.0);
                sumByCountry.put(s.getCountry(), sum + s.getTotalProfit());
                regionByCountry.put(s.getCountry(), s.getRegion());
            }
        }
        String bestCountry = "";
        double max = -1;
        for (Map.Entry<String, Double> e : sumByCountry.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                bestCountry = e.getKey();
            }
        }
        if (bestCountry.isEmpty()) {
            return "Не найдено";
        }
        return String.format(Locale.US, "%s (%s) — %,.2f", bestCountry, regionByCountry.get(bestCountry), max);
    }

    public static Sale getTopAfricaInRange(List<Sale> sales) {
        Sale best = null;
        for (Sale s : sales) {
            boolean africa = s.getRegion().equals("Middle East and North Africa")
                    || s.getRegion().equals("Sub-Saharan Africa");
            if (africa && s.getTotalProfit() >= 420000 && s.getTotalProfit() <= 440000) {
                if (best == null || s.getTotalProfit() > best.getTotalProfit()) {
                    best = s;
                }
            }
        }
        return best;
    }
}
