package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilSoal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Pembahasan (desain 26): kunci, jawaban pengguna, penjelasan, dan rujukan materi untuk tiap soal. */
@Route(value = "pembahasan", layout = MainLayout.class)
@PageTitle("Pembahasan")
public class PembahasanView extends PageView implements HasUrlParameter<Integer> {

    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private int percobaanId;

    public PembahasanView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase, PintarKuisPresenter presenter) {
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
        add(Ui.heading("Pahami jawaban, bukan hafal skor.", "Kunci dan pembahasan · " + hasil.kuis().title()
                + " · Materi " + presenter.materiNumber(hasil.materiId())));
        for (int i = 0; i < hasil.soal().size(); i++) {
            add(card(i, hasil.soal().get(i)));
        }
        Button read = new Button("Baca materi sumber", e -> UI.getCurrent().navigate(MateriDetailView.class, hasil.materiId()));
        read.addClassName("ghost");
        Button again = new Button("Ulangi latihan", e -> UI.getCurrent().navigate(KuisKerjakanView.class, hasil.kuis().id()));
        again.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button list = new Button("Kembali ke kuis saya", e -> UI.getCurrent().navigate(KuisListView.class));
        list.addClassName("ghost");
        Div actions = new Div(read, again, list);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        add(actions);
    }

    private PageCard card(int i, HasilSoal h) {
        Soal s = h.soal();
        Span number = new Span(String.format("%02d", i + 1) + (s.topik().isBlank() ? "" : "  ·  " + s.topik()));
        number.addClassName("caption");
        Paragraph question = new Paragraph(s.pertanyaan());
        question.addClassName("question");
        question.getStyle().set("font-size", "1.05rem");
        Span key = new Span(presenter.optionLetter(s.kunci()) + " — " + s.opsi().get(s.kunci()));
        key.addClassName("right-text");
        PageCard card = new PageCard(number, question, key);
        if (h.pilihan() == null) {
            card.add(Ui.mutedParagraph("Kamu tidak menjawab soal ini."));
        } else if (!h.benar()) {
            Paragraph wrong = new Paragraph("Jawabanmu: " + presenter.optionLetter(h.pilihan()) + " — " + s.opsi().get(h.pilihan()));
            wrong.addClassName("wrong-text");
            card.add(wrong);
        } else {
            card.add(Ui.mutedParagraph("Jawabanmu benar ✓"));
        }
        if (!s.pembahasan().isBlank()) {
            card.add(new Paragraph(s.pembahasan()));
        }
        if (!s.rujukan().isBlank()) {
            card.add(Ui.mutedParagraph("Rujukan: " + s.rujukan()));
        }
        return card;
    }
}
