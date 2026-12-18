package ru.urfu.sales;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.telegram.telegrambots.bots.DefaultBotOptions;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectTest {

    @TempDir
    Path tempDir;

    @Test
    void testCsvAndDates() throws Exception {
        assertEquals(LocalDate.of(2015, 8, 31), CsvReader.parseDate("8/31/2015"));
        assertEquals(LocalDate.of(2010, 12, 8), CsvReader.parseDate("08.12.2010"));

        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        assertEquals(499, sales.size());
    }

    @Test
    void testTask1Regions() throws Exception {
        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        Map<String, Long> byRegion = SalesAnalyzer.getUnitsByRegion(sales);

        assertEquals(7, byRegion.size());
        assertEquals(739199L, byRegion.get("Sub-Saharan Africa"));
        assertEquals(604119L, byRegion.get("Europe"));
    }

    @Test
    void testTask2EuropeAsia() throws Exception {
        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        Sale top = SalesAnalyzer.getTopEuropeAsiaOrder(sales);

        assertNotNull(top);
        assertEquals("Serbia", top.getCountry());
        assertEquals(1731397.46, top.getTotalProfit(), 0.01);
        assertTrue(SalesAnalyzer.getTopEuropeAsiaSum(sales).contains("Brunei"));
    }

    @Test
    void testTask3AfricaRange() throws Exception {
        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        Sale top = SalesAnalyzer.getTopAfricaInRange(sales);

        assertNotNull(top);
        assertEquals("Tanzania", top.getCountry());
        assertEquals(437811.60, top.getTotalProfit(), 0.01);
    }

    @Test
    void testDatabaseAndBot() throws Exception {
        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        Database db = new Database(tempDir.resolve("test.db").toString());
        db.saveAll(sales);

        assertEquals(499, db.loadAll().size());
        assertEquals(7, db.queryUnitsByRegion().size());
        assertTrue(db.queryTopEuropeAsia().contains("Serbia"));
        assertTrue(db.queryTopAfricaInRange().contains("Tanzania"));

        SalesBot bot = new SalesBot(new DefaultBotOptions(), "TestBot", "fake", sales);
        try {
            assertTrue(bot.makeReply("/regions").contains("Sub-Saharan Africa"));
            assertTrue(bot.makeReply("/top").contains("Serbia"));
            assertTrue(bot.makeReply("/africa").contains("Tanzania"));

            byte[] png = ChartMaker.toPngBytes(SalesAnalyzer.getUnitsByRegion(sales));
            assertTrue(png.length > 100);
        } finally {
            bot.stop();
        }
    }
}
