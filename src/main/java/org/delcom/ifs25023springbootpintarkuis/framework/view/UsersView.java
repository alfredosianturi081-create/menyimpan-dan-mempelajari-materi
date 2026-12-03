package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Role;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Daftar pengguna: khusus admin. */
@Route(value = "pengguna", layout = MainLayout.class)
@PageTitle("Daftar pengguna")
public class UsersView extends PageView {

    private final UserUseCase userUseCase;
    private final PintarKuisPresenter presenter;
    private final Grid<User> grid = new Grid<>();
    private final TextField search = new TextField();

    public UsersView(IUserRepository userRepository, UserUseCase userUseCase, PintarKuisPresenter presenter) {
        super(userRepository);
        this.userUseCase = userUseCase;
        this.presenter = presenter;
    }

    @Override
    protected void onUser(User user) {
        removeAll();
        if (!user.isAdmin()) {
            fail("Halaman ini hanya untuk admin", DashboardView.class);
            return;
        }
        add(Ui.heading("Daftar pengguna.", "Semua akun yang terdaftar di PintarKuis."));
        search.setPlaceholder("Cari nama atau nama pengguna…");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setWidth("min(100%, 28rem)");
        search.addValueChangeListener(e -> refresh());

        GridStyles.apply(grid);
        grid.removeAllColumns();
        grid.addColumn(User::getFullName).setHeader("NAMA").setFlexGrow(1);
        grid.addColumn(u -> "@" + u.getUsername()).setHeader("NAMA PENGGUNA").setAutoWidth(true);
        grid.addComponentColumn(u -> {
            Span badge = new Span(presenter.roleLabel(u.getRole()));
            badge.addClassNames("role-badge", u.getRole() == Role.ADMIN ? "role-admin" : "role-user");
            return badge;
        }).setHeader("PERAN").setAutoWidth(true);
        grid.setAllRowsVisible(true);
        add(new PageCard(search, grid));
        refresh();
    }

    private void refresh() {
        grid.setItems(userUseCase.searchUsers(search.getValue()));
    }
}
