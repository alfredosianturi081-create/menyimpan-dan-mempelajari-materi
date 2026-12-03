package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.framework.auth.AuthSession;
import org.delcom.ifs25023springbootpintarkuis.usecase.RegistrasiUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Halaman masuk (desain 33): nomor HP terverifikasi + kata sandi. Nama pengguna juga diterima (admin/akun lama). */
@Route("login")
@PageTitle("Masuk")
public class LoginView extends Main implements BeforeEnterObserver {

    private final RegistrasiUseCase registrasiUseCase;
    private final IUserRepository userRepository;

    private final TextField phone = new TextField("Nomor HP");
    private final PasswordField password = new PasswordField("Kata sandi");
    private final ProgressBar progress = DialogSupport.hiddenProgress();
    private final Button submit = new Button("Masuk ke ruang belajar  →");

    public LoginView(RegistrasiUseCase registrasiUseCase, IUserRepository userRepository) {
        this.registrasiUseCase = registrasiUseCase;
        this.userRepository = userRepository;

        Span ask = new Span("Baru di PintarKuis?");
        Button register = new Button("Daftar akun", event -> UI.getCurrent().navigate(RegisterView.class));
        Div topRight = new Div(ask, register);
        topRight.getStyle().set("display", "flex").set("align-items", "center").set("gap", "1rem");

        Main page = AuthShell.page(buildForm(), topRight);
        addClassName("auth-host");
        getStyle().set("display", "contents");
        add(page);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            event.forwardTo(DashboardView.class);
        }
    }

    private Div buildForm() {
        Span eyebrow = new Span("SELAMAT DATANG KEMBALI");
        eyebrow.addClassName("auth-eyebrow");
        H1 title = new H1("Lanjutkan langkah belajarmu.");
        title.addClassName("auth-title");
        Paragraph sub = new Paragraph("Masuk dengan nomor HP atau nama penggunamu.");
        sub.addClassName("auth-sub");

        InputIds.setInnerInputId(phone, "login-phone");
        phone.setWidthFull();
        phone.setPlaceholder("+62 812 3456 7890");
        phone.setHelperText("Boleh juga memakai nama pengguna.");
        phone.setAutofocus(true);
        phone.setValueChangeMode(ValueChangeMode.EAGER);
        InputIds.setInnerInputId(password, "login-password");
        password.setWidthFull();
        password.setValueChangeMode(ValueChangeMode.EAGER);

        submit.setId("login-submit");
        submit.addClassName("wide");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(event -> attemptLogin());

        Paragraph hint = new Paragraph("Belum punya akun? Daftar dulu, hanya butuh satu menit.");
        hint.addClassName("auth-note");

        Span boxTitle = new Span("Belajarmu tersimpan dengan aman.");
        boxTitle.getStyle().set("font-weight", "700");
        Paragraph boxText = new Paragraph("Gunakan akun yang sama untuk melanjutkan materi dan kuismu.");
        Div box = new Div(boxTitle, boxText);
        box.addClassName("auth-box");
        box.addClassName("tint");

        Div form = new Div(eyebrow, title, sub, phone, password, hint, progress, submit, box);
        form.addClassName("auth-form");
        return form;
    }

    private void attemptLogin() {
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            User user = registrasiUseCase.login(phone.getValue(), password.getValue());
            AuthSession.login(user);
            UI.getCurrent().navigate(DashboardView.class);
        } catch (ValidationException ex) {
            password.clear();
            Notices.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            submit.setEnabled(true);
        }
    }
}
