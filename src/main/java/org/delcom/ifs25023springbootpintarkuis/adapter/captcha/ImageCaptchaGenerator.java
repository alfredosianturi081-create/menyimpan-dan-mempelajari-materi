package org.delcom.ifs25023springbootpintarkuis.adapter.captcha;

import org.delcom.ifs25023springbootpintarkuis.domain.captcha.ICaptchaGenerator;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * CAPTCHA gambar buatan sendiri (tanpa layanan luar): lima karakter acak yang diputar dan digeser,
 * dengan garis dan bintik pengacau. Karakter yang mudah tertukar (0/O, 1/I/L) tidak dipakai.
 */
public class ImageCaptchaGenerator implements ICaptchaGenerator {

    public static final int LENGTH = 5;
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int WIDTH = 220;
    private static final int HEIGHT = 72;
    private static final Color[] INK = {
            new Color(0x17, 0x3F, 0x35), new Color(0x25, 0x75, 0x53), new Color(0x1F, 0x4E, 0x79),
            new Color(0x7A, 0x3E, 0x1D), new Color(0x4A, 0x2C, 0x6B)};

    private final SecureRandom random = new SecureRandom();

    @Override
    public Captcha generate() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            text.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return new Captcha(text.toString(), render(text.toString()));
    }

    private byte[] render(String text) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(0xF2, 0xF6, 0xED), WIDTH, HEIGHT, new Color(0xE1, 0xE9, 0xE2)));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            for (int i = 0; i < 70; i++) {                       // bintik
                g.setColor(randomInk(90));
                g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2 + random.nextInt(3), 2 + random.nextInt(3));
            }
            int slot = (WIDTH - 24) / text.length();
            for (int i = 0; i < text.length(); i++) {            // huruf diputar dan digeser
                Font font = new Font(Font.SANS_SERIF, Font.BOLD, 36 + random.nextInt(9));
                g.setFont(font);
                g.setColor(INK[random.nextInt(INK.length)]);
                AffineTransform saved = g.getTransform();
                int x = 14 + i * slot + random.nextInt(6);
                int y = 44 + random.nextInt(14);
                g.rotate((random.nextDouble() - 0.5) * 0.7, x + 12, y - 12);
                g.drawString(String.valueOf(text.charAt(i)), x, y);
                g.setTransform(saved);
            }
            g.setStroke(new BasicStroke(1.6f));
            for (int i = 0; i < 5; i++) {                        // garis pengacau
                g.setColor(randomInk(150));
                g.drawLine(random.nextInt(WIDTH / 3), random.nextInt(HEIGHT),
                        WIDTH * 2 / 3 + random.nextInt(WIDTH / 3), random.nextInt(HEIGHT));
            }
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuat gambar CAPTCHA", e);
        }
    }

    private Color randomInk(int alpha) {
        Color base = INK[random.nextInt(INK.length)];
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
    }
}
