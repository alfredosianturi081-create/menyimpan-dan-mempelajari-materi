package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.domain.ai.AiUnavailableException;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.AiRequest;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kuis;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.DomainException;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.progressbar.ProgressBar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CompletableFuture;

/**
 * Menjalankan pembuatan soal oleh AI di thread latar belakang agar halaman tidak membeku
 * (bisa puluhan detik). Hasilnya dikirim ke tampilan lewat server push ({@code @Push}).
 * Bila AI gagal, pengguna dibawa ke layar "AI tidak tersedia" dengan pilihan jalur manual.
 */
final class AiLauncher {

    /** Permintaan yang gagal, disimpan di sesi agar tombol "Coba lagi" dapat mengulanginya. */
    record Failure(AiRequest request, String message) {
    }

    private static final Logger LOG = LoggerFactory.getLogger(AiLauncher.class);
    private static final ExecutorService POOL = Executors.newVirtualThreadPerTaskExecutor();

    private AiLauncher() {
    }

    /** @param busy dipanggil true saat AI mulai bekerja dan false saat selesai (boleh null) */
    static void run(UI ui, KuisUseCase kuisUseCase, int userId, AiRequest request, Button button, String idleLabel,
                    ProgressBar progress, Consumer<Boolean> busy) {
        if (busy != null) {
            busy.accept(true);
        }
        button.setEnabled(false);
        button.setText("AI sedang menyusun soal…");
        progress.setVisible(true);
        CompletableFuture.supplyAsync(() -> {
            try {
                return kuisUseCase.generateAi(userId, request);
            } catch (DomainException e) {
                throw new CompletionException(e);
            }
        }, POOL).whenComplete((kuis, error) -> ui.access(() -> {
            button.setEnabled(true);
            button.setText(idleLabel);
            progress.setVisible(false);
            if (busy != null) {
                busy.accept(false);
            }
            if (error == null) {
                finish(ui, kuis);
            } else {
                fail(ui, request, error instanceof CompletionException && error.getCause() != null ? error.getCause() : error);
            }
        }));
    }

    private static void finish(UI ui, Kuis kuis) {
        Notices.success("Soal sudah siap. Selamat belajar!");
        ui.navigate(KuisKerjakanView.class, kuis.id());
    }

    private static void fail(UI ui, AiRequest request, Throwable cause) {
        if (cause instanceof AiUnavailableException) {
            ui.getSession().setAttribute(Failure.class, new Failure(request, cause.getMessage()));
            ui.navigate(AiGagalView.class);
        } else if (cause instanceof DomainException) {
            Notices.error(cause.getMessage());
        } else {
            LOG.error("Pembuatan soal gagal tak terduga", cause);
            ui.getSession().setAttribute(Failure.class, new Failure(request, "Terjadi kesalahan tak terduga"));
            ui.navigate(AiGagalView.class);
        }
    }
}
