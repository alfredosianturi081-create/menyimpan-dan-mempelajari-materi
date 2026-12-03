package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;

/** Bank materi (desain 02, 03, 29, 30): cari nomor/judul/tanggal dan saring materi lama. */
@Route(value = "materi", layout = MainLayout.class)
@PageTitle("Bank materi")
public class MateriListView extends PageView {

    private final MateriUseCase materiUseCase;
    private final PintarKuisPresenter presenter;

    private final TextField search = new TextField();
    private final Button oldChip = new Button("Materi lama · " + (LocalDate.now().getYear() - 1));
    private final Span count = new Span();
    private final Span info = new Span();
    private final Span empty = new Span();
    private final Grid<MateriItem> grid = new Grid<>();
    private boolean oldOnly;
    private int userId;

    public MateriListView(IUserRepository userRepository, MateriUseCase materiUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.materiUseCase = materiUseCase;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        userId = user.getId();

        Button add = new Button("+ Tambah materi", e -> UI.getCurrent().navigate(MateriAddView.class));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(Ui.headerRow(Ui.heading("Semua materi, satu tempat.",
                "Tersimpan untuk dipakai berulang. Cari lewat nomor, judul, atau tanggal penyimpanan."), add));

        search.setPlaceholder("Cari nomor atau judul materi…");
        search.setClearButtonVisible(true);
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setWidth("min(100%, 34rem)");
        search.setAriaLabel("Cari materi");
        InputIds.setInnerInputId(search, "materi-search");
        search.addValueChangeListener(e -> refresh());
        oldChip.addClassName("chip-btn");
        oldChip.addClickListener(e -> {
            oldOnly = !oldOnly;
            oldChip.getClassNames().set("on", oldOnly);
            refresh();
        });
        count.addClassName("muted");
        Div tools = new Div(search, oldChip, count);
        tools.getStyle().set("display", "flex").set("gap", "1rem").set("align-items", "center").set("flex-wrap", "wrap");

        GridStyles.apply(grid);
        grid.addComponentColumn(i -> accent(presenter.materiNumber(i.materi().id()))).setHeader("NO.").setAutoWidth(true);
        grid.addColumn(i -> i.materi().title()).setHeader("JUDUL MATERI").setFlexGrow(1);
        grid.addColumn(i -> i.materi().jenis().label()).setHeader("JENIS").setAutoWidth(true);
        grid.addColumn(i -> presenter.formatDate(i.materi().savedDate())).setHeader("TANGGAL DISIMPAN").setAutoWidth(true);
        grid.addColumn(i -> i.soalCount() + " soal").setHeader("BANK SOAL").setAutoWidth(true);
        grid.addComponentColumn(i -> {
            Button open = new Button("Buka →");
            open.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            open.addClickListener(e -> UI.getCurrent().navigate(MateriDetailView.class, i.materi().id()));
            return open;
        }).setAutoWidth(true);
        grid.addItemClickListener(e -> UI.getCurrent().navigate(MateriDetailView.class, e.getItem().materi().id()));
        grid.setAllRowsVisible(true);
        grid.setAriaLabel("Daftar materi");

        empty.addClassName("empty-state");
        info.addClassName("muted");
        Span rule = new Span("Nomor materi bersifat tetap dan tidak dipakai ulang.");
        rule.addClassName("muted");
        Div foot = new Div(info, rule);
        foot.getStyle().set("display", "flex").set("justify-content", "space-between").set("flex-wrap", "wrap")
                .set("gap", "0.5rem").set("margin-top", "0.8rem");

        add(new PageCard(tools, grid, empty, foot));
        refresh();
    }

    private void refresh() {
        int total = materiUseCase.list(userId, "", false).size();
        var items = materiUseCase.list(userId, search.getValue(), oldOnly);
        grid.setItems(items);
        boolean filtered = !search.getValue().isBlank() || oldOnly;
        grid.setVisible(!items.isEmpty());
        empty.setVisible(items.isEmpty());
        empty.setText(total == 0 ? "Belum ada materi tersimpan." : "Tidak ada materi yang cocok.");
        count.setText(filtered ? items.size() + " dari " + total + " materi" : total + " materi tersimpan");
        info.setText("Menampilkan " + (filtered ? items.size() + " dari " + total : "seluruh " + total)
                + " materi · Diurutkan dari tanggal terbaru");
    }

    /** Teks tebal berwarna aksen untuk kolom nomor/skor. */
    private static Span accent(String text) {
        Span span = new Span(text);
        span.addClassName("num-cell");
        return span;
    }
}
