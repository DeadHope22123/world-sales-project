package ru.urfu.sales;

import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

public class BotMain {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        Path propsPath = Paths.get("bot.properties");
        if (Files.exists(propsPath)) {
            try (InputStream in = Files.newInputStream(propsPath)) {
                props.load(in);
            }
        }

        String token = props.getProperty("bot.token", System.getenv("TELEGRAM_BOT_TOKEN"));
        String username = props.getProperty("bot.username", "YourWorldSalesBot");

        if (token == null || token.trim().isEmpty()) {
            System.err.println("Укажите bot.token в файле bot.properties");
            return;
        }

        List<Sale> sales = CsvReader.read(Paths.get("data", "world_sales.csv"));
        Database db = new Database("sales.db");
        db.saveAll(sales);

        DefaultBotOptions options = new DefaultBotOptions();
        String proxyHost = props.getProperty("bot.proxy.host", "").trim();
        String proxyPort = props.getProperty("bot.proxy.port", "").trim();
        if (!proxyHost.isEmpty() && !proxyPort.isEmpty()) {
            options.setProxyHost(proxyHost);
            options.setProxyPort(Integer.parseInt(proxyPort));
            options.setProxyType(DefaultBotOptions.ProxyType.HTTP);
        }

        SalesBot bot = new SalesBot(options, username, token.trim(), sales);
        Runtime.getRuntime().addShutdownHook(new Thread(bot::stop));

        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(bot);
        System.out.println("Бот @" + username + " запущен (4 потока).");
    }
}
