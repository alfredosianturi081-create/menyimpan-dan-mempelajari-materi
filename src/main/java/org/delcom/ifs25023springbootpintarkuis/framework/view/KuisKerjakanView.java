package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Percobaan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.Penyemangat;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

/**
 * Mengerjakan kuis (desain 15-21): satu soal per layar. Memilih jawaban langsung dicatat dan lanjut ke soal
 * berikutnya; pembahasan baru dibuka setelah selesai. Soal sebelumnya dapat dibuka lagi untuk mengubah jawaban.
 */
@Route(value = "kuis-kerjakan", layout = MainLayout.class)
@PageTitle("Kerjakan kuis")
public class KuisKerjakanView extends PageView implements HasUrlParameter<Integer> {

    private final KuisUseCase kuisUseCase;
    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private final PengaturanUseCase pengaturanUseCase;
    private Pengaturan settings = Pengaturan.defaults();

    private int kuisId;
    private int userId;
    private KuisDetail detail;
    private List<Integer> answers;
    private int index;
    private boolean submitting;

    public KuisKerjakanView(IUserRepository userRepository, KuisUseCase kuisUseCase, RiwayatUseCase riwayatUseCase,
                            PintarKuisPresenter presenter, PengaturanUseCase pengaturanUseCase) {
        super(userRepository);
        this.kuisUseCase = kuisUseCase;
        this.riwayatUseCase = riwayatUseCase;
        this.presenter = presenter;
        this.pengaturanUseCase = pengaturanUseCase;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer parameter) {
        this.kuisId = parameter == null ? 0 : parameter;
    }

    @Override
    protected void onUser(User user) {
        userId = user.getId();
        settings = pengaturanUseCase.get(userId);
        try {
            detail = kuisUseCase.forAttempt(userId, kuisId);
        } catch (EntityNotFoundException ex) {
            fail("Kuis tidak ditemukan", KuisListView.class);
            return;
        } catch (ValidationException ex) {
            fail(ex.getMessage(), KuisListView.class);
            return;
        }
        answers = new ArrayList<>();
        detail.soal().forEach(s -> answers.add(null));
        index = 0;
        submitting = false;
        draw();
    }

    private void draw() {
        removeAll();
        Soal s = detail.soal().get(index);
        int n = detail.soal().size();

        Button exit = new Button("Keluar latihan", e -> confirmExit());
        exit.addClassName("ghost");
        add(Ui.headerRow(Ui.heading(detail.kuis().title(), presenter.materiNumber(detail.kuis().materiId()) + " · "
                + detail.materiTitle() + " · Latihan singkat " + n + " soal"), exit));

        Span step = Ui.caption("SOAL " + (index + 1) + " DARI " + n);
        Paragraph question = new Paragraph(s.pertanyaan());
        question.addClassName("question");
        PageCard card = new PageCard(step, question, Ui.mutedParagraph("Pilih satu jawaban untuk lanjut ke soal berikutnya."));
        for (int i = 0; i < s.opsi().size(); i++) {
            int choice = i;
            Span letter = new Span(presenter.optionLetter(i));
            letter.addClassName("choice-letter");
            Button option = new Button(s.opsi().get(i));
            option.setPrefixComponent(letter);
            option.addClassName("choice");
            option.getClassNames().set("picked", answers.get(index) != null && answers.get(index) == i);
            option.addClickListener(e -> pick(choice));
            card.add(option);
        }
        card.add(Ui.mutedParagraph("Jawabanmu langsung dicatat saat dipilih."));
        if (index > 0) {
            Button previous = new Button("← Soal sebelumnya", e -> {
                index--;
                draw();
            });
            previous.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            card.add(previous);
        }

        Div dots = new Div();
        dots.addClassName("dots");
        for (int i = 0; i < n; i++) {
            int target = i;
            Button dot = new Button(String.valueOf(i + 1), e -> {
                index = target;
                draw();
            });
            dot.addClassName("dot");
            dot.getClassNames().set("cur", i == index);
            dot.getClassNames().set("done", i != index && answers.get(i) != null);
            dot.getElement().setAttribute("aria-label", "Soal " + (i + 1));
            dots.add(dot);
        }
        Span progressTitle = new Span("Progres latihan");
        progressTitle.getStyle().set("font-weight", "700");
        Span cheer = Ui.muted(Penyemangat.selamaKuis(index, n));
        cheer.getStyle().set("text-align", "center");
        // Teman belajar menemani selama mengerjakan; di soal terakhir ia ikut bersemangat.
        Div side = Ui.sideCard(MaskotArt.companion(settings, index == n - 1 ? Suasana.SEMANGAT : Suasana.SENANG, 110),
                cheer, progressTitle, dots);
        if (!s.topik().isBlank()) {
            side.add(Ui.kv("Topik saat ini", s.topik(), false));
        }
        side.add(Ui.mutedParagraph("Tanpa batas waktu. Fokus pada pemahaman, bukan kecepatan."),
                Ui.mutedParagraph("Jawaban tidak dibahas sampai latihan selesai. Kamu bisa kembali ke soal sebelumnya untuk mengubah jawaban."));
        add(Ui.cols(card, side));
    }

    private void pick(int choice) {
        if (submitting) {
            return;
        }
        answers.set(index, choice);
        if (index < detail.soal().size() - 1) {
            index++;
            draw();
            return;
        }
        long blank = answers.stream().filter(a -> a == null).count();
        if (blank == 0) {
            submit();
        } else {
            confirmSubmit(blank);
        }
    }

    private void submit() {
        submitting = true;
        try {
            Percobaan result = riwayatUseCase.submit(userId, kuisId, answers);
            UI.getCurrent().navigate(HasilView.class, result.id());
        } catch (EntityNotFoundException | ValidationException ex) {
            submitting = false;
            Notices.error(ex.getMessage());
        }
    }

    private void confirmSubmit(long blank) {
        Dialog dialog = new Dialog();
        Button back = new Button("Periksa lagi", e -> {
            dialog.close();
            draw();
        });
        back.addClassName("ghost");
        Button finish = new Button("Selesaikan", e -> {
            dialog.close();
            submit();
        });
        finish.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        DialogSupport.compose(dialog, "Selesaikan latihan?", blank + " belum dijawab",
                new Paragraph(blank + " soal belum dijawab dan akan dihitung salah."), back, finish);
        dialog.open();
    }

    private void confirmExit() {
        Dialog dialog = new Dialog();
        Button stay = new Button("Lanjut latihan", e -> dialog.close());
        stay.addClassName("ghost");
        Button leave = new Button("Keluar", e -> {
            dialog.close();
            UI.getCurrent().navigate(KuisListView.class);
        });
        leave.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        DialogSupport.compose(dialog, "Keluar dari latihan?", "Belum disimpan",
                new Paragraph("Jawabanmu belum disimpan. Kamu bisa mengulang kuis ini kapan saja."), stay, leave);
        dialog.open();
    }
}
