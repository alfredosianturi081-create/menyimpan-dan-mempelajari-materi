package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.framework.auth.AuthSession;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Kerangka dasar halaman di dalam {@link MainLayout}. Isi halaman dibangun ulang setiap kali halaman
 * ditampilkan (onAttach) untuk pengguna yang sedang login, sehingga data selalu terbaru.
 */
public abstract class PageView extends VerticalLayout {

    protected final IUserRepository userRepository;

    protected PageView(IUserRepository userRepository) {
        this.userRepository = userRepository;
        setPadding(true);
        setSpacing(true);
        addClassName("page");
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        AuthSession.currentUser(userRepository).ifPresent(this::onUser);
    }

    /** Membangun isi halaman untuk pengguna yang sedang login. */
    protected abstract void onUser(User user);

    /** Menampilkan galat lalu mengalihkan ke halaman lain. */
    protected void fail(String message, Class<? extends Component> target) {
        Notices.error(message);
        UI.getCurrent().navigate(target);
    }
}
