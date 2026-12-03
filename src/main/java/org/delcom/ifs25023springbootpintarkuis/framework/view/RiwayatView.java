package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RiwayatItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Riwayat kuis (desain 13): kuis terakhir dan tabel latihan sebelumnya. */
@Route(value = "riwayat", layout = MainLayout.class)
@PageTitle("Riwayat kuis")
public class RiwayatView extends PageView {

    private static final int RECENT = 6;

    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private boolean showAll;
    private int userId;

    public RiwayatView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.riwayatUseCase = riwayatUseCase;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        userId = user.getId();
        build();
    }

    private void build() {
        removeAll();
        List<RiwayatItem> all = riwayatUseCase.history(userId);
        List<RiwayatItem> shown = showAll ? all : all.stream().limit(RECENT).toList();
        add(Ui.heading("Jejak belajarmu tersimpan rapi.", all.isEmpty() ? "Belum ada kuis yang diselesaikan."
                : all.size() + " kuis selesai · " + (showAll ? "Seluruh latihan" : "Berikut " + shown.size() + " latihan terakhir")
                + ", diurutkan berdasarkan tanggal pengerjaan."));
        if (all.isEmpty()) {
            Span empty = new Span("Kerjakan kuis pertamamu untuk melihat riwayat di sini.");
            empty.addClassName("empty-state");
            add(new PageCard(empty));
            return;
        }

        RiwayatItem last = all.get(0);
        H2 title = new H2(last.kuisTitle());
        title.getStyle().set("margin", "0.4rem 0 0").set("font-size", "1.3rem");
        Button detail = new Button("Lihat detail & pembahasan →", e -> UI.getCurrent().navigate(RiwayatDetailView.class, last.percobaan().id()));
        detail.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Div info = new Div(Ui.caption("KUIS TERAKHIR"), title,
                Ui.mutedParagraph(presenter.formatDateTime(last.percobaan().createdAt()) + " · "
                        + presenter.materiNumber(last.materiId()) + " · " + last.percobaan().benar() + " dari "
                        + last.percobaan().total() + " benar"), detail);
        Span score = new Span(String.valueOf(last.percobaan().skor()));
        score.addClassName("big-score");
        PageCard lastCard = new PageCard(info, score);
        lastCard.addClassName("tint");
        lastCard.getStyle().set("display", "flex").set("justify-content", "space-between").set("align-items", "center");
        add(lastCard);

        Grid<RiwayatItem> grid = new Grid<>();
        GridStyles.apply(grid);
        grid.addColumn(i -> presenter.formatDateTime(i.percobaan().createdAt())).setHeader("TANGGAL").setAutoWidth(true);
        grid.addColumn(RiwayatItem::kuisTitle).setHeader("KUIS").setFlexGrow(1);
        grid.addComponentColumn(i -> accent(presenter.materiNumber(i.materiId()))).setHeader("MATERI").setAutoWidth(true);
        grid.addColumn(i -> i.percobaan().total() + " soal").setHeader("SOAL").setAutoWidth(true);
        grid.addComponentColumn(i -> accent(String.valueOf(i.percobaan().skor()))).setHeader("SKOR").setAutoWidth(true);
        grid.addComponentColumn(i -> {
            Button open = new Button("Detail →");
            open.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            open.addClickListener(e -> UI.getCurrent().navigate(RiwayatDetailView.class, i.percobaan().id()));
            return open;
        }).setAutoWidth(true);
        grid.addItemClickListener(e -> UI.getCurrent().navigate(RiwayatDetailView.class, e.getItem().percobaan().id()));
        grid.setItems(shown);
        grid.setAllRowsVisible(true);
        grid.setAriaLabel("Riwayat kuis");
        add(new PageCard(grid));

        Div actions = new Div();
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        if (!showAll && all.size() > RECENT) {
            Button more = new Button("Tampilkan semua", e -> {
                showAll = true;
                build();
            });
            more.addClassName("ghost");
            actions.add(more);
        }
        Button progress = new Button("Lihat progres keseluruhan", e -> UI.getCurrent().navigate(ProgresView.class));
        progress.addClassName("ghost");
        actions.add(progress);
        add(actions);
    }

    /** Teks tebal berwarna aksen untuk kolom nomor/skor. */
    private static Span accent(String text) {
        Span span = new Span(text);
        span.addClassName("num-cell");
        return span;
    }
}
