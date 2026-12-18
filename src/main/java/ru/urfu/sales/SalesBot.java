package ru.urfu.sales;

import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SalesBot extends TelegramLongPollingBot {
    private final String username;
    private final List<Sale> sales;
    private final ExecutorService pool;

    public SalesBot(DefaultBotOptions options, String username, String token, List<Sale> sales) {
        super(options, token);
        this.username = username;
        this.sales = sales;
        this.pool = Executors.newFixedThreadPool(4);
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update == null || !update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();
        pool.submit(() -> handleCommand(chatId, text));
    }

    private void handleCommand(long chatId, String text) {
        try {
            String answer = makeReply(text);
            SendMessage msg = new SendMessage(String.valueOf(chatId), answer);
            execute(msg);

            if (text.equalsIgnoreCase("/regions")) {
                Map<String, Long> data = SalesAnalyzer.getUnitsByRegion(sales);
                byte[] png = ChartMaker.toPngBytes(data);
                SendPhoto photo = new SendPhoto();
                photo.setChatId(String.valueOf(chatId));
                photo.setPhoto(new InputFile(new ByteArrayInputStream(png), "chart.png"));
                photo.setCaption("График продаж по регионам");
                execute(photo);
            }
        } catch (Exception e) {
            System.err.println("Ошибка бота: " + e.getMessage());
        }
    }

    public String makeReply(String text) {
        if (text.equalsIgnoreCase("/start") || text.equalsIgnoreCase("/help")) {
            return "Бот проекта «Продажа продуктов в мире» (Вариант 6).\n\n"
                    + "Команды:\n"
                    + "/regions — Задача 1: товары по регионам + график\n"
                    + "/top — Задача 2: макс. доход в Европе и Азии\n"
                    + "/africa — Задача 3: доход 420–440 тыс. в Африке\n"
                    + "/all — все 3 задачи сразу";
        }

        if (text.equalsIgnoreCase("/regions")) {
            Map<String, Long> data = SalesAnalyzer.getUnitsByRegion(sales);
            StringBuilder sb = new StringBuilder("Задача 1. Продано товаров по регионам:\n\n");
            for (Map.Entry<String, Long> e : data.entrySet()) {
                sb.append(String.format(Locale.US, "• %s: %,d шт.\n", e.getKey(), e.getValue()));
            }
            return sb.toString();
        }

        if (text.equalsIgnoreCase("/top")) {
            Sale top = SalesAnalyzer.getTopEuropeAsiaOrder(sales);
            String sum = SalesAnalyzer.getTopEuropeAsiaSum(sales);
            return String.format(Locale.US,
                    "Задача 2 (Европа и Азия):\nПо записи Total Profit: %s (%s) — %,.2f\nПо сумме всех заказов: %s",
                    top.getCountry(), top.getRegion(), top.getTotalProfit(), sum);
        }

        if (text.equalsIgnoreCase("/africa")) {
            Sale top = SalesAnalyzer.getTopAfricaInRange(sales);
            return String.format(Locale.US,
                    "Задача 3 (420–440 тыс., Ближний Восток и Африка):\n%s (%s) — %,.2f (%s)",
                    top.getCountry(), top.getRegion(), top.getTotalProfit(), top.getItemType());
        }

        if (text.equalsIgnoreCase("/all")) {
            return makeReply("/regions") + "\n" + makeReply("/top") + "\n\n" + makeReply("/africa");
        }

        return "Неизвестная команда. Напиши /help";
    }

    public void stop() {
        pool.shutdown();
    }
}
