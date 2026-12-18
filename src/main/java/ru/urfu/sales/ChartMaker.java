package ru.urfu.sales;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public class ChartMaker {
    private static final Color[] COLORS = {
            new Color(52, 120, 200),
            new Color(67, 160, 71),
            new Color(239, 108, 0),
            new Color(142, 36, 170),
            new Color(0, 151, 167),
            new Color(216, 67, 21),
            new Color(92, 107, 192)
    };

    public static BufferedImage drawChart(Map<String, Long> data) {
        int width = 1000;
        int height = 520;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        String title = "Продано товаров по регионам (Units Sold)";
        FontMetrics titleFm = g.getFontMetrics();
        g.drawString(title, (width - titleFm.stringWidth(title)) / 2, 36);

        long max = 1;
        for (long v : data.values()) {
            if (v > max) {
                max = v;
            }
        }

        int left = 265;
        int top = 65;
        int chartW = 620;
        int chartH = 410;

        g.setColor(Color.GRAY);
        g.drawLine(left, top, left, top + chartH);
        g.drawLine(left, top + chartH, left + chartW, top + chartH);

        int rowH = chartH / Math.max(1, data.size());
        int barH = (int) (rowH * 0.6);
        int i = 0;

        for (Map.Entry<String, Long> e : data.entrySet()) {
            int y = top + i * rowH + (rowH - barH) / 2;
            int barW = (int) ((double) e.getValue() / max * chartW);

            g.setColor(COLORS[i % COLORS.length]);
            g.fillRect(left, y, barW, barH);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            FontMetrics fm = g.getFontMetrics();
            int textY = y + barH / 2 + 5;
            g.drawString(e.getKey(), left - fm.stringWidth(e.getKey()) - 10, textY);

            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString(String.format(Locale.US, "%,d", e.getValue()), left + barW + 8, textY);
            i++;
        }

        g.dispose();
        return img;
    }

    public static void savePng(Map<String, Long> data, Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        ImageIO.write(drawChart(data), "png", path.toFile());
    }

    public static byte[] toPngBytes(Map<String, Long> data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(drawChart(data), "png", out);
        return out.toByteArray();
    }
}
