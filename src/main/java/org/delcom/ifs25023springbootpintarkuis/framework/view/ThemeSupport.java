package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Tema;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.theme.lumo.Lumo;

/** Menerapkan tampilan terang/gelap pada seluruh halaman (atribut theme="dark" pada elemen akar). */
public final class ThemeSupport {

    private ThemeSupport() {
    }

    public static void apply(Tema tema) {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        if (tema == Tema.GELAP) {
            ui.getElement().getThemeList().add(Lumo.DARK);
        } else {
            ui.getElement().getThemeList().remove(Lumo.DARK);
        }
    }
}
