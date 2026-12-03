package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Ringkasan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Tema;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.TopikLemah;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.TrenTitik;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/** Progres belajar (desain 12): rata-rata, target mingguan, tren skor, dan topik yang perlu diperkuat. */
@Route(value = "progres", layout = MainLayout.class)
@PageTitle("Progres belajar")
public class ProgresView extends PageView {

    private static final int W = 560;
    private static final int H = 220;
    private static final int LEFT = 36;
    private static final int TOP = 16;

    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private final PengaturanUseCase pengaturanUseCase;

    public ProgresView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase, PintarKuisPresenter presenter,
                       PengaturanUseCase pengaturanUseCase) {
        super(userRepository);
        this.riwayatUseCase = riwayatUseCase;
        this.presenter = presenter;
        this.pengaturanUseCase = pengaturanUseCase;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        Ringkasan r = riwayatUseCase.summary(user.getId());
        int percent = r.target() == 0 ? 0 : Math.min(100, Math.round(100f * r.minggu() / r.target()));
        int left = r.target() - r.minggu();

        add(Ui.heading("Setiap latihan punya kemajuan.", "Kenali pola belajarmu dan prioritaskan topik yang masih perlu diperkuat."));
        Div stats = new Div(
                Ui.statCard("Rata-rata seluruh kuis", r.percobaan() == 0 ? "–" : String.valueOf(r.rata()), "Dari " + r.percobaan() + " kuis"),
                Ui.statCard("Kuis minggu ini", r.minggu() + " / " + r.target(), percent + "% dari target mingguan"),
                Ui.statCard("Peningkatan skor", (r.peningkatan() > 0 ? "+" : "") + r.peningkatan() + " poin", "Dibanding periode sebelumnya"));
        stats.addClassNames("stat-grid", "three");
        add(stats);

        PageCard trend = new PageCard(new H3("Tren skor latihan"), Ui.mutedParagraph(r.tren().size() + " kuis terakhir"),
                chart(r.tren(), pengaturanUseCase.get(user.getId()).tema()));

        Div fill = new Div();
        fill.getElement().setAttribute("style", "width:" + percent + "%;");
        Div bar = new Div(fill);
        bar.addClassName("progress-line");
        Button start = new Button("Mulai latihan berikutnya", e -> UI.getCurrent().navigate(KuisListView.class));
        start.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        start.setWidthFull();
        Div side = Ui.sideCard(new H3(left <= 0 ? "Target mingguan tercapai!" : "Konsisten itu kemajuan."), bar,
                new Span(r.minggu() + " dari " + r.target() + " kuis"),
                Ui.mutedParagraph(left <= 0 ? "Teruskan kebiasaan baik ini."
                        : left == 1 ? "Satu latihan lagi untuk mencapai target minggu ini."
                        : left + " latihan lagi untuk mencapai target minggu ini."), start);
        add(Ui.cols(trend, side));

        PageCard weak = new PageCard(new H3("Topik yang perlu perhatianmu"));
        if (r.topik().isEmpty()) {
            Span empty = new Span("Belum ada topik yang perlu diperkuat. Topik muncul dari soal yang berlabel topik.");
            empty.addClassName("empty-state");
            weak.add(empty);
        }
        for (TopikLemah t : r.topik()) {
            Span name = new Span(t.topik());
            name.getStyle().set("font-weight", "700");
            Div info = new Div(name, new Div(), Ui.muted(t.persen() + "% pemahaman"));
            info.addClassName("grow");
            Button train = new Button("Latih topik ini", e -> UI.getCurrent().navigate(KuisAiView.class,
                    new QueryParameters(Map.of("materi", List.of(String.valueOf(t.materiId())), "fokus", List.of(t.topik())))));
            train.addClassName("ghost");
            Button read = new Button("Baca materi " + presenter.materiNumber(t.materiId()),
                    e -> UI.getCurrent().navigate(MateriDetailView.class, t.materiId()));
            read.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            Div row = new Div(info, train, read);
            row.addClassName("bar-row");
            weak.add(row);
        }
        add(weak);
    }

    /** Grafik garis sebagai gambar SVG (warna menyesuaikan tema terang/gelap). */
    private Component chart(List<TrenTitik> points, Tema tema) {
        if (points.isEmpty()) {
            return Ui.mutedParagraph("Kerjakan kuis untuk melihat tren skormu.");
        }
        boolean dark = tema == Tema.GELAP;
        String grid = dark ? "#395346" : "#E1E9E2";
        String muted = dark ? "#B0C1B5" : "#64766C";
        String ink = dark ? "#E2EFE7" : "#173F35";
        String line = dark ? "#4D906E" : "#257553";
        int w = W - LEFT - 16;
        int h = H - TOP - 34;
        StringBuilder svg = new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + W + " " + H
                + "\" font-family=\"Inter,Arial,sans-serif\">");
        for (int v : new int[]{0, 50, 100}) {
            int y = TOP + h - v * h / 100;
            svg.append("<line x1=\"").append(LEFT).append("\" x2=\"").append(W - 16).append("\" y1=\"").append(y)
                    .append("\" y2=\"").append(y).append("\" stroke=\"").append(grid).append("\"/><text x=\"").append(LEFT - 8)
                    .append("\" y=\"").append(y + 4).append("\" text-anchor=\"end\" font-size=\"11\" fill=\"").append(muted)
                    .append("\">").append(v).append("</text>");
        }
        StringBuilder path = new StringBuilder();
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            int x = points.size() == 1 ? LEFT + w / 2 : LEFT + i * w / (points.size() - 1);
            int y = TOP + h - points.get(i).skor() * h / 100;
            path.append(x).append(',').append(y).append(' ');
            dots.append("<circle cx=\"").append(x).append("\" cy=\"").append(y).append("\" r=\"4.5\" fill=\"").append(line)
                    .append("\"/><text x=\"").append(x).append("\" y=\"").append(y - 10).append("\" text-anchor=\"middle\" ")
                    .append("font-size=\"12\" font-weight=\"600\" fill=\"").append(ink).append("\">").append(points.get(i).skor())
                    .append("</text><text x=\"").append(x).append("\" y=\"").append(H - 10)
                    .append("\" text-anchor=\"middle\" font-size=\"11\" fill=\"").append(muted).append("\">")
                    .append(presenter.formatDayMonth(points.get(i).waktu())).append("</text>");
        }
        svg.append("<polyline fill=\"none\" stroke=\"").append(line).append("\" stroke-width=\"2.5\" stroke-linejoin=\"round\" ")
                .append("stroke-linecap=\"round\" points=\"").append(path.toString().trim()).append("\"/>").append(dots).append("</svg>");
        Image image = new Image("data:image/svg+xml;base64,"
                + Base64.getEncoder().encodeToString(svg.toString().getBytes(StandardCharsets.UTF_8)), "Grafik tren skor latihan");
        image.setWidthFull();
        image.setHeight("auto");
        return image;
    }
}
