package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RiwayatItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Ringkasan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.TopikLemah;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.List;
import java.util.Map;

/** Dashboard (desain 01 dan 37): ringkasan belajar, bank materi terbaru, ajakan membuat kuis. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard")
public class DashboardView extends PageView {

    private final RiwayatUseCase riwayatUseCase;
    private final MateriUseCase materiUseCase;
    private final PintarKuisPresenter presenter;
    private final PengaturanUseCase pengaturanUseCase;

    public DashboardView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase,
                         MateriUseCase materiUseCase, PintarKuisPresenter presenter,
                         PengaturanUseCase pengaturanUseCase) {
        super(userRepository);
        this.riwayatUseCase = riwayatUseCase;
        this.materiUseCase = materiUseCase;
        this.presenter = presenter;
        this.pengaturanUseCase = pengaturanUseCase;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        Ringkasan r = riwayatUseCase.summary(user.getId());
        List<MateriItem> materi = materiUseCase.list(user.getId(), "", false);

        Button add = new Button("+ Tambah materi", e -> UI.getCurrent().navigate(MateriAddView.class));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div actions = new Div(MaskotArt.companion(pengaturanUseCase.get(user.getId()), Suasana.SENANG, 96), add);
        actions.getStyle().set("display", "flex").set("align-items", "center").set("gap", "1rem");
        add(Ui.headerRow(Ui.heading("Belajar sedikit, paham lebih banyak.",
                "Selamat datang, " + user.getFullName().split("\\s+")[0] + ". Mau menguasai topik apa hari ini?"), actions));

        Div stats = new Div(
                Ui.statCard("Total materi", String.valueOf(materi.size()), "Tersimpan di bank materi"),
                Ui.statCard("Kuis dikerjakan", String.valueOf(r.percobaan()), r.minggu() + " kuis minggu ini"),
                Ui.statCard("Rata-rata skor", r.percobaan() == 0 ? "–" : String.valueOf(r.rata()),
                        presenter.trendNote(r.percobaan(), r.peningkatan())),
                Ui.statCard("Target mingguan", r.minggu() + " / " + r.target(), presenter.weeklyNote(r.minggu(), r.target())));
        stats.addClassName("stat-grid");
        stats.getChildren().reduce((a, b) -> b).ifPresent(last -> last.getElement().getClassList().add("accent"));
        add(stats);

        Div left = new Div(bankCard(materi), new Div(lastQuizCard(r.terakhir()), weakCard(r.topik())));
        left.getChildren().skip(1).findFirst().ifPresent(c -> c.getElement().getClassList().add("cols-even"));
        left.addClassName("stack");
        Div grid = new Div(left, promoCard(materi));
        grid.addClassName("dash-grid");
        add(grid);

        Paragraph note = new Paragraph("Tetap bisa menyimpan materi, membuat soal manual, dan berlatih saat AI tidak tersedia.");
        note.addClassName("note-banner");
        add(note);
    }

    private PageCard bankCard(List<MateriItem> materi) {
        H3 title = new H3("Bank materi");
        Button all = new Button("Lihat semua →", e -> UI.getCurrent().navigate(MateriListView.class));
        all.addClassName("ghost");
        Div head = new Div(title, all);
        head.addClassName("card-head");
        PageCard card = new PageCard(head, Ui.mutedParagraph("Nomor tetap dan tanggal simpan memudahkanmu menemukannya lagi."));
        if (materi.isEmpty()) {
            Span empty = new Span("Belum ada materi. Mulai dengan menambah materi pertamamu.");
            empty.addClassName("empty-state");
            card.add(empty);
        }
        for (MateriItem item : materi.stream().limit(3).toList()) {
            Span number = new Span(presenter.materiNumber(item.materi().id()));
            number.addClassName("num");
            Span name = new Span(item.materi().title());
            name.getStyle().set("font-weight", "600");
            Span date = new Span("Disimpan " + presenter.formatDate(item.materi().savedDate()));
            date.addClassName("muted");
            Div grow = new Div(name, date);
            grow.addClassName("grow");
            Div row = new Div(number, grow, new Span("→"));
            row.addClassName("row-link");
            row.addClickListener(e -> UI.getCurrent().navigate(MateriDetailView.class, item.materi().id()));
            card.add(row);
        }
        return card;
    }

    private PageCard promoCard(List<MateriItem> materi) {
        H2 title = new H2("Kuis yang pas untuk belajarmu.");
        title.getStyle().set("margin", "0.6rem 0 0.4rem").set("font-size", "1.6rem").set("line-height", "1.25");
        PageCard card = new PageCard(Ui.caption("DARI MATERI JADI LATIHAN"), title,
                Ui.mutedParagraph("Pilih materi tersimpan, atur latihan, lalu tinjau soal sebelum mulai."));
        if (materi.isEmpty()) {
            card.add(Ui.mutedParagraph("Simpan materi dulu untuk mulai berlatih."));
        } else {
            Select<MateriItem> pick = new Select<>();
            pick.addClassName("promo-select");
            pick.setItems(materi);
            pick.setItemLabelGenerator(i -> presenter.materiNumber(i.materi().id()) + " · " + i.materi().title());
            pick.setValue(materi.get(0));
            pick.setWidthFull();
            pick.setLabel("Materi tersimpan");
            Button ai = new Button("Buat kuis dengan AI", e -> UI.getCurrent().navigate(KuisAiView.class,
                    QueryParameters.of("materi", String.valueOf(pick.getValue().materi().id()))));
            ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            ai.setWidthFull();
            Button manual = new Button("Buat soal manual", e -> UI.getCurrent().navigate(KuisEditorView.class,
                    QueryParameters.of("materi", String.valueOf(pick.getValue().materi().id()))));
            manual.addClassName("ghost");
            manual.setWidthFull();
            card.add(pick, ai, manual);
        }
        card.add(Ui.mutedParagraph("AI bisa keliru. Soal selalu divalidasi dan ditinjau sebelum digunakan."));
        card.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.8rem");
        return card;
    }

    private PageCard lastQuizCard(RiwayatItem last) {
        H3 title = new H3("Kuis terakhir");
        PageCard card = new PageCard(title);
        if (last == null) {
            card.add(Ui.mutedParagraph("Belum ada kuis yang dikerjakan."));
            return card;
        }
        Span score = new Span(String.valueOf(last.percobaan().skor()));
        score.addClassName("big-score");
        Span name = new Span(last.kuisTitle());
        name.getStyle().set("font-weight", "600");
        Span detail = new Span(last.percobaan().benar() + " dari " + last.percobaan().total() + " benar · "
                + presenter.relativeDate(last.percobaan().createdAt()));
        detail.addClassName("muted");
        Div info = new Div(name, new Div(), detail);
        Div row = new Div(score, info);
        row.addClassName("last-quiz");
        Button history = new Button("Lihat riwayat & pembahasan",
                e -> UI.getCurrent().navigate(RiwayatDetailView.class, last.percobaan().id()));
        history.addClassName("ghost");
        history.setWidthFull();
        history.getStyle().set("margin-top", "1rem");
        card.add(row, history);
        return card;
    }

    private PageCard weakCard(List<TopikLemah> topics) {
        PageCard card = new PageCard(new H3("Perlu sedikit latihan"));
        if (topics.isEmpty()) {
            card.add(Ui.mutedParagraph("Belum ada topik yang perlu diperkuat. Topik muncul dari soal yang berlabel topik."));
        }
        for (TopikLemah t : topics) {
            Div row = new Div(new Span(t.topik()), new Span(t.persen() + "%"));
            row.addClassName("weak-row");
            Div fill = new Div();
            fill.getElement().setAttribute("style", "width:" + t.persen() + "%;background:"
                    + (t.persen() < 60 ? "var(--pk-amber)" : "var(--pk-green-bar)") + ";height:100%");
            Div bar = new Div(fill);
            bar.addClassName("weak-bar");
            card.add(row, bar);
        }
        card.addClassName("clickable");
        card.addClickListener(e -> UI.getCurrent().navigate(ProgresView.class));
        return card;
    }
}
