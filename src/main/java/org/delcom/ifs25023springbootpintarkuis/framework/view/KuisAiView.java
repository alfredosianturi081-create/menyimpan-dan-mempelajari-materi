package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

/** Buat kuis dengan AI (desain 08): pilih materi tersimpan, atur latihan, lalu tinjau drafnya. */
@Route(value = "kuis-ai", layout = MainLayout.class)
@PageTitle("Buat kuis AI")
public class KuisAiView extends PageView implements BeforeEnterObserver {

    private final MateriUseCase materiUseCase;
    private final PintarKuisPresenter presenter;
    private Integer preselectedMateri;
    private String presetFocus = "";

    public KuisAiView(IUserRepository userRepository, MateriUseCase materiUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.materiUseCase = materiUseCase;
        this.presenter = presenter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Map<String, List<String>> q = event.getLocation().getQueryParameters().getParameters();
        preselectedMateri = null;
        if (q.containsKey("materi")) {
            try {
                preselectedMateri = Integer.valueOf(q.get("materi").get(0));
            } catch (NumberFormatException ignored) {
                // abaikan parameter yang rusak
            }
        }
        presetFocus = q.containsKey("fokus") ? q.get("fokus").get(0) : "";
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        List<MateriItem> materi = materiUseCase.list(user.getId(), "", false);
        add(Ui.heading("Ubah materi jadi latihan.", "01 Pilih materi  →  02 Tinjau materi  →  03 Kerjakan kuis"));
        if (materi.isEmpty()) {
            Button add = new Button("Tambah materi", e -> UI.getCurrent().navigate(MateriAddView.class));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add(new PageCard(Ui.mutedParagraph("Simpan materi dulu sebelum membuat kuis."), add));
            return;
        }

        Select<MateriItem> pick = new Select<>();
        pick.setLabel("Materi tersimpan");
        pick.setItems(materi);
        pick.setItemLabelGenerator(i -> presenter.materiNumber(i.materi().id()) + " · " + i.materi().title());
        pick.setValue(materi.stream().filter(i -> preselectedMateri != null && i.materi().id() == preselectedMateri)
                .findFirst().orElse(materi.get(0)));
        pick.setWidthFull();
        Div pickInfo = new Div();
        pickInfo.addClassName("muted");
        pick.addValueChangeListener(e -> pickInfo.setText(info(e.getValue())));
        pickInfo.setText(info(pick.getValue()));

        Select<Integer> count = new Select<>();
        count.setLabel("Jumlah soal");
        count.setItems(3, 5, 10, 15, 20);
        count.setItemLabelGenerator(n -> n + " soal");
        count.setValue(5);
        Select<String> difficulty = new Select<>();
        difficulty.setLabel("Tingkat kesulitan");
        difficulty.setItems(KuisUseCase.DIFFICULTIES);
        difficulty.setValue("Sedang");
        Select<String> kind = new Select<>();
        kind.setLabel("Jenis soal");
        kind.setItems("Pilihan ganda");
        kind.setValue("Pilihan ganda");
        kind.setEnabled(false);
        TextField focus = new TextField("Fokus topik (opsional)");
        focus.setPlaceholder("Contoh: inheritance, enkapsulasi");
        focus.setValue(presetFocus);
        for (var f : new com.vaadin.flow.component.HasSize[]{count, difficulty, kind, focus}) {
            f.setWidthFull();
        }
        Div grid = new Div(count, difficulty, kind, focus);
        grid.addClassName("form-grid");

        Button generate = new Button("Tinjau materi  →");
        generate.setId("ai-tinjau");
        generate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generate.addClickListener(e -> {
            Map<String, List<String>> params = new java.util.HashMap<>();
            params.put("materi", List.of(String.valueOf(pick.getValue().materi().id())));
            params.put("jumlah", List.of(String.valueOf(count.getValue())));
            params.put("kesulitan", List.of(difficulty.getValue()));
            if (!focus.getValue().isBlank()) {
                params.put("fokus", List.of(focus.getValue().trim()));
            }
            UI.getCurrent().navigate(TinjauMateriView.class, new QueryParameters(params));
        });
        Button manual = new Button("Buat soal sendiri tanpa AI", e -> UI.getCurrent().navigate(KuisEditorView.class,
                QueryParameters.of("materi", String.valueOf(pick.getValue().materi().id()))));
        manual.addClassName("ghost");
        Div actions = new Div(generate, manual);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");

        PageCard form = new PageCard(Ui.caption("KONFIGURASI KUIS"), pick, pickInfo, grid, actions,
                Ui.mutedParagraph("Soal belum dibuat di langkah ini: kamu meninjau materinya dulu, lalu menyetujuinya."));
        form.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.9rem");

        OrderedList steps = new OrderedList();
        for (String s : List.of("Kamu memilih materi dan mengatur soal.", "Kamu meninjau materi yang akan dijadikan soal.",
                "Setelah kamu setuju, AI menyusun soal.", "Kamu langsung mengerjakannya. Kunci dibuka setelah selesai.")) {
            steps.add(new ListItem(s));
        }
        Div side = Ui.sideCard(new H3("Kamu tetap pegang kendali."), steps, new H3("Bagaimana jika AI bermasalah?"),
                Ui.mutedParagraph("Materi dan latihan manual tetap tersedia."));
        add(Ui.cols(form, side));
    }

    private String info(MateriItem item) {
        return "Disimpan " + presenter.formatDate(item.materi().savedDate()) + " · Tidak perlu unggah ulang";
    }
}
