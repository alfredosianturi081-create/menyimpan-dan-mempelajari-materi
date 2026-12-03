package org.delcom.ifs25023springbootpintarkuis.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Pembangun komponen kecil yang dipakai berulang di banyak halaman (gaya ada di styles.css). */
final class Ui {

    private Ui() {
    }

    /** Judul halaman + kalimat pengantar. */
    static Div heading(String title, String hint) {
        H2 h = new H2(title);
        h.addClassName("page-heading");
        Div box = new Div(h);
        if (hint != null && !hint.isBlank()) {
            Paragraph p = new Paragraph(hint);
            p.addClassName("page-hint");
            box.add(p);
        }
        return box;
    }

    /** Baris judul di kiri dan aksi di kanan; membungkus di layar sempit. */
    static HorizontalLayout headerRow(Component left, Component... actions) {
        HorizontalLayout row = new HorizontalLayout(left);
        row.add(actions);
        row.setWidthFull();
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        row.setAlignItems(FlexComponent.Alignment.START);
        row.getStyle().set("flex-wrap", "wrap");
        return row;
    }

    static Span caption(String text) {
        Span s = new Span(text);
        s.addClassName("caption");
        return s;
    }

    static Span muted(String text) {
        Span s = new Span(text);
        s.addClassName("muted");
        return s;
    }

    static Paragraph mutedParagraph(String text) {
        Paragraph p = new Paragraph(text);
        p.addClassName("muted");
        p.getStyle().set("margin", "0");
        return p;
    }

    static Div statCard(String caption, String value, String note) {
        Span c = new Span(caption);
        c.addClassName("stat-caption");
        Span v = new Span(value);
        v.addClassName("stat-value");
        Span n = new Span(note);
        n.addClassName("stat-note");
        Div card = new Div(c, v, n);
        card.addClassName("stat-card");
        return card;
    }

    static Div kv(String key, String value, boolean accent) {
        Span k = new Span(key);
        Span v = new Span(value);
        Div row = new Div(k, v);
        row.addClassName("kv");
        v.getStyle().set("font-weight", "600");
        if (accent) {
            v.addClassName("accent");
            v.getStyle().set("color", "var(--pk-brand)");
        }
        return row;
    }

    static Div sideCard(Component... content) {
        Div card = new Div(content);
        card.addClassName("side-card");
        return card;
    }

    /** Dua kolom: isi utama di kiri, kartu samping di kanan. */
    static Div cols(Component main, Component side) {
        Div grid = new Div(main, side);
        grid.addClassName("cols");
        return grid;
    }

    static Div banner(String text) {
        Div d = new Div(new Span("✓  " + text));
        d.addClassName("banner-ok");
        return d;
    }

    /** Tombol bergaya tautan ("← Kembali") untuk navigasi balik. */
    static Button backLink(String text, Runnable action) {
        Button button = new Button(text, e -> action.run());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        button.addClassName("back-link");
        button.getStyle().set("align-self", "flex-start").set("padding", "0");
        return button;
    }
}
