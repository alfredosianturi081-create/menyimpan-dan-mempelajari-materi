package org.delcom.ifs25023springbootpintarkuis;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Titik masuk aplikasi PintarKuis. {@code .env} dimuat lebih dulu agar placeholder di application.yaml terisi.
 * {@code @Push} dipakai agar pembuatan soal oleh AI (bisa puluhan detik) berjalan di latar belakang
 * tanpa membekukan halaman.
 */
@SpringBootApplication
@Push
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
@Meta(name = "description", content = "PintarKuis: simpan materi sekali, lalu berlatih lewat kuis berkali-kali.")
@PWA(name = "PintarKuis", shortName = "PintarKuis", iconPath = "icons/icon.png")
public class App implements AppShellConfigurator {

    public static void main(String[] args) throws Exception {
        DotEnv.load();
        System.setProperty("java.awt.headless", "true");   // CAPTCHA gambar dibuat tanpa layar
        SpringApplication.run(App.class, args);
    }
}
