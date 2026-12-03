package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisSumber;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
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

/** Tinjau soal buatan sendiri (desain 27): periksa soal dan kunci, sunting, lalu setujui. Soal AI tidak lewat sini. */
@Route(value = "kuis-tinjau", layout = MainLayout.class)
@PageTitle("Tinjau soal")
public class KuisTinjauView extends PageView implements HasUrlParameter<Integer> {

    private final KuisUseCase kuisUseCase;
    private final PintarKuisPresenter presenter;
    private int kuisId;

    public KuisTinjauView(IUserRepository userRepository, KuisUseCase kuisUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.kuisUseCase = kuisUseCase;
        this.presenter = presenter;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer parameter) {
        this.kuisId = parameter == null ? 0 : parameter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        KuisDetail detail;
        try {
            detail = kuisUseCase.review(user.getId(), kuisId);
        } catch (EntityNotFoundException ex) {
            fail("Kuis tidak ditemukan", KuisListView.class);
            return;
        }
        if (detail.kuis().sumber() == KuisSumber.AI) {
            // Soal AI tidak boleh diintip sebelum dikerjakan: tinjauannya ada di layar tinjau materi.
            UI.getCurrent().navigate(KuisKerjakanView.class, detail.kuis().id());
            return;
        }
        int n = detail.soal().size();
        boolean ai = false;
        boolean ready = detail.kuis().status() == KuisStatus.SIAP;

        add(Ui.heading("Tinjau dulu, baru mulai.", presenter.materiNumber(detail.kuis().materiId()) + " · "
                + detail.kuis().title() + " · " + n + " soal pilihan ganda · "
                + (ai ? "Draf dibuat dengan AI" : "Soal dibuat manual")));
        Div valid = new Div(new Span("✓  " + n + "/" + n + " soal "
                + (ai ? "lolos validasi struktur dan kunci jawaban. " : "manual memiliki pilihan dan kunci jawaban. ")),
                new Span("Tetap periksa kebenaran isinya."));
        valid.addClassName("banner-ok");
        valid.getChildren().skip(1).findFirst().ifPresent(c -> c.getElement().getStyle().set("font-weight", "700"));
        add(valid);

        for (int i = 0; i < n; i++) {
            Soal s = detail.soal().get(i);
            Span number = new Span(String.format("%02d", i + 1) + (s.topik().isBlank() ? "" : "  ·  " + s.topik()));
            number.addClassName("caption");
            Paragraph question = new Paragraph(s.pertanyaan());
            question.addClassName("question");
            question.getStyle().set("font-size", "1.05rem");
            Div options = new Div();
            for (int x = 0; x < s.opsi().size(); x++) {
                Div option = new Div(new Span(presenter.optionLetter(x) + ".  " + s.opsi().get(x)));
                option.addClassName("answer");
                option.getClassNames().set("right", x == s.kunci());
                options.add(option);
            }
            Span key = new Span("Kunci: " + presenter.optionLetter(s.kunci()) + " · " + s.opsi().get(s.kunci()));
            key.addClassName("right-text");
            PageCard card = new PageCard(number, question, options, key);
            if (!s.pembahasan().isBlank()) {
                card.add(Ui.mutedParagraph(s.pembahasan()));
            }
            add(card);
        }

        Button back = new Button("← Kembali", e -> UI.getCurrent().navigate(KuisListView.class));
        back.addClassName("ghost");
        Button edit = new Button("Sunting soal", e -> UI.getCurrent().navigate(KuisEditorView.class, detail.kuis().id()));
        edit.addClassName("ghost");
        Button go = new Button(ready ? "Mulai kuis" : "Setujui " + n + " soal & mulai kuis", e -> {
            try {
                if (!ready) {
                    kuisUseCase.approve(user.getId(), detail.kuis().id());
                }
                UI.getCurrent().navigate(KuisKerjakanView.class, detail.kuis().id());
            } catch (EntityNotFoundException ex) {
                Notices.error(ex.getMessage());
            }
        });
        go.setId("tinjau-approve");
        go.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div actions = new Div(back, edit, go);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        add(actions);
        if (!ready) {
            add(Ui.mutedParagraph("Dengan menyetujui, kamu menyatakan sudah memeriksa soal dan kunci jawabannya."));
        }
    }
}
