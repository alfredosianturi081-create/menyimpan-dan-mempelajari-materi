package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kebutuhan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Profil;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.framework.auth.AuthSession;
import org.delcom.ifs25023springbootpintarkuis.usecase.RegistrasiUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;
import java.util.stream.Collectors;

/** Akun siap (desain 35): ringkasan akun baru setelah mendaftar dan tombol untuk mulai belajar. */
@Route("akun-siap")
@PageTitle("Akun siap")
public class AkunSiapView extends Main implements BeforeEnterObserver {

    private final RegistrasiUseCase registrasiUseCase;
    private final IUserRepository userRepository;

    public AkunSiapView(RegistrasiUseCase registrasiUseCase, IUserRepository userRepository) {
        this.registrasiUseCase = registrasiUseCase;
        this.userRepository = userRepository;
        getStyle().set("display", "contents");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> user = AuthSession.currentUser(userRepository);
        if (user.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        removeAll();
        add(AuthShell.page(buildCard(user.get()), null));
    }

    private Div buildCard(User user) {
        Div mark = new Div(new Span("✓"));
        mark.addClassName("verified-mark");
        Span eyebrow = new Span("SIAP UNTUK BELAJAR");
        eyebrow.addClassName("auth-eyebrow");
        String first = user.getFullName().split("\\s+")[0];
        H1 title = new H1("Akunmu sudah siap, " + first + "!");
        title.addClassName("auth-title");

        Span name = new Span(user.getFullName() + "  ·  @" + user.getUsername());
        name.getStyle().set("font-weight", "700");
        Div summary = new Div(name);
        summary.addClassName("verified-summary");
        Optional<Profil> profil = registrasiUseCase.profileOf(user.getId());
        profil.ifPresent(p -> {
            summary.add(new Span(RegistrasiUseCase.maskPhone(p.phone())));
            String needs = p.needs().stream().map(Kebutuhan::label).collect(Collectors.joining(", "));
            Span purpose = new Span("Tujuan penggunaan: " + needs);
            purpose.addClassName("muted");
            summary.add(purpose);
        });

        Button start = new Button("Mulai belajar  →", e -> UI.getCurrent().navigate(DashboardView.class));
        start.setId("akun-siap-start");
        start.addClassName("wide");
        start.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div form = new Div(mark, eyebrow, title, summary, start);
        form.addClassName("auth-form");
        form.addClassName("verified-card");
        return form;
    }
}
