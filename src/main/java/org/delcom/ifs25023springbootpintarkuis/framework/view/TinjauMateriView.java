package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.AiRequest;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriJenis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tinjau dulu, baru mulai: yang ditinjau adalah MATERI yang akan dijadikan soal beserta pengaturannya,
 * bukan soalnya. Setelah pengguna setuju, AI menyusun soal dan pengguna langsung masuk ke pengerjaan kuis.
 * Soal dan kunci jawaban tidak pernah ditampilkan sebelum kuis dikerjakan, supaya pengguna benar-benar belajar.
 */
@Route(value = "kuis-tinjau-materi", layout = MainLayout.class)
@PageTitle("Tinjau materi")
public class TinjauMateriView extends PageView implements BeforeEnterObserver {

    private final MateriUseCase materiUseCase;
    private final KuisUseCase kuisUseCase;
    private final PengaturanUseCase pengaturanUseCase;
    private final MateriStorage materiStorage;
    private final PintarKuisPresenter presenter;

    private int materiId;
    private int jumlah = 5;
    private String kesulitan = "Sedang";
    private String fokus = "";
    private final Div companionHost = new Div();
    private Pengaturan settings;

    public TinjauMateriView(IUserRepository userRepository, MateriUseCase materiUseCase, KuisUseCase kuisUseCase,
                            PengaturanUseCase pengaturanUseCase, MateriStorage materiStorage, PintarKuisPresenter presenter) {
        super(userRepository);
        this.materiUseCase = materiUseCase;
        this.kuisUseCase = kuisUseCase;
        this.pengaturanUseCase = pengaturanUseCase;
        this.materiStorage = materiStorage;
        this.presenter = presenter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Map<String, List<String>> q = event.getLocation().getQueryParameters().getParameters();
        materiId = intParam(q, "materi", 0);
        jumlah = Math.min(Math.max(intParam(q, "jumlah", 5), 1), KuisUseCase.MAX_AI_SOAL);
        String level = q.containsKey("kesulitan") ? q.get("kesulitan").get(0) : "Sedang";
        kesulitan = KuisUseCase.DIFFICULTIES.contains(level) ? level : "Sedang";
        fokus = q.containsKey("fokus") ? q.get("fokus").get(0).trim() : "";
    }

    private static int intParam(Map<String, List<String>> q, String key, int def) {
        try {
            return q.containsKey(key) ? Integer.parseInt(q.get(key).get(0)) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        MateriItem item;
        try {
            item = materiUseCase.open(user.getId(), materiId);
        } catch (EntityNotFoundException ex) {
            fail("Materi tidak ditemukan", KuisAiView.class);
            return;
        }
        Materi m = item.materi();
        settings = pengaturanUseCase.get(user.getId());
        boolean enough = KuisUseCase.hasEnoughText(m);

        add(Ui.heading("Tinjau dulu, baru mulai.",
                "Periksa materi yang akan dijadikan soal. AI baru menyusun soal setelah kamu setuju, lalu kamu langsung mengerjakannya."));
        add(Ui.muted("01 Pilih materi  →  02 Tinjau materi  →  03 Kerjakan kuis"));

        PageCard body = new PageCard(Ui.caption("MATERI YANG AKAN DIJADIKAN SOAL"),
                new H3(presenter.materiNumber(m.id()) + " · " + m.title()),
                Ui.mutedParagraph(m.jenis().label() + presenter.pageCount(m.pages()) + " · disimpan "
                        + presenter.formatDate(m.savedDate()) + (m.courseName() == null ? "" : " · " + m.courseName())));
        if (!enough) {
            Div warn = new Div(new H3("Materi ini belum bisa dijadikan soal oleh AI"),
                    Ui.mutedParagraph("Teks yang terbaca terlalu sedikit (mungkin PDF hasil pindai). "
                            + "Kamu tetap bisa menyusun soal sendiri."));
            warn.addClassName("banner-warn");
            body.add(warn);
        }
        if (m.jenis() == MateriJenis.PDF && m.filePath() != null) {
            body.add(PdfViewer.of(materiStorage, m));
        } else {
            Div note = new Div();
            note.addClassName("note-body");
            note.setText(m.content() == null ? "" : m.content());
            body.add(note);
        }

        showCompanion(Suasana.SENANG);
        Span caption = new Span("Siap membantu menyusun soal.");
        caption.addClassName("muted");
        ProgressBar progress = DialogSupport.hiddenProgress();
        Button approve = new Button("Setujui & buat soal");
        approve.setId("tinjau-setuju");
        approve.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        approve.setWidthFull();
        approve.setEnabled(enough);
        UI ui = UI.getCurrent();
        approve.addClickListener(e -> AiLauncher.run(ui, kuisUseCase, user.getId(),
                new AiRequest(m.id(), jumlah, kesulitan, fokus), approve, "Setujui & buat soal", progress,
                busy -> showCompanion(busy ? Suasana.BERPIKIR : Suasana.SENANG)));
        Button change = new Button("← Ubah pengaturan", e -> UI.getCurrent().navigate(KuisAiView.class, settingsParams()));
        change.addClassName("ghost");
        change.setWidthFull();
        Button manual = new Button("Buat soal sendiri", e -> UI.getCurrent().navigate(KuisEditorView.class,
                QueryParameters.of("materi", String.valueOf(m.id()))));
        manual.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Div side = Ui.sideCard(new H3("Pengaturan soal"),
                Ui.kv("Jumlah soal", jumlah + " soal", false),
                Ui.kv("Tingkat kesulitan", kesulitan, false),
                Ui.kv("Jenis soal", "Pilihan ganda", false),
                Ui.kv("Fokus topik", fokus.isBlank() ? "Seluruh materi" : fokus, false),
                companionHost, caption,
                Ui.mutedParagraph("Soal dan kunci jawaban tidak ditampilkan lebih dulu. Kamu akan langsung mengerjakannya, "
                        + "dan pembahasan dibuka setelah selesai."),
                progress, approve, change, manual);
        add(Ui.cols(body, side));
    }

    private void showCompanion(Suasana mood) {
        companionHost.removeAll();
        if (settings != null) {
            companionHost.add(MaskotArt.companion(settings, mood, 130));
        }
    }

    private QueryParameters settingsParams() {
        Map<String, List<String>> p = new HashMap<>();
        p.put("materi", List.of(String.valueOf(materiId)));
        p.put("jumlah", List.of(String.valueOf(jumlah)));
        p.put("kesulitan", List.of(kesulitan));
        if (!fokus.isBlank()) {
            p.put("fokus", List.of(fokus));
        }
        return new QueryParameters(p);
    }
}
