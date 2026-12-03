package org.delcom.ifs25023springbootpintarkuis.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

/** Kerangka halaman akun (masuk, daftar, verifikasi): panel hijau di kiri, formulir di kanan. */
final class AuthShell {

    private AuthShell() {
    }

    /** @param topRight tautan di pojok kanan atas (mis. "Sudah punya akun? Masuk"); boleh null. */
    static Main page(Component form, Component topRight) {
        Div top = new Div();
        top.addClassName("auth-top");
        if (topRight != null) {
            top.add(topRight);
        }
        Div body = new Div(form);
        body.addClassName("auth-body");
        Div main = new Div(top, body);
        main.addClassName("auth-main");

        Main page = new Main(showcase(), main);
        page.addClassName("auth-page");
        return page;
    }

    private static Div showcase() {
        Div mark = new Div(VaadinIcon.BOOK.create());
        mark.addClassName("brand-mark");
        Div brand = new Div(mark, new Span("PintarKuis"));
        brand.addClassName("showcase-brand");

        Span eyebrow = new Span("RUANG UNTUK TUMBUH");
        eyebrow.addClassName("showcase-eyebrow");
        Div headline = new Div(new Span("Belajar hari ini."), new Div(), new Span("Lebih siap esok hari."));
        headline.addClassName("showcase-headline");
        Paragraph body = new Paragraph("Simpan materi, uji pemahaman, dan bagikan pengetahuan. Semua dalam satu ruang belajar.");
        body.addClassName("showcase-body");

        Div track = new Div();
        track.addClassName("track");
        track.add(new com.vaadin.flow.component.html.Div() {{
            getElement().setAttribute("style", "height:100%;width:75%;background:#257553;");
        }});
        Span percent = new Span("75%");
        Div progress = new Div(track, new Html75(percent));
        progress.addClassName("showcase-progress");
        Span cardEyebrow = new Span("BANK MATERI");
        cardEyebrow.addClassName("eyebrow");
        H3 cardTitle = new H3("Sedikit demi sedikit, jadi paham.");
        Span meta = new Span("Rangkuman Biologi  ·  Ekosistem");
        meta.addClassName("meta");
        Div materiCard = new Div(cardEyebrow, cardTitle, meta, progress);
        materiCard.addClassName("showcase-card");

        Span quizEyebrow = new Span("LATIHAN HARIAN");
        quizEyebrow.addClassName("eyebrow");
        H3 quizTitle = new H3("Satu langkah lebih mengerti.");
        Span quizMeta = new Span("5 soal singkat untuk menguatkan pemahamanmu.");
        quizMeta.addClassName("meta");
        Span go = new Span("Mulai belajar  →");
        go.getStyle().set("display", "block").set("margin-top", "0.8rem").set("font-weight", "600").set("font-size", "0.85rem");
        Div quizCard = new Div(quizEyebrow, quizTitle, quizMeta, go);
        quizCard.addClassName("showcase-card");
        quizCard.addClassName("lime");

        Div spacer = new Div();
        spacer.addClassName("showcase-spacer");
        Span tags = new Span("BELAJAR   /   MENYIMPAN   /   MENGAJAR");
        tags.addClassName("showcase-tags");
        Paragraph quote = new Paragraph("Rasa ingin tahu adalah awal yang baik.");
        quote.addClassName("showcase-quote");
        Paragraph copy = new Paragraph("© 2026 PintarKuis");
        copy.addClassName("showcase-copy");

        Div showcase = new Div(brand, eyebrow, headline, body, materiCard, quizCard, spacer, tags, quote, copy);
        showcase.addClassName("auth-showcase");
        return showcase;
    }

    /** Pembungkus kecil agar label persen berada di dalam baris progres. */
    private static final class Html75 extends Div {
        Html75(Span percent) {
            add(percent);
            getStyle().set("font-weight", "700").set("font-size", "0.75rem").set("color", "#257553");
        }
    }
}
