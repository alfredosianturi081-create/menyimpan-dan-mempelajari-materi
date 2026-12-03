package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.captcha.CaptchaChallenge;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Gender;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kebutuhan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RegistrationForm;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.framework.auth.AuthSession;
import org.delcom.ifs25023springbootpintarkuis.usecase.RegistrasiUseCase;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Base64;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Daftar akun (desain 32), satu langkah: isi data, jawab CAPTCHA gambar, langsung masuk. Tanpa verifikasi OTP. */
@Route("register")
@PageTitle("Daftar akun")
public class RegisterView extends Main implements BeforeEnterObserver {

    private final RegistrasiUseCase registrasiUseCase;
    private final IUserRepository userRepository;

    private final TextField username = new TextField("Nama pengguna");
    private final TextField fullName = new TextField("Nama lengkap");
    private final IntegerField age = new IntegerField("Umur");
    private final Select<Gender> gender = new Select<>();
    private final TextField phone = new TextField("Nomor HP");
    private final PasswordField password = new PasswordField("Kata sandi");
    private final Map<Kebutuhan, Checkbox> needBoxes = new EnumMap<>(Kebutuhan.class);
    private final Image captchaImage = new Image();
    private final TextField captchaAnswer = new TextField("Ketik huruf pada gambar");
    private final ProgressBar progress = DialogSupport.hiddenProgress();
    private final Button submit = new Button("Daftar sekarang  →");
    private CaptchaChallenge captcha;

    public RegisterView(RegistrasiUseCase registrasiUseCase, IUserRepository userRepository) {
        this.registrasiUseCase = registrasiUseCase;
        this.userRepository = userRepository;

        Span ask = new Span("Sudah punya akun?");
        Button login = new Button("Masuk", event -> UI.getCurrent().navigate(LoginView.class));
        Div topRight = new Div(ask, login);
        topRight.getStyle().set("display", "flex").set("align-items", "center").set("gap", "1rem");

        getStyle().set("display", "contents");
        add(AuthShell.page(buildForm(), topRight));
        refreshCaptcha();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            event.forwardTo(DashboardView.class);
        }
    }

    private Div buildForm() {
        Span eyebrow = new Span("MULAI PERJALANANMU");
        eyebrow.addClassName("auth-eyebrow");
        H1 title = new H1("Buat akun belajarmu");
        title.addClassName("auth-title");
        Paragraph sub = new Paragraph("Daftar sekali, mulai belajar dengan caramu sendiri.");
        sub.addClassName("auth-sub");

        InputIds.setInnerInputId(username, "register-username");
        username.setPlaceholder("nadiaputri");
        username.setValueChangeMode(ValueChangeMode.EAGER);
        InputIds.setInnerInputId(fullName, "register-fullname");
        fullName.setPlaceholder("Nadia Putri");
        age.setPlaceholder("20");
        age.setSuffixComponent(new Span("tahun"));
        age.setMin(RegistrasiUseCase.MIN_AGE);
        age.setMax(RegistrasiUseCase.MAX_AGE);
        age.setStepButtonsVisible(false);
        gender.setLabel("Gender");
        gender.setItems(Gender.values());
        gender.setItemLabelGenerator(Gender::label);
        gender.setPlaceholder("Pilih gender");
        InputIds.setInnerInputId(phone, "register-phone");
        phone.setPlaceholder("+62 812 3456 7890");
        phone.setHelperText("Dipakai untuk masuk ke akunmu.");
        InputIds.setInnerInputId(password, "register-password");
        password.setHelperText("Minimal " + RegistrasiUseCase.MIN_PASSWORD_LENGTH + " karakter, gunakan huruf dan angka.");

        Div grid = new Div(username, fullName, age, gender, phone, password);
        grid.addClassName("form-grid");
        phone.addClassName("wide");
        password.addClassName("wide");
        for (HasSize field : new HasSize[]{username, fullName, age, gender, phone, password}) {
            field.setWidthFull();
        }

        Span needsLabel = new Span("Kebutuhan aplikasi");
        needsLabel.getStyle().set("font-weight", "600").set("font-size", "0.85rem");
        Span needsHint = new Span("Bisa pilih lebih dari satu.");
        needsHint.addClassName("auth-note");
        Div needRow = new Div();
        needRow.addClassName("need-row");
        for (Kebutuhan need : Kebutuhan.values()) {
            Checkbox box = new Checkbox(need.label());
            box.setValue(need == Kebutuhan.BELAJAR);
            Div choice = new Div(box);
            choice.addClassName("need-choice");
            choice.getClassNames().set("on", box.getValue());
            box.addValueChangeListener(event -> choice.getClassNames().set("on", event.getValue()));
            needBoxes.put(need, box);
            needRow.add(choice);
        }

        captchaImage.setAlt("Gambar CAPTCHA");
        Button reload = new Button("Ganti gambar", VaadinIcon.REFRESH.create(), e -> refreshCaptcha());
        reload.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Div captchaBox = new Div(captchaImage, reload);
        captchaBox.addClassName("captcha-box");
        InputIds.setInnerInputId(captchaAnswer, "register-captcha");
        captchaAnswer.setWidthFull();
        captchaAnswer.setMaxLength(8);
        captchaAnswer.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.OFF);
        captchaAnswer.setHelperText("Huruf besar atau kecil sama saja. Gambar tidak jelas? Klik Ganti gambar.");

        submit.setId("register-submit");
        submit.addClassName("wide");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(event -> attemptRegister());
        Paragraph note = new Paragraph("Dengan mendaftar, kamu setuju menjaga kerahasiaan akunmu sendiri.");
        note.addClassName("auth-note");

        Div form = new Div(eyebrow, title, sub, grid, needsLabel, needsHint, needRow, captchaBox, captchaAnswer, progress, submit, note);
        form.addClassName("auth-form");
        return form;
    }

    private void refreshCaptcha() {
        captcha = registrasiUseCase.newCaptcha();
        captchaImage.setSrc("data:image/png;base64," + Base64.getEncoder().encodeToString(captcha.png()));
        captchaAnswer.clear();
    }

    private void attemptRegister() {
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            Set<Kebutuhan> needs = EnumSet.noneOf(Kebutuhan.class);
            needBoxes.forEach((need, box) -> {
                if (box.getValue()) {
                    needs.add(need);
                }
            });
            User user = registrasiUseCase.register(new RegistrationForm(username.getValue(), fullName.getValue(),
                    age.getValue(), gender.getValue(), phone.getValue(), password.getValue(), needs),
                    captcha, captchaAnswer.getValue());
            AuthSession.login(user);
            UI.getCurrent().navigate(AkunSiapView.class);
        } catch (ValidationException ex) {
            Notices.error(ex.getMessage());
            refreshCaptcha();   // setiap percobaan menghabiskan soal CAPTCHA, jadi gambar selalu diganti
        } finally {
            progress.setVisible(false);
            submit.setEnabled(true);
        }
    }
}
