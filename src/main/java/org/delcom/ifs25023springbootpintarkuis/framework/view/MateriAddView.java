package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriJenis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.time.LocalDate;

/** Tambah materi (desain 05): simpan PDF atau catatan; nomor dan tanggal dicatat otomatis. */
@Route(value = "materi-tambah", layout = MainLayout.class)
@PageTitle("Tambah materi")
public class MateriAddView extends PageView {

    private final MateriUseCase materiUseCase;
    private final MateriStorage materiStorage;
    private final PintarKuisPresenter presenter;

    private final TextField title = new TextField("Judul materi");
    private final TextField course = new TextField("Mata kuliah");
    private final Select<MateriJenis> jenis = new Select<>();
    private final PdfUploadField pdfUpload = new PdfUploadField();
    private final Div pdfBox = new Div();
    private final TextArea content = new TextArea("Isi materi");
    private final TextArea note = new TextArea("Catatan tambahan (opsional)");
    private final ProgressBar progress = DialogSupport.hiddenProgress();
    private final Button save = new Button("Simpan materi");
    private int userId;

    public MateriAddView(IUserRepository userRepository, MateriUseCase materiUseCase, MateriStorage materiStorage,
                         PintarKuisPresenter presenter) {
        super(userRepository);
        this.materiUseCase = materiUseCase;
        this.materiStorage = materiStorage;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        userId = user.getId();
        add(Ui.heading("Tambah bekal belajarmu.", "Simpan satu kali. Nomor dan tanggal materi akan dicatat secara otomatis."));

        title.setPlaceholder("Contoh: Java Collections");
        title.setRequiredIndicatorVisible(true);
        title.setMaxLength(MateriUseCase.MAX_TITLE);
        InputIds.setInnerInputId(title, "materi-title");
        course.setPlaceholder("Contoh: Pemrograman Berorientasi Objek");
        jenis.setLabel("Jenis materi");
        jenis.setItems(MateriJenis.values());
        jenis.setItemLabelGenerator(j -> j == MateriJenis.PDF ? "PDF (unggah berkas)" : "Catatan (ketik langsung)");
        jenis.setValue(MateriJenis.PDF);
        Div pdfLabel = new Div();
        pdfLabel.add(Ui.muted("Berkas materi (PDF, maksimal 20 MB)"));
        pdfBox.removeAll();
        pdfBox.add(pdfLabel, pdfUpload);
        content.setMinHeight("12rem");
        content.setVisible(false);
        note.setMinHeight("5rem");
        for (var field : new com.vaadin.flow.component.HasSize[]{title, course, jenis, content, note, pdfBox}) {
            field.setWidthFull();
        }
        jenis.addValueChangeListener(e -> {
            boolean pdf = e.getValue() == MateriJenis.PDF;
            pdfBox.setVisible(pdf);
            content.setVisible(!pdf);
        });

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.setId("materi-save");
        save.addClickListener(e -> saveMateri());
        Button cancel = new Button("Batal", e -> UI.getCurrent().navigate(MateriListView.class));
        cancel.addClassName("ghost");
        Div actions = new Div(cancel, save);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("margin-top", "0.6rem");

        PageCard form = new PageCard(Ui.caption("MATERI BARU"), title, course, jenis, pdfBox, content, note,
                Ui.mutedParagraph("Materi ini hanya dapat diakses oleh akunmu."), progress, actions);
        form.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.9rem");

        Div side = Ui.sideCard(new H3("Rapi sejak awal."),
                Ui.kv("Nomor berikutnya", presenter.materiNumber(materiUseCase.nextNumber()), true),
                Ui.kv("Tanggal penyimpanan", presenter.formatDate(LocalDate.now()), false),
                Ui.mutedParagraph("Keduanya dibuat saat materi disimpan."));
        add(Ui.cols(form, side));
    }

    private void saveMateri() {
        progress.setVisible(true);
        save.setEnabled(false);
        String stored = null;
        try {
            Materi saved;
            if (jenis.getValue() == MateriJenis.PDF) {
                if (!pdfUpload.hasFile()) {
                    throw new ValidationException("Pilih berkas PDF (maksimal 20 MB)");
                }
                byte[] data = pdfUpload.data();
                stored = materiStorage.store(data);
                saved = materiUseCase.addPdf(userId, title.getValue(), course.getValue(), note.getValue(), stored, data);
            } else {
                saved = materiUseCase.addNote(userId, title.getValue(), course.getValue(), note.getValue(), content.getValue());
            }
            UI.getCurrent().navigate(MateriDetailView.class, saved.id(), QueryParameters.of("baru", "1"));
        } catch (ValidationException ex) {
            materiStorage.delete(stored);
            Notices.error(ex.getMessage());
        } catch (IOException ex) {
            materiStorage.delete(stored);
            Notices.error("Berkas gagal disimpan: " + ex.getMessage());
        } finally {
            progress.setVisible(false);
            save.setEnabled(true);
        }
    }
}
