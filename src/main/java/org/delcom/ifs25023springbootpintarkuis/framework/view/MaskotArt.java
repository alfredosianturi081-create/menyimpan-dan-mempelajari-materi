package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Maskot;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

/**
 * Gambar teman belajar. Setiap karakter adalah SVG mandiri (animasi CSS ada di dalam SVG-nya) yang dipasang
 * sebagai gambar data-URI, sehingga tampil sama di tema terang maupun gelap dan tidak butuh berkas luar.
 * Ekspresi dan gerakan mengikuti {@link Suasana}; animasi dapat dimatikan dan otomatis berhenti bila
 * browser meminta "kurangi gerakan".
 */
public final class MaskotArt {

    private static final String INK = "#173F35";
    private static final String[] CONFETTI = {"#F6A04D", "#4FA66A", "#E8777F", "#5B9BD5", "#F2C94C", "#9B6BD6"};

    private MaskotArt() {
    }

    /** Teman belajar sesuai pengaturan pengguna; kosong dan tersembunyi bila memilih "Tanpa teman". */
    public static Div companion(Pengaturan settings, Suasana suasana, int size) {
        Div box = new Div();
        box.addClassName("companion");
        if (settings.maskot() == Maskot.TANPA) {
            box.setVisible(false);
            return box;
        }
        box.add(image(settings.maskot(), suasana, settings.animasi(), size));
        return box;
    }

    public static Image image(Maskot maskot, Suasana suasana, boolean animasi, int size) {
        String uri = "data:image/svg+xml;base64,"
                + Base64.getEncoder().encodeToString(svg(maskot, suasana, animasi).getBytes(StandardCharsets.UTF_8));
        Image image = new Image(uri, maskot.label() + ", teman belajarmu");
        image.addClassName("maskot");
        image.setWidth(size + "px");
        image.setHeight("auto");
        return image;
    }

    /** SVG lengkap (tanpa animasi bila {@code animasi} false). */
    public static String svg(Maskot maskot, Suasana suasana, boolean animasi) {
        Maskot m = maskot == Maskot.TANPA ? Maskot.KUCING : maskot;
        StringBuilder s = new StringBuilder();
        s.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 200 200\" class=\"m-")
                .append(suasana.name().toLowerCase(Locale.ROOT)).append("\">");
        if (animasi) {
            s.append("<style>").append(CSS).append("</style>");
        }
        s.append("<ellipse cx=\"100\" cy=\"188\" rx=\"46\" ry=\"7\" fill=\"#000\" opacity=\".12\"/>");
        if (animasi) {
            extrasBehind(s, suasana);   // konfeti hanya berarti bila bergerak jatuh
        }
        s.append("<g class=\"mk-body\">");
        switch (m) {
            case BURUNG_HANTU -> owl(s, suasana);
            case ROBOT -> robot(s, suasana);
            case TUNAS -> sprout(s, suasana);
            default -> cat(s, suasana);
        }
        s.append("</g>");
        extrasFront(s, suasana);
        return s.append("</svg>").toString();
    }

    // ------------------------------------------------------------------ karakter

    private static void cat(StringBuilder s, Suasana mood) {
        s.append("<path class=\"mk-tail\" d=\"M146 152 C186 152 192 112 170 100\" stroke=\"#F6A04D\" stroke-width=\"13\" fill=\"none\" stroke-linecap=\"round\"/>");
        s.append("<ellipse cx=\"100\" cy=\"140\" rx=\"46\" ry=\"42\" fill=\"#F6A04D\"/>");
        s.append("<ellipse cx=\"100\" cy=\"148\" rx=\"28\" ry=\"27\" fill=\"#FDE6CB\"/>");
        s.append("<ellipse cx=\"80\" cy=\"178\" rx=\"15\" ry=\"8\" fill=\"#EE9438\"/><ellipse cx=\"120\" cy=\"178\" rx=\"15\" ry=\"8\" fill=\"#EE9438\"/>");
        arm(s, 56, 136, 10, 22, "#F6A04D", true);
        arm(s, 144, 136, 10, 22, "#F6A04D", false);
        s.append("<polygon points=\"60,66 64,26 96,48\" fill=\"#F6A04D\"/><polygon points=\"140,66 136,26 104,48\" fill=\"#F6A04D\"/>");
        s.append("<polygon points=\"69,57 70,38 86,49\" fill=\"#F4B6A8\"/><polygon points=\"131,57 130,38 114,49\" fill=\"#F4B6A8\"/>");
        s.append("<circle cx=\"100\" cy=\"86\" r=\"43\" fill=\"#F6A04D\"/>");
        s.append("<path d=\"M92 46 L94 56 M100 44 L100 55 M108 46 L106 56\" stroke=\"#E07F1E\" stroke-width=\"3\" stroke-linecap=\"round\"/>");
        s.append("<ellipse cx=\"72\" cy=\"98\" rx=\"8\" ry=\"5\" fill=\"#F28C8C\" opacity=\".55\"/><ellipse cx=\"128\" cy=\"98\" rx=\"8\" ry=\"5\" fill=\"#F28C8C\" opacity=\".55\"/>");
        s.append("<path d=\"M96 97 L104 97 L100 102 Z\" fill=\"#E8777F\"/>");
        s.append("<path d=\"M70 100 L50 96 M70 105 L50 107 M130 100 L150 96 M130 105 L150 107\" stroke=\"#8A5A2B\" stroke-width=\"1.8\" stroke-linecap=\"round\"/>");
        eyes(s, mood, 84, 84, 116, 84, INK);
        mouth(s, mood, 100, 106, INK);
    }

    private static void owl(StringBuilder s, Suasana mood) {
        s.append("<ellipse cx=\"100\" cy=\"122\" rx=\"52\" ry=\"60\" fill=\"#8A6A4B\"/>");
        s.append("<ellipse cx=\"100\" cy=\"138\" rx=\"34\" ry=\"38\" fill=\"#E8D6B7\"/>");
        s.append("<path d=\"M84 132 q6 6 12 0 M104 132 q6 6 12 0 M94 148 q6 6 12 0\" stroke=\"#C9B48F\" stroke-width=\"2.4\" fill=\"none\" stroke-linecap=\"round\"/>");
        s.append("<ellipse cx=\"84\" cy=\"184\" rx=\"12\" ry=\"5\" fill=\"#F2B134\"/><ellipse cx=\"116\" cy=\"184\" rx=\"12\" ry=\"5\" fill=\"#F2B134\"/>");
        arm(s, 50, 126, 14, 34, "#6F5238", true);
        arm(s, 150, 126, 14, 34, "#6F5238", false);
        s.append("<polygon points=\"58,72 54,32 88,56\" fill=\"#6F5238\"/><polygon points=\"142,72 146,32 112,56\" fill=\"#6F5238\"/>");
        s.append("<circle cx=\"100\" cy=\"88\" r=\"42\" fill=\"#A58463\"/>");
        s.append("<circle cx=\"80\" cy=\"88\" r=\"18\" fill=\"#fff\" stroke=\"#6F5238\" stroke-width=\"3\"/><circle cx=\"120\" cy=\"88\" r=\"18\" fill=\"#fff\" stroke=\"#6F5238\" stroke-width=\"3\"/>");
        eyes(s, mood, 80, 88, 120, 88, INK);
        s.append("<polygon points=\"93,100 107,100 100,115\" fill=\"#F2B134\"/>");
    }

    private static void robot(StringBuilder s, Suasana mood) {
        String glow = "#7DF3A8";
        s.append("<line x1=\"100\" y1=\"34\" x2=\"100\" y2=\"54\" stroke=\"#6B7F8E\" stroke-width=\"4\" stroke-linecap=\"round\"/>");
        s.append("<circle class=\"mk-pulse\" cx=\"100\" cy=\"30\" r=\"7\" fill=\"#EF6C57\"/>");
        s.append("<rect x=\"76\" y=\"176\" width=\"18\" height=\"12\" rx=\"5\" fill=\"#6B7F8E\"/><rect x=\"106\" y=\"176\" width=\"18\" height=\"12\" rx=\"5\" fill=\"#6B7F8E\"/>");
        s.append("<rect x=\"68\" y=\"122\" width=\"64\" height=\"56\" rx=\"13\" fill=\"#8FA9BC\" stroke=\"#6B7F8E\" stroke-width=\"3\"/>");
        s.append("<rect x=\"84\" y=\"134\" width=\"32\" height=\"26\" rx=\"7\" fill=\"#1B2A33\"/><circle class=\"mk-pulse\" cx=\"100\" cy=\"147\" r=\"7\" fill=\"").append(glow).append("\"/>");
        arm(s, 54, 128, 8, 28, "#A9C0D1", true);
        arm(s, 146, 128, 8, 28, "#A9C0D1", false);
        s.append("<rect x=\"50\" y=\"76\" width=\"9\" height=\"22\" rx=\"4\" fill=\"#6B7F8E\"/><rect x=\"141\" y=\"76\" width=\"9\" height=\"22\" rx=\"4\" fill=\"#6B7F8E\"/>");
        s.append("<rect x=\"58\" y=\"52\" width=\"84\" height=\"68\" rx=\"17\" fill=\"#A9C0D1\" stroke=\"#6B7F8E\" stroke-width=\"3\"/>");
        s.append("<rect x=\"68\" y=\"62\" width=\"64\" height=\"48\" rx=\"10\" fill=\"#1B2A33\"/>");
        eyes(s, mood, 86, 80, 114, 80, glow);
        mouth(s, mood, 100, 96, glow);
    }

    private static void sprout(StringBuilder s, Suasana mood) {
        s.append("<path d=\"M68 150 L132 150 L124 186 L76 186 Z\" fill=\"#C0733C\"/>");
        s.append("<rect x=\"62\" y=\"142\" width=\"76\" height=\"13\" rx=\"6\" fill=\"#D4854A\"/>");
        s.append("<circle cx=\"100\" cy=\"108\" r=\"40\" fill=\"#8ACB88\"/>");
        arm(s, 60, 114, 9, 17, "#6DB874", true);
        arm(s, 140, 114, 9, 17, "#6DB874", false);
        s.append("<g class=\"mk-leaf\"><path d=\"M100 72 C80 38 48 44 46 60 C60 82 90 82 100 72 Z\" fill=\"#4FA66A\"/>");
        s.append("<path d=\"M100 72 C120 36 154 42 156 58 C142 80 112 82 100 72 Z\" fill=\"#3F9A5B\"/>");
        s.append("<path d=\"M100 74 L100 62\" stroke=\"#2F7D46\" stroke-width=\"4\" stroke-linecap=\"round\"/></g>");
        s.append("<ellipse cx=\"74\" cy=\"118\" rx=\"7\" ry=\"4.5\" fill=\"#F28C8C\" opacity=\".5\"/><ellipse cx=\"126\" cy=\"118\" rx=\"7\" ry=\"4.5\" fill=\"#F28C8C\" opacity=\".5\"/>");
        eyes(s, mood, 86, 106, 114, 106, INK);
        mouth(s, mood, 100, 122, INK);
    }

    private static void arm(StringBuilder s, int cx, int cy, int rx, int ry, String fill, boolean left) {
        s.append("<ellipse class=\"").append(left ? "mk-arm-l" : "mk-arm-r").append("\" cx=\"").append(cx).append("\" cy=\"")
                .append(cy).append("\" rx=\"").append(rx).append("\" ry=\"").append(ry).append("\" fill=\"").append(fill).append("\"/>");
    }

    // ------------------------------------------------------------------ wajah

    private static void eyes(StringBuilder s, Suasana mood, int lx, int ly, int rx, int ry, String ink) {
        s.append("<g class=\"mk-eyes\">");
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? lx : rx;
            int y = side == 0 ? ly : ry;
            switch (mood) {
                case SELEBRASI -> s.append("<path d=\"M").append(x - 7).append(' ').append(y + 3).append(" Q").append(x).append(' ')
                        .append(y - 9).append(' ').append(x + 7).append(' ').append(y + 3).append("\" stroke=\"").append(ink)
                        .append("\" stroke-width=\"3.4\" fill=\"none\" stroke-linecap=\"round\"/>");
                case BERPIKIR -> s.append("<circle cx=\"").append(x + 2).append("\" cy=\"").append(y - 2).append("\" r=\"5\" fill=\"").append(ink).append("\"/>");
                case GIGIH -> {
                    s.append(dot(x, y, ink));
                    int dy = side == 0 ? 1 : -1;   // alis menukik ke tengah: wajah bertekad
                    s.append("<path d=\"M").append(x - 8 * dy).append(' ').append(y - 12).append(" L").append(x + 7 * dy).append(' ')
                            .append(y - 8).append("\" stroke=\"").append(ink).append("\" stroke-width=\"3\" stroke-linecap=\"round\"/>");
                }
                case SEMANGAT -> {
                    s.append(dot(x, y, ink));
                    s.append("<path d=\"M").append(x - 7).append(' ').append(y - 10).append(" Q").append(x).append(' ').append(y - 15)
                            .append(' ').append(x + 7).append(' ').append(y - 10).append("\" stroke=\"").append(ink)
                            .append("\" stroke-width=\"2.6\" fill=\"none\" stroke-linecap=\"round\"/>");
                }
                default -> s.append(dot(x, y, ink));
            }
        }
        s.append("</g>");
    }

    private static String dot(int x, int y, String ink) {
        return "<circle cx=\"" + x + "\" cy=\"" + y + "\" r=\"5.5\" fill=\"" + ink + "\"/><circle cx=\"" + (x + 2) + "\" cy=\""
                + (y - 2) + "\" r=\"1.8\" fill=\"#fff\"/>";
    }

    private static void mouth(StringBuilder s, Suasana mood, int x, int y, String ink) {
        switch (mood) {
            case SELEBRASI -> s.append("<path d=\"M").append(x - 13).append(' ').append(y - 3).append(" Q").append(x).append(' ')
                    .append(y + 21).append(' ').append(x + 13).append(' ').append(y - 3).append(" Z\" fill=\"#8E2A3A\"/><ellipse cx=\"")
                    .append(x).append("\" cy=\"").append(y + 9).append("\" rx=\"6\" ry=\"3.5\" fill=\"#F28C8C\"/>");
            case SENANG -> s.append(curve(x - 11, y, x, y + 12, x + 11, y, ink, 3.2));
            case SEMANGAT -> s.append(curve(x - 8, y + 1, x, y + 9, x + 8, y + 1, ink, 3));
            case GIGIH -> s.append(curve(x - 8, y + 3, x, y + 5, x + 8, y, ink, 3));
            case BERPIKIR -> s.append("<ellipse cx=\"").append(x).append("\" cy=\"").append(y + 3).append("\" rx=\"4\" ry=\"5\" fill=\"").append(ink).append("\"/>");
            default -> s.append(curve(x - 10, y, x, y + 10, x + 10, y, ink, 3));
        }
    }

    private static String curve(int x1, int y1, int cx, int cy, int x2, int y2, String ink, double width) {
        return "<path d=\"M" + x1 + ' ' + y1 + " Q" + cx + ' ' + cy + ' ' + x2 + ' ' + y2 + "\" stroke=\"" + ink + "\" stroke-width=\"" + width
                + "\" fill=\"none\" stroke-linecap=\"round\"/>";
    }

    // ------------------------------------------------------------------ hiasan

    private static void extrasBehind(StringBuilder s, Suasana mood) {
        if (mood == Suasana.SELEBRASI) {
            s.append("<g class=\"mk-confetti\">");
            for (int i = 0; i < 12; i++) {
                int x = 14 + i * 15 + (i % 3) * 3;
                String color = CONFETTI[i % CONFETTI.length];
                if (i % 2 == 0) {
                    s.append("<rect style=\"animation-delay:").append(String.format(Locale.ROOT, "%.2f", i * 0.17))
                            .append("s\" x=\"").append(x).append("\" y=\"8\" width=\"7\" height=\"11\" rx=\"1.5\" fill=\"").append(color).append("\"/>");
                } else {
                    s.append("<circle style=\"animation-delay:").append(String.format(Locale.ROOT, "%.2f", i * 0.17))
                            .append("s\" cx=\"").append(x).append("\" cy=\"12\" r=\"4.5\" fill=\"").append(color).append("\"/>");
                }
            }
            s.append("</g>");
        }
    }

    private static void extrasFront(StringBuilder s, Suasana mood) {
        switch (mood) {
            case SELEBRASI -> {
                sparkle(s, 30, 70, 11, 0);
                sparkle(s, 172, 62, 13, 1);
                sparkle(s, 160, 128, 8, 2);
            }
            case SENANG -> {
                sparkle(s, 32, 62, 10, 0);
                sparkle(s, 170, 78, 12, 1);
            }
            case SEMANGAT, GIGIH -> {
                heart(s, 40, 70, 0);
                heart(s, 160, 56, 1);
                heart(s, 172, 100, 2);
            }
            case BERPIKIR -> {
                s.append("<circle class=\"mk-dot\" cx=\"146\" cy=\"58\" r=\"4\" fill=\"#B0C1B5\"/><circle class=\"mk-dot\" cx=\"156\" cy=\"44\" r=\"6\" fill=\"#B0C1B5\"/>");
                s.append("<ellipse cx=\"172\" cy=\"22\" rx=\"22\" ry=\"15\" fill=\"#fff\" stroke=\"#B0C1B5\" stroke-width=\"2\"/>");
                s.append("<circle class=\"mk-dot d1\" cx=\"162\" cy=\"22\" r=\"3\" fill=\"#64766C\"/><circle class=\"mk-dot d2\" cx=\"172\" cy=\"22\" r=\"3\" fill=\"#64766C\"/><circle class=\"mk-dot d3\" cx=\"182\" cy=\"22\" r=\"3\" fill=\"#64766C\"/>");
            }
            default -> { }
        }
    }

    private static void sparkle(StringBuilder s, int x, int y, int r, int n) {
        s.append("<path class=\"mk-spark\" style=\"animation-delay:").append(n * 0.5).append("s\" d=\"M").append(x).append(' ').append(y - r)
                .append(" L").append(x + r / 3).append(' ').append(y - r / 3).append(" L").append(x + r).append(' ').append(y)
                .append(" L").append(x + r / 3).append(' ').append(y + r / 3).append(" L").append(x).append(' ').append(y + r)
                .append(" L").append(x - r / 3).append(' ').append(y + r / 3).append(" L").append(x - r).append(' ').append(y)
                .append(" L").append(x - r / 3).append(' ').append(y - r / 3).append(" Z\" fill=\"#F2C94C\"/>");
    }

    private static void heart(StringBuilder s, int x, int y, int n) {
        s.append("<path class=\"mk-heart\" style=\"animation-delay:").append(n * 0.7).append("s\" d=\"M").append(x).append(' ').append(y + 6)
                .append(" C").append(x - 14).append(' ').append(y - 4).append(' ').append(x - 6).append(' ').append(y - 14).append(' ')
                .append(x).append(' ').append(y - 5).append(" C").append(x + 6).append(' ').append(y - 14).append(' ').append(x + 14)
                .append(' ').append(y - 4).append(' ').append(x).append(' ').append(y + 6).append(" Z\" fill=\"#E8777F\"/>");
    }

    // ------------------------------------------------------------------ animasi (di dalam SVG)

    private static final String CSS = """
            .mk-body,.mk-leaf,.mk-tail,.mk-eyes,.mk-arm-l,.mk-arm-r,.mk-spark,.mk-heart,.mk-pulse,.mk-dot,.mk-confetti *{transform-box:fill-box}
            .mk-body{transform-origin:50% 100%}
            .m-selebrasi .mk-body{animation:jump .72s ease-in-out infinite}
            .m-senang .mk-body{animation:bob 2.2s ease-in-out infinite}
            .m-semangat .mk-body{animation:sway 1.8s ease-in-out infinite}
            .m-gigih .mk-body{animation:bob 2.6s ease-in-out infinite}
            .m-berpikir .mk-body{animation:sway 3s ease-in-out infinite}
            .mk-arm-l,.mk-arm-r{transform-origin:50% 8%}
            .m-selebrasi .mk-arm-l{animation:cheerl .36s ease-in-out infinite alternate}
            .m-selebrasi .mk-arm-r{animation:cheerr .36s ease-in-out infinite alternate}
            .m-senang .mk-arm-r,.m-semangat .mk-arm-r{animation:cheerr .6s ease-in-out infinite alternate}
            .m-gigih .mk-arm-l,.m-gigih .mk-arm-r{animation:cheerr 1.2s ease-in-out infinite alternate}
            .mk-eyes{transform-origin:50% 50%;animation:blink 4.2s infinite}
            .mk-tail{transform-origin:10% 90%;animation:wag 1.4s ease-in-out infinite alternate}
            .mk-leaf{transform-origin:50% 100%;animation:sway 2.4s ease-in-out infinite}
            .mk-pulse{transform-origin:50% 50%;animation:pulse 1.4s ease-in-out infinite}
            .mk-confetti *{transform-origin:50% 50%;animation:fall 2.2s linear infinite}
            .mk-spark{transform-origin:50% 50%;animation:twinkle 1.6s ease-in-out infinite}
            .mk-heart{transform-origin:50% 50%;animation:rise 2.4s ease-in infinite}
            .mk-dot{animation:dots 1.4s infinite}.d2{animation-delay:.25s}.d3{animation-delay:.5s}
            @keyframes jump{0%,100%{transform:translateY(0) scaleY(1)}35%{transform:translateY(-15px) scaleY(1.03)}55%{transform:translateY(-15px)}90%{transform:translateY(0) scaleY(.95)}}
            @keyframes bob{0%,100%{transform:translateY(0)}50%{transform:translateY(-5px)}}
            @keyframes sway{0%,100%{transform:rotate(-3deg)}50%{transform:rotate(3deg)}}
            @keyframes cheerl{from{transform:rotate(0)}to{transform:rotate(38deg)}}
            @keyframes cheerr{from{transform:rotate(0)}to{transform:rotate(-38deg)}}
            @keyframes blink{0%,91%,100%{transform:scaleY(1)}95%{transform:scaleY(.1)}}
            @keyframes wag{from{transform:rotate(-10deg)}to{transform:rotate(12deg)}}
            @keyframes pulse{0%,100%{transform:scale(1);opacity:1}50%{transform:scale(1.25);opacity:.7}}
            @keyframes fall{0%{transform:translateY(-6px) rotate(0);opacity:1}85%{opacity:1}100%{transform:translateY(190px) rotate(420deg);opacity:0}}
            @keyframes twinkle{0%,100%{transform:scale(.5);opacity:.3}50%{transform:scale(1.1);opacity:1}}
            @keyframes rise{0%{transform:translateY(8px) scale(.6);opacity:0}25%{opacity:1}100%{transform:translateY(-28px) scale(1);opacity:0}}
            @keyframes dots{0%,100%{opacity:.25}50%{opacity:1}}
            @media (prefers-reduced-motion:reduce){*{animation:none!important}}
            """;
}
