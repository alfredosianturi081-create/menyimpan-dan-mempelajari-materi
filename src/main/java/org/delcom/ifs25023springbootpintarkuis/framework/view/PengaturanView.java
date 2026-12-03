package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.FileStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Maskot;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Profil;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Tema;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.framework.auth.AuthSession;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.RegistrasiUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.UserUseCase;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Pengaturan (desain 14, 28, 36): profil, preferensi belajar, tampilan terang/gelap, dan nomor HP. */
@Route(value = "pengaturan", layout = MainLayout.class)
@PageTitle("Pengaturan")
public class PengaturanView extends PageView {

    private final UserUseCase userUseCase;
    private final PengaturanUseCase pengaturanUseCase;
    private final RegistrasiUseCase registrasiUseCase;
    private final PintarKuisPresenter presenter;
    private final FileStorage fileStorage;

    private final Avatar avatar = new Avatar();
    private final TextField fullName = new TextField("Nama lengkap");
    private final EmailField email = new EmailField("Alamat email");
    private final Select<Integer> target = new Select<>();
    private final Select<String> language = new Select<>();
    private final PasswordField newPassword = new PasswordField("Kata sandi baru (opsional)");
    private final PasswordField confirmPassword = new PasswordField("Ulangi kata sandi baru");
    private final ImageUploadField photoUpload = new ImageUploadField("Pilih foto", "Seret foto profil ke sini (PNG/JPG, maks. 5 MB)");
    private final Button removePhoto = new Button("Hapus foto", VaadinIcon.TRASH.create());
    private final ProgressBar progress = DialogSupport.hiddenProgress();
    private final Button save = new Button("Simpan pengaturan");
    private final Map<Tema, Button> themeButtons = new EnumMap<>(Tema.class);
    private final Div savedBanner = new Div();
    private final Map<Maskot, Button> maskotButtons = new EnumMap<>(Maskot.class);
    private final Div companionPreview = new Div();
    private Maskot chosenMaskot = Maskot.KUCING;
    private boolean chosenAnimation = true;
    private Suasana previewMood = Suasana.SENANG;
    private User user;
    private Tema theme = Tema.TERANG;

    public PengaturanView(IUserRepository userRepository, UserUseCase userUseCase, PengaturanUseCase pengaturanUseCase,
                          RegistrasiUseCase registrasiUseCase, PintarKuisPresenter presenter, FileStorage fileStorage) {
        super(userRepository);
        this.userUseCase = userUseCase;
        this.pengaturanUseCase = pengaturanUseCase;
        this.registrasiUseCase = registrasiUseCase;
        this.presenter = presenter;
        this.fileStorage = fileStorage;
    }

    @Override
    protected void onUser(User current) {
        removeAll();
        this.user = current;
        Pengaturan settings = pengaturanUseCase.get(current.getId());
        theme = settings.tema();
        chosenMaskot = settings.maskot();
        chosenAnimation = settings.animasi();
        previewMood = Suasana.SENANG;

        add(Ui.heading("Ruang belajar, sesuai kebutuhanmu.", "Kelola profil dan preferensi belajar."));
        savedBanner.removeAll();
        savedBanner.setVisible(false);
        add(savedBanner);

        avatar.addThemeVariants(AvatarVariant.LUMO_XLARGE);
        avatar.setName(current.getFullName());
        avatar.setImage(FileStorage.publicUrl(current.getPhotoPath()));
        Span name = new Span(current.getFullName());
        name.addClassName("profile-name");
        Span meta = new Span("@" + current.getUsername() + " · " + presenter.roleLabel(current.getRole()));
        meta.addClassName("profile-meta");
        HorizontalLayout head = new HorizontalLayout(avatar, new Div(name, new Div(), meta));
        head.setAlignItems(FlexComponent.Alignment.CENTER);

        fullName.setValue(current.getFullName());
        email.setValue(settings.email());
        email.setPlaceholder("nama@kampus.ac.id");
        target.setLabel("Target kuis mingguan");
        target.setItems(1, 2, 3, 4, 5, 7, 10, 14, 20);
        target.setItemLabelGenerator(n -> n + " kuis per minggu");
        target.setValue(target.getListDataView().contains(settings.targetMingguan()) ? settings.targetMingguan() : 5);
        language.setLabel("Bahasa aplikasi");
        language.setItems("Bahasa Indonesia");
        language.setValue("Bahasa Indonesia");
        language.setEnabled(false);
        newPassword.setHelperText("Kosongkan jika tidak ingin mengganti kata sandi");
        for (var f : new com.vaadin.flow.component.HasSize[]{fullName, email, target, language, newPassword, confirmPassword}) {
            f.setWidthFull();
        }
        removePhoto.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        removePhoto.setVisible(current.hasPhoto());
        removePhoto.addClickListener(e -> deletePhoto());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.setId("settings-save");
        save.addClickListener(e -> saveAll());

        Div profileGrid = new Div(fullName, email);
        profileGrid.addClassName("form-grid");
        Div prefGrid = new Div(target, language);
        prefGrid.addClassName("form-grid");
        Div passGrid = new Div(newPassword, confirmPassword);
        passGrid.addClassName("form-grid");
        PageCard form = new PageCard(Ui.caption("PROFIL AKUN"), head, profileGrid, photoUpload, removePhoto,
                Ui.caption("PREFERENSI BELAJAR"), prefGrid, Ui.caption("KEAMANAN"), passGrid, progress, save);
        form.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.9rem");

        Div side = new Div(privacyCard(), themeCard(), companionCard(), phoneCard(current));
        side.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "1rem");
        add(Ui.cols(form, side));
    }

    private Div privacyCard() {
        return Ui.sideCard(new H3("Materi pribadi, tetap pribadi."),
                Ui.mutedParagraph("Hanya akunmu yang dapat mengakses materi dan riwayat belajarmu."));
    }

    private PageCard themeCard() {
        Div row = new Div();
        row.addClassName("theme-row");
        for (Tema t : Tema.values()) {
            Button b = new Button(t.label(), e -> chooseTheme(t));
            b.addClassNames("chip-btn", "theme-choice");
            themeButtons.put(t, b);
            row.add(b);
        }
        markTheme();
        return new PageCard(new H3("Tampilan aplikasi"), Ui.mutedParagraph("Pilih suasana belajar yang nyaman."), row);
    }

    /** Teman belajar: pilih karakter, hidupkan/matikan animasi, dan coba ekspresinya. Tersimpan langsung. */
    private PageCard companionCard() {
        Div choices = new Div();
        choices.addClassName("maskot-choices");
        maskotButtons.clear();
        for (Maskot m : Maskot.values()) {
            Button b = new Button(m.label(), e -> chooseCompanion(m));
            b.addClassName("chip-btn");
            maskotButtons.put(m, b);
            choices.add(b);
        }
        Checkbox animation = new Checkbox("Gerakkan teman belajar");
        animation.setValue(chosenAnimation);
        animation.addValueChangeListener(e -> {
            chosenAnimation = e.getValue();
            saveCompanion("Animasi " + (chosenAnimation ? "dihidupkan" : "dimatikan"));
        });
        Button mood = new Button("Coba ekspresi lain", e -> {
            Suasana[] moods = {Suasana.SENANG, Suasana.SELEBRASI, Suasana.SEMANGAT, Suasana.GIGIH, Suasana.BERPIKIR};
            previewMood = moods[(java.util.Arrays.asList(moods).indexOf(previewMood) + 1) % moods.length];
            redrawCompanion();
        });
        mood.addClassName("ghost");
        companionPreview.addClassName("companion");
        redrawCompanion();
        return new PageCard(new H3("Teman belajar"),
                Ui.mutedParagraph("Pilih teman yang menemanimu di dashboard, saat mengerjakan kuis, dan di hasil kuis."),
                companionPreview, choices, animation, mood);
    }

    private void chooseCompanion(Maskot maskot) {
        chosenMaskot = maskot;
        redrawCompanion();
        saveCompanion(maskot == Maskot.TANPA ? "Teman belajar dimatikan" : "Temanmu sekarang " + maskot.label());
    }

    private void saveCompanion(String message) {
        pengaturanUseCase.saveCompanion(user.getId(), chosenMaskot, chosenAnimation);
        Notices.success(message);
    }

    private void redrawCompanion() {
        companionPreview.removeAll();
        if (chosenMaskot == Maskot.TANPA) {
            companionPreview.add(Ui.muted("Teman belajar tidak ditampilkan."));
        } else {
            companionPreview.add(MaskotArt.image(chosenMaskot, previewMood, chosenAnimation, 150));
        }
        maskotButtons.forEach((m, b) -> b.getClassNames().set("on", m == chosenMaskot));
    }

    private PageCard phoneCard(User current) {
        Optional<Profil> profil = registrasiUseCase.profileOf(current.getId());
        PageCard card = new PageCard(new H3("Nomor HP"));
        if (profil.isPresent()) {
            Span phone = new Span(RegistrasiUseCase.maskPhone(profil.get().phone()));
            phone.getStyle().set("font-weight", "700").set("font-size", "1.1rem");
            card.add(phone, Ui.mutedParagraph("Nomor ini dipakai untuk masuk ke akunmu."));
        } else {
            card.add(Ui.mutedParagraph("Akun ini belum memiliki nomor HP. Kamu tetap bisa masuk dengan nama pengguna."));
        }
        return card;
    }

    private void markTheme() {
        themeButtons.forEach((t, b) -> b.getClassNames().set("on", t == theme));
    }

    private void chooseTheme(Tema chosen) {
        theme = chosen;
        pengaturanUseCase.saveTheme(user.getId(), chosen);
        ThemeSupport.apply(chosen);
        markTheme();
        Notices.success("Tampilan " + chosen.label().toLowerCase() + " dipakai");
    }

    private void saveAll() {
        if (!newPassword.getValue().equals(confirmPassword.getValue())) {
            Notices.error("Konfirmasi kata sandi tidak sama");
            return;
        }
        progress.setVisible(true);
        save.setEnabled(false);
        String newPhoto = null;
        try {
            if (!newPassword.getValue().isEmpty()) {
                RegistrasiUseCase.validatePassword(newPassword.getValue());
            }
            if (email.isInvalid()) {
                throw new ValidationException("Format alamat email belum benar");
            }
            String oldPhoto = user.getPhotoPath();
            if (photoUpload.hasFile()) {
                newPhoto = photoUpload.store(fileStorage);
            }
            userUseCase.updateProfile(user.getId(), fullName.getValue(), newPassword.getValue());
            pengaturanUseCase.save(user.getId(), email.getValue(), target.getValue(), theme);
            if (newPhoto != null) {
                userUseCase.updatePhoto(user.getId(), newPhoto);
                fileStorage.delete(oldPhoto);
            }
            newPassword.clear();
            confirmPassword.clear();
            photoUpload.clear();
            refreshLayoutAndShow("Pengaturan berhasil disimpan.");
        } catch (ValidationException ex) {
            fileStorage.delete(newPhoto);
            Notices.error(ex.getMessage());
        } catch (EntityNotFoundException ex) {
            fileStorage.delete(newPhoto);
            Notices.error(ex.getMessage());
        } catch (IOException ex) {
            Notices.error("Foto gagal disimpan: " + ex.getMessage());
        } finally {
            progress.setVisible(false);
            save.setEnabled(true);
        }
    }

    private void deletePhoto() {
        try {
            String old = user.getPhotoPath();
            userUseCase.updatePhoto(user.getId(), null);
            fileStorage.delete(old);
            refreshLayoutAndShow("Foto profil dihapus.");
        } catch (EntityNotFoundException ex) {
            Notices.error(ex.getMessage());
        }
    }

    /** Menyegarkan drawer/avatar di MainLayout, memuat ulang halaman ini, lalu menampilkan pesan berhasil. */
    private void refreshLayoutAndShow(String message) {
        getParent().filter(MainLayout.class::isInstance).map(MainLayout.class::cast).ifPresent(MainLayout::refreshUser);
        AuthSession.currentUser(userRepository).ifPresent(this::onUser);
        savedBanner.add(Ui.banner(message));
        savedBanner.setVisible(true);
    }
}
