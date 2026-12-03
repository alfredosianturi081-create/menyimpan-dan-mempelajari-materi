package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Semangat;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.Penyemangat;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Hasil kuis (desain 22-25): skor, jumlah benar/salah, dan ajakan membuka pembahasan. */
@Route(value = "hasil", layout = MainLayout.class)
@PageTitle("Hasil kuis")
public class HasilView extends PageView implements HasUrlParameter<Integer> {

    private final RiwayatUseCase riwayatUseCase;
    private final PintarKuisPresenter presenter;
    private final PengaturanUseCase pengaturanUseCase;
    private int percobaanId;

    public HasilView(IUserRepository userRepository, RiwayatUseCase riwayatUseCase, PintarKuisPresenter presenter,
                     PengaturanUseCase pengaturanUseCase) {
        super(userRepository);
        this.riwayatUseCase = riwayatUseCase;
        this.presenter = presenter;
        this.pengaturanUseCase = pengaturanUseCase;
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
        int total = hasil.percobaan().total();
        int benar = hasil.percobaan().benar();
        long terjawab = hasil.soal().stream().filter(s -> s.pilihan() != null).count();
        int skor = hasil.percobaan().skor();

        add(Ui.heading("Selesai satu langkah lebih paham.", hasil.kuis().title() + " · "
                + presenter.materiNumber(hasil.materiId()) + " · Latihan singkat " + total + " soal"));

        Span score = new Span(String.valueOf(skor));
        score.addClassName("score");
        Div stats = new Div(stat(String.valueOf(benar), "Jawaban benar"), stat(String.valueOf(total - benar), "Jawaban salah"),
                stat(terjawab + " / " + total, "Terjawab"));
        stats.addClassName("score-stats");
        PageCard scoreCard = new PageCard(Ui.caption("SKOR LATIHANMU"), score, Ui.muted("dari 100"),
                Ui.mutedParagraph(benar + " dari " + total + " jawaban benar"), stats);
        scoreCard.addClassName("score-card");
        scoreCard.getStyle().set("display", "flex").set("flex-direction", "column").set("align-items", "center");

        Button review = new Button("Lihat pembahasan " + total + " soal",
                e -> UI.getCurrent().navigate(PembahasanView.class, hasil.percobaan().id()));
        review.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        review.setWidthFull();
        // Kata penyemangat sesuai nilai, ditemani teman belajar pilihan pengguna (ekspresinya mengikuti nilai).
        Semangat semangat = Penyemangat.untukSkor(skor, hasil.percobaan().id());
        Div message = Ui.sideCard(MaskotArt.companion(pengaturanUseCase.get(user.getId()), semangat.suasana(), 170),
                new H3(semangat.judul()), Ui.mutedParagraph(semangat.pesan()), review);
        message.addClassName("encourage");
        Button again = new Button("Ulangi kuis", e -> UI.getCurrent().navigate(KuisKerjakanView.class, hasil.kuis().id()));
        again.addClassName("ghost");
        again.setWidthFull();
        PageCard retry = new PageCard(new H3("Coba sekali lagi?"),
                Ui.mutedParagraph("Mulai sesi baru dengan soal yang sama. Skor sesi akan dimulai dari awal."), again);
        Div right = new Div(message, retry);
        right.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "1rem");
        add(Ui.cols(scoreCard, right));

        Button list = new Button("Kembali ke kuis saya", e -> UI.getCurrent().navigate(KuisListView.class));
        list.addClassName("ghost");
        Button read = new Button("Baca materi " + presenter.materiNumber(hasil.materiId()),
                e -> UI.getCurrent().navigate(MateriDetailView.class, hasil.materiId()));
        read.addClassName("ghost");
        Div actions = new Div(list, read);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        add(actions);
    }

    private static Div stat(String value, String label) {
        Span v = new Span(value);
        v.getStyle().set("font-weight", "700").set("font-size", "1.3rem");
        Span l = new Span(label);
        l.addClassName("muted");
        Div d = new Div(v, l);
        d.getStyle().set("display", "flex").set("flex-direction", "column");
        return d;
    }
}
