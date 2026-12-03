package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisSumber;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Kuis saya (desain 07): draf yang perlu ditinjau dan latihan yang siap dikerjakan. */
@Route(value = "kuis", layout = MainLayout.class)
@PageTitle("Kuis saya")
public class KuisListView extends PageView {

    private enum Filter { SEMUA, DRAF, SIAP }

    private final KuisUseCase kuisUseCase;
    private final PintarKuisPresenter presenter;
    private Filter filter = Filter.SEMUA;
    private int userId;

    public KuisListView(IUserRepository userRepository, KuisUseCase kuisUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.kuisUseCase = kuisUseCase;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        userId = user.getId();
        build();
    }

    private void build() {
        removeAll();
        List<KuisItem> all = kuisUseCase.list(userId);
        long drafts = all.stream().filter(i -> i.kuis().status() == KuisStatus.DRAF).count();
        long ready = all.size() - drafts;

        Button create = new Button("+ Buat kuis AI", e -> UI.getCurrent().navigate(KuisAiView.class));
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(Ui.headerRow(Ui.heading("Latihan yang siap kamu taklukkan.",
                "Kumpulan kuis dari materi pribadimu. Lanjutkan draf atau mulai latihan baru."), create));

        Div tabs = new Div(chip("Semua kuis  " + all.size(), Filter.SEMUA), chip(drafts + " draf siap ditinjau", Filter.DRAF),
                chip(ready + " latihan siap dikerjakan", Filter.SIAP));
        tabs.addClassName("tabs-row");
        add(tabs);

        List<KuisItem> shown = all.stream().filter(i -> switch (filter) {
            case SEMUA -> true;
            case DRAF -> i.kuis().status() == KuisStatus.DRAF;
            case SIAP -> i.kuis().status() == KuisStatus.SIAP;
        }).toList();
        if (shown.isEmpty()) {
            Span empty = new Span("Belum ada kuis. Buat kuis pertamamu dari materi yang tersimpan.");
            empty.addClassName("empty-state");
            add(new PageCard(empty));
        } else {
            Div grid = new Div();
            grid.addClassName("kuis-grid");
            shown.forEach(item -> grid.add(card(item)));
            add(grid);
        }

        Button history = new Button("Buka riwayat kuis", e -> UI.getCurrent().navigate(RiwayatView.class));
        history.addClassName("ghost");
        PageCard footer = new PageCard(new H3("Mau mengulang latihan sebelumnya?"),
                Ui.mutedParagraph("Buka riwayat untuk melihat skor dan pembahasan dari kuis yang sudah dikerjakan."), history);
        footer.addClassName("tint");
        add(footer);
    }

    private Button chip(String label, Filter value) {
        Button b = new Button(label, e -> {
            filter = value;
            build();
        });
        b.addClassName("chip-btn");
        b.getClassNames().set("on", filter == value);
        return b;
    }

    private PageCard card(KuisItem item) {
        boolean draft = item.kuis().status() == KuisStatus.DRAF;
        boolean ai = item.kuis().sumber() == KuisSumber.AI;
        Span tag = new Span(presenter.statusLabel(item.kuis().status(), item.kuis().sumber()));
        tag.addClassName("status-tag");
        tag.getClassNames().set("warn", draft);
        Span title = new Span(item.kuis().title());
        title.getStyle().set("font-weight", "700").set("font-size", "1.05rem").set("margin-top", "0.3rem");
        Div body = new Div(tag, title,
                Ui.mutedParagraph(presenter.materiNumber(item.kuis().materiId()) + " · " + item.materiTitle()),
                Ui.mutedParagraph(item.soalCount() + " soal · " + presenter.sourceLabel(item.kuis().status(), item.kuis().sumber())),
                Ui.mutedParagraph("Diperbarui " + presenter.formatDate(item.kuis().updatedAt().toLocalDate())));
        body.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.25rem");

        Button open = new Button(!draft ? "Mulai kuis" : ai ? "Tinjau draf" : "Lanjutkan editor", e -> {
            int id = item.kuis().id();
            if (!draft) {
                UI.getCurrent().navigate(KuisKerjakanView.class, id);
            } else if (ai) {
                UI.getCurrent().navigate(KuisTinjauView.class, id);
            } else {
                UI.getCurrent().navigate(KuisEditorView.class, id);
            }
        });
        open.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Hapus", e -> confirmDelete(item));
        delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
        Div actions = new Div(open, delete);
        actions.addClassName("actions");

        PageCard card = new PageCard(body, actions);
        card.addClassName("kuis-card");
        return card;
    }

    private void confirmDelete(KuisItem item) {
        Dialog dialog = new Dialog();
        Paragraph warn = new Paragraph("Kuis ini beserta riwayat pengerjaannya akan dihapus permanen.");
        Paragraph name = new Paragraph(item.kuis().title());
        name.addClassName("delete-detail");
        Button cancel = new Button("Batal", e -> dialog.close());
        cancel.addClassName("ghost");
        Button confirm = new Button("Hapus", e -> {
            try {
                kuisUseCase.delete(userId, item.kuis().id());
                dialog.close();
                Notices.success("Kuis dihapus");
                build();
            } catch (EntityNotFoundException ex) {
                Notices.error("Kuis tidak ditemukan");
            }
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        DialogSupport.compose(dialog, "Hapus kuis", "Tidak dapat dibatalkan", new Div(warn, name), cancel, confirm);
        dialog.open();
    }
}
