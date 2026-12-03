package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilSoal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Detail kuis terdahulu (desain 31): skor, jumlah salah, dan soal yang perlu diulang. */
@Route(value = "riwayat-detail", layout = MainLayout.class)
@PageTitle("Detail riwayat")
public class RiwayatDetailView extends PageView implements HasUrlParameter<Integer> {

    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private int percobaanId;

    public RiwayatDetailView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.riwayatUseCase = riwayatUseCase;
        this.presenter = presenter;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer parameter) {
        this.percobaanId = parameter == null ? 0 : parameter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        HasilDetail hasil;
        try {
            hasil = riwayatUseCase.detail(user.getId(), percobaanId);
        } catch (EntityNotFoundException ex) {
            fail("Hasil kuis tidak ditemukan", RiwayatView.class);
            return;
        }
        add(Ui.backLink("← Riwayat kuis", () -> UI.getCurrent().navigate(RiwayatView.class)), Ui.heading(hasil.kuis().title(), presenter.formatDateTime(hasil.percobaan().createdAt()) + " · "
                + presenter.materiNumber(hasil.materiId()) + " · Riwayat latihan terdahulu"));

        int benar = hasil.percobaan().benar();
        int total = hasil.percobaan().total();
        Span score = new Span(String.valueOf(hasil.percobaan().skor()));
        score.addClassName("big-score");
        Span summary = new Span(benar + " jawaban benar · " + (total - benar) + " jawaban salah");
        summary.getStyle().set("font-weight", "700");
        Div text = new Div(summary, new Div(), Ui.muted(total + " soal · Materi " + hasil.materiTitle()));
        PageCard card = new PageCard(score, text);
        card.getStyle().set("display", "flex").set("gap", "1.5rem").set("align-items", "center");
        add(card);

        List<HasilSoal> wrong = hasil.soal().stream().filter(s -> !s.benar()).toList();
        H2 heading = new H2(wrong.isEmpty() ? "Semua jawaban benar. Mantap!"
                : wrong.size() == 1 ? "Satu soal yang perlu diulang" : wrong.size() + " soal yang perlu diulang");
        heading.getStyle().set("margin", "1rem 0 0").set("font-size", "1.3rem");
        add(heading);
        for (HasilSoal h : wrong) {
            int number = hasil.soal().indexOf(h) + 1;
            Span tag = new Span("SOAL " + number + (h.soal().topik().isBlank() ? "" : " · " + h.soal().topik()));
            tag.addClassName("caption");
            Paragraph question = new Paragraph(h.soal().pertanyaan());
            question.addClassName("question");
            question.getStyle().set("font-size", "1.05rem");
            Paragraph yours = new Paragraph("Jawabanmu: " + (h.pilihan() == null ? "tidak dijawab" : h.soal().opsi().get(h.pilihan())) + ".");
            yours.addClassName("wrong-text");
            Paragraph right = new Paragraph("Jawaban benar: " + h.soal().opsi().get(h.soal().kunci()) + ".");
            right.addClassName("right-text");
            PageCard item = new PageCard(tag, question, yours, right);
            if (!h.soal().pembahasan().isBlank()) {
                item.add(Ui.mutedParagraph(h.soal().pembahasan()));
            }
            add(item);
        }

        Button all = new Button("Lihat semua pembahasan", e -> UI.getCurrent().navigate(PembahasanView.class, hasil.percobaan().id()));
        all.addClassName("ghost");
        Button read = new Button("Baca materi " + presenter.materiNumber(hasil.materiId()),
                e -> UI.getCurrent().navigate(MateriDetailView.class, hasil.materiId()));
        read.addClassName("ghost");
        Button retry = new Button("Ulangi: " + hasil.kuis().title(), e -> UI.getCurrent().navigate(KuisKerjakanView.class, hasil.kuis().id()));
        retry.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div actions = new Div(all, read, retry);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        add(actions);
    }
}
