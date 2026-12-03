package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

/** AI tidak tersedia (desain 11): materi tetap aman, tersedia jalur manual, baca materi, atau coba lagi. */
@Route(value = "kuis-ai-gagal", layout = MainLayout.class)
@PageTitle("AI tidak tersedia")
public class AiGagalView extends PageView {

    private final KuisUseCase kuisUseCase;
    private final PintarKuisPresenter presenter;

    public AiGagalView(IUserRepository userRepository, KuisUseCase kuisUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.kuisUseCase = kuisUseCase;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        AiLauncher.Failure failure = UI.getCurrent().getSession().getAttribute(AiLauncher.Failure.class);
        Integer materiId = failure == null ? null : failure.request().materiId();

        add(Ui.heading("Belajar tidak harus berhenti.", "AI sedang tidak tersedia. Materimu tetap aman dan bisa digunakan."));

        Div warn = new Div(new H3("Layanan AI belum bisa dihubungi"),
                Ui.mutedParagraph("Belum ada kuis yang dibuat. Kamu bisa mencoba kembali atau melanjutkan tanpa AI."));
        if (failure != null && failure.message() != null) {
            warn.add(Ui.mutedParagraph("Rincian: " + failure.message()));
        }
        warn.addClassName("banner-warn");
        add(warn);

        QueryParameters params = materiId == null ? QueryParameters.empty()
                : QueryParameters.of("materi", String.valueOf(materiId));
        Button manual = new Button("Buka editor manual", e -> UI.getCurrent().navigate(KuisEditorView.class, params));
        manual.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button read = new Button(materiId == null ? "Buka bank materi" : "Buka materi " + presenter.materiNumber(materiId), e -> {
            if (materiId == null) {
                UI.getCurrent().navigate(MateriListView.class);
            } else {
                UI.getCurrent().navigate(MateriDetailView.class, materiId);
            }
        });
        read.addClassName("ghost");
        ProgressBar progress = DialogSupport.hiddenProgress();
        Button retry = new Button("Coba lagi");
        retry.addClassName("ghost");
        retry.setEnabled(failure != null);
        UI ui = UI.getCurrent();
        retry.addClickListener(e -> AiLauncher.run(ui, kuisUseCase, user.getId(), failure.request(), retry, "Coba lagi", progress, null));

        Div options = new Div(
                new PageCard(new H3("Buat soal manual"), Ui.mutedParagraph("Susun soal dan kunci jawaban sendiri dari materi yang sudah tersimpan."), manual),
                new PageCard(new H3("Baca materi tersimpan"), Ui.mutedParagraph("Buka kembali isi dan tanggal penyimpanan materimu."), read),
                new PageCard(new H3("Coba sambungkan lagi"), Ui.mutedParagraph("Kirim ulang permintaan ke layanan AI."), retry, progress));
        options.addClassName("kuis-grid");
        add(options);

        add(Ui.backLink("← Kembali ke pengaturan kuis", () -> UI.getCurrent().navigate(KuisAiView.class, params)));
    }
}
