package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kuis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Editor soal manual (desain 10): buat kuis baru (?materi=ID) atau sunting kuis yang sudah ada (/kuis-editor/ID). */
@Route(value = "kuis-editor", layout = MainLayout.class)
@PageTitle("Editor soal")
public class KuisEditorView extends PageView implements HasUrlParameter<Integer> {

    private final KuisUseCase kuisUseCase;
    private final MateriUseCase materiUseCase;
    private final PintarKuisPresenter presenter;

    private Integer kuisId;
    private Integer materiParam;
    private final List<SoalEditor> editors = new ArrayList<>();
    private final Div editorBox = new Div();
    private final Button save = new Button();
    private int userId;

    public KuisEditorView(IUserRepository userRepository, KuisUseCase kuisUseCase, MateriUseCase materiUseCase,
                          PintarKuisPresenter presenter) {
        super(userRepository);
        this.kuisUseCase = kuisUseCase;
        this.materiUseCase = materiUseCase;
        this.presenter = presenter;
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer parameter) {
        this.kuisId = parameter;
        Map<String, List<String>> q = event.getLocation().getQueryParameters().getParameters();
        this.materiParam = null;
        if (q.containsKey("materi")) {
            try {
                this.materiParam = Integer.valueOf(q.get("materi").get(0));
            } catch (NumberFormatException ignored) {
                // abaikan parameter yang rusak
            }
        }
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        editors.clear();
        editorBox.removeAll();
        userId = user.getId();
        List<MateriItem> materi = materiUseCase.list(userId, "", false);
        if (materi.isEmpty()) {
            Button add = new Button("Tambah materi", e -> UI.getCurrent().navigate(MateriAddView.class));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add(Ui.heading("Soal buatanmu, kendalimu.", ""), new PageCard(Ui.mutedParagraph("Simpan materi dulu sebelum membuat kuis."), add));
            return;
        }

        KuisDetail existing = null;
        if (kuisId != null) {
            try {
                existing = kuisUseCase.review(userId, kuisId);
            } catch (EntityNotFoundException ex) {
                fail("Kuis tidak ditemukan", KuisListView.class);
                return;
            }
        }
        Select<MateriItem> pick = new Select<>();
        pick.setLabel("Materi");
        pick.setItems(materi);
        pick.setItemLabelGenerator(i -> presenter.materiNumber(i.materi().id()) + " · " + i.materi().title());
        int wanted = existing != null ? existing.kuis().materiId() : materiParam == null ? materi.get(0).materi().id() : materiParam;
        MateriItem chosen = materi.stream().filter(i -> i.materi().id() == wanted).findFirst().orElse(materi.get(0));
        pick.setValue(chosen);
        pick.setEnabled(existing == null);
        pick.setWidthFull();
        TextField title = new TextField("Judul kuis");
        title.setMaxLength(150);
        title.setValue(existing != null ? existing.kuis().title() : "Kuis " + chosen.materi().title());
        title.setWidthFull();
        final boolean editing = existing != null;
        pick.addValueChangeListener(e -> {
            if (!editing) {
                title.setValue("Kuis " + e.getValue().materi().title());
            }
        });

        add(Ui.heading("Soal buatanmu, kendalimu.", "Editor manual · " + chosen.materi().title()));
        Div top = new Div(pick, title);
        top.addClassName("form-grid");
        add(new PageCard(top));

        editorBox.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "1rem").set("width", "100%");
        add(editorBox);
        if (existing != null) {
            existing.soal().forEach(this::addEditor);
        } else {
            addEditor(null);
        }

        Button more = new Button("+ Tambah soal", e -> addEditor(null));
        more.addClassName("ghost");
        save.setId("editor-save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> saveQuiz(pick.getValue().materi().id(), title.getValue()));
        Button cancel = new Button("Batal", e -> UI.getCurrent().navigate(KuisListView.class));
        cancel.addClassName("ghost");
        Div actions = new Div(more, cancel, save);
        actions.getStyle().set("display", "flex").set("gap", "0.8rem").set("flex-wrap", "wrap");
        add(actions);
        updateSaveLabel();
    }

    private void addEditor(Soal soal) {
        SoalEditor editor = new SoalEditor(soal, this::removeEditor);
        editors.add(editor);
        editorBox.add(editor);
        refreshNumbers();
    }

    private void removeEditor(SoalEditor editor) {
        if (editors.size() <= 1) {
            Notices.error("Kuis minimal memiliki satu soal");
            return;
        }
        editors.remove(editor);
        editorBox.remove(editor);
        refreshNumbers();
    }

    private void refreshNumbers() {
        for (int i = 0; i < editors.size(); i++) {
            editors.get(i).setNumber(i + 1);
        }
        updateSaveLabel();
    }

    private void updateSaveLabel() {
        save.setText("Simpan & tinjau " + editors.size() + " soal");
    }

    private void saveQuiz(int materiId, String title) {
        try {
            List<Soal> soal = new ArrayList<>();
            for (SoalEditor editor : editors) {
                soal.add(editor.toSoal());
            }
            Kuis kuis = kuisId == null ? kuisUseCase.createManual(userId, materiId, title, soal) : null;
            if (kuisId != null) {
                kuisUseCase.update(userId, kuisId, title, soal);
            }
            int id = kuis != null ? kuis.id() : kuisId;
            UI.getCurrent().navigate(KuisTinjauView.class, id);
        } catch (ValidationException ex) {
            Notices.error(ex.getMessage());
        } catch (EntityNotFoundException ex) {
            Notices.error(ex.getMessage());
        }
    }

    /** Satu soal: pertanyaan, 4 pilihan (atau lebih bila soal AI), kunci jawaban, topik, dan pembahasan. */
    private static final class SoalEditor extends PageCard {
        private final Span heading = new Span();
        private final TextArea question = new TextArea("Pertanyaan");
        private final List<TextField> options = new ArrayList<>();
        private final RadioButtonGroup<Integer> key = new RadioButtonGroup<>("Kunci jawaban");
        private final TextField topic = new TextField("Topik (opsional)");
        private final TextArea explanation = new TextArea("Pembahasan (opsional)");
        private final String reference;

        SoalEditor(Soal soal, java.util.function.Consumer<SoalEditor> onRemove) {
            this.reference = soal == null ? "" : soal.rujukan();
            heading.addClassName("caption");
            Button remove = new Button("Hapus soal", e -> onRemove.accept(this));
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            Div head = new Div(heading, remove);
            head.addClassName("soal-head");

            question.setWidthFull();
            question.setMinHeight("5rem");
            question.setMaxLength(2000);
            int count = Math.max(4, soal == null ? 4 : soal.opsi().size());
            Div optionBox = new Div();
            optionBox.addClassName("form-grid");
            for (int i = 0; i < count; i++) {
                TextField option = new TextField("Pilihan " + (char) ('A' + i));
                option.setWidthFull();
                option.setMaxLength(500);
                options.add(option);
                optionBox.add(option);
            }
            List<Integer> indexes = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                indexes.add(i);
            }
            key.setItems(indexes);
            key.setItemLabelGenerator(i -> String.valueOf((char) ('A' + i)));
            key.setValue(0);
            topic.setWidthFull();
            explanation.setWidthFull();
            explanation.setMinHeight("4rem");
            if (soal != null) {
                question.setValue(soal.pertanyaan());
                for (int i = 0; i < soal.opsi().size(); i++) {
                    options.get(i).setValue(soal.opsi().get(i));
                }
                key.setValue(soal.kunci());
                topic.setValue(soal.topik());
                explanation.setValue(soal.pembahasan());
            }
            getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.8rem");
            add(head, question, optionBox, key, topic, explanation);
        }

        void setNumber(int number) {
            heading.setText("SOAL " + number);
        }

        Soal toSoal() {
            List<String> texts = new ArrayList<>();
            options.forEach(o -> texts.add(o.getValue()));
            // pilihan kosong di ujung (mis. soal baru hanya butuh 2-4 pilihan) dibuang dulu
            while (texts.size() > 2 && texts.get(texts.size() - 1).isBlank() && key.getValue() != texts.size() - 1) {
                texts.remove(texts.size() - 1);
            }
            return new Soal(question.getValue(), texts, key.getValue() == null ? -1 : key.getValue(),
                    topic.getValue(), explanation.getValue(), reference);
        }
    }
}
