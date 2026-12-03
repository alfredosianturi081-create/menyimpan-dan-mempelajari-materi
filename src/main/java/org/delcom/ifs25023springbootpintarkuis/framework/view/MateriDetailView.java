package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriJenis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;


/** Detail materi (desain 04) dan layar "berhasil disimpan" (desain 06, lewat parameter ?baru=1). */
@Route(value = "materi-detail", layout = MainLayout.class)
@PageTitle("Detail materi")
public class MateriDetailView extends PageView implements HasUrlParameter<Integer> {

    private final MateriUseCase materiUseCase;
    private final MateriStorage materiStorage;
    private final PintarKuisPresenter presenter;
    private int materiId;
    private boolean justSaved;

    public MateriDetailView(IUserRepository userRepository, MateriUseCase materiUseCase, MateriStorage materiStorage,
                            PintarKuisPresenter presenter) {
        super(userRepository);
        this.materiUseCase = materiUseCase;
        this.materiStorage = materiStorage;
        this.presenter = presenter;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer parameter) {
        this.materiId = parameter == null ? 0 : parameter;
        this.justSaved = event.getLocation().getQueryParameters().getParameters().containsKey("baru");
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        MateriItem item;
        try {
            item = materiUseCase.open(user.getId(), materiId);
        } catch (EntityNotFoundException ex) {
            fail("Materi tidak ditemukan", MateriListView.class);
            return;
        }
        Materi m = item.materi();
        int total = materiUseCase.list(user.getId(), "", false).size();

        if (justSaved) {
            add(Ui.banner("Materi berhasil disimpan sebagai " + presenter.materiNumber(m.id()) + "."));
        } else {
            add(Ui.backLink("← Bank materi", () -> UI.getCurrent().navigate(MateriListView.class)));
        }
        String meta = presenter.materiNumber(m.id()) + "  ·  Disimpan " + presenter.formatDate(m.savedDate()) + "  ·  "
                + m.jenis().label() + presenter.pageCount(m.pages())
                + (m.courseName() == null ? "" : "  ·  " + m.courseName());
        add(Ui.heading(m.title(), meta));

        PageCard body = new PageCard(Ui.caption("MATERI TERSIMPAN"));
        String text = m.content() == null ? "" : m.content().trim();
        if (m.jenis() == MateriJenis.PDF && m.filePath() != null) {
            // PDF asli dibuka langsung di halaman ini (penampil PDF bawaan browser), bisa digulir dan dizoom.
            body.add(PdfViewer.of(materiStorage, m));
            if (text.isEmpty()) {
                body.add(Ui.mutedParagraph("Teks tidak dapat dibaca dari berkas ini (mungkin hasil pindai). Kuis dengan AI belum bisa dibuat dari materi ini; soal manual tetap bisa."));
            }
        } else {
            Div noteBody = new Div();
            noteBody.addClassName("note-body");
            noteBody.setText(text.isEmpty() ? "Materi ini belum memiliki isi." : text);
            body.add(noteBody);
        }
        if (m.extraNote() != null) {
            body.add(Ui.mutedParagraph("Catatan tambahan: " + m.extraNote()));
        }

        add(Ui.cols(body, justSaved ? savedSide(m, total) : studySide(m, item.soalCount())));
    }

    private Div savedSide(Materi m, int total) {
        Button list = new Button("Lihat bank materi (" + total + ")", e -> UI.getCurrent().navigate(MateriListView.class));
        list.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        list.setWidthFull();
        Button another = new Button("Tambah materi lain", e -> UI.getCurrent().navigate(MateriAddView.class));
        another.addClassName("ghost");
        another.setWidthFull();
        return Ui.sideCard(new H3("Sudah masuk bank materi"),
                Ui.mutedParagraph("Nomor " + presenter.materiNumber(m.id()) + " dan tanggal simpan akan tetap melekat pada materi ini."),
                list, another);
    }

    private Div studySide(Materi m, int soalCount) {
        Button ai = new Button("Buat kuis dari materi ini", e -> UI.getCurrent().navigate(KuisAiView.class,
                QueryParameters.of("materi", String.valueOf(m.id()))));
        ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        ai.setWidthFull();
        Button manual = new Button("Buat soal manual", e -> UI.getCurrent().navigate(KuisEditorView.class,
                QueryParameters.of("materi", String.valueOf(m.id()))));
        manual.addClassName("ghost");
        manual.setWidthFull();
        Button delete = new Button("Hapus materi", e -> confirmDelete(m));
        delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        Paragraph tip = Ui.mutedParagraph("Tak perlu unggah ulang. Nomor " + presenter.materiNumber(m.id())
                + " dan judul materi bisa dipanggil kapan pun untuk latihan berikutnya.");
        return Ui.sideCard(new H3("Siap dipelajari lagi"),
                Ui.kv("Nomor tetap", presenter.materiNumber(m.id()), true),
                Ui.kv("Tanggal simpan", presenter.formatDate(m.savedDate()), false),
                Ui.kv("Terakhir dibuka", presenter.formatDateTime(m.lastOpened()), false),
                Ui.kv("Bank soal", soalCount + " soal", false), ai, manual, tip, delete);
    }

    private void confirmDelete(Materi m) {
        Dialog dialog = new Dialog();
        Paragraph warn = new Paragraph("Materi ini beserta seluruh kuis dan riwayat kerjanya akan dihapus permanen.");
        Paragraph name = new Paragraph(presenter.materiNumber(m.id()) + " · " + m.title());
        name.addClassName("delete-detail");
        Button cancel = new Button("Batal", e -> dialog.close());
        cancel.addClassName("ghost");
        Button confirm = new Button("Hapus", e -> {
            try {
                String file = materiUseCase.delete(m.userId(), m.id());
                materiStorage.delete(file);
                dialog.close();
                Notices.success("Materi dihapus");
                UI.getCurrent().navigate(MateriListView.class);
            } catch (EntityNotFoundException ex) {
                Notices.error("Materi tidak ditemukan");
            }
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        DialogSupport.compose(dialog, "Hapus materi", "Tidak dapat dibatalkan", new Div(warn, name), cancel, confirm);
        dialog.open();
    }
}
