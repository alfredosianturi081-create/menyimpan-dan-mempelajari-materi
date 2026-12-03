package org.delcom.ifs25023springbootpintarkuis.adapter.storage;

import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Menyimpan berkas PDF materi di folder MATERI_DIR. Folder ini sengaja terpisah dari UPLOAD_DIR
 * dan tidak dilayani sebagai berkas statis: PDF hanya bisa dibuka lewat aplikasi oleh pemiliknya.
 */
public class MateriStorage {

    public static final long MAX_BYTES = 20L * 1024 * 1024;

    private final Path root;

    public MateriStorage(String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    public Path getRoot() {
        return root;
    }

    public void init() throws IOException {
        Files.createDirectories(root);
    }

    /** Memeriksa ukuran dan tanda tangan "%PDF", lalu menyimpan dengan nama UUID. Mengembalikan nama berkas. */
    public String store(byte[] data) throws ValidationException, IOException {
        if (data == null || data.length == 0) {
            throw new ValidationException("Berkas kosong");
        }
        if (data.length > MAX_BYTES) {
            throw new ValidationException("Ukuran PDF maksimal 20 MB");
        }
        if (data.length < 5 || data[0] != '%' || data[1] != 'P' || data[2] != 'D' || data[3] != 'F') {
            throw new ValidationException("Berkas harus berformat PDF");
        }
        Files.createDirectories(root);
        String name = UUID.randomUUID() + ".pdf";
        Files.write(root.resolve(name), data);
        return name;
    }

    /** Membaca berkas milik pemanggil; null bila tidak ada atau path keluar dari folder. */
    public byte[] read(String name) {
        Path target = resolve(name);
        if (target == null) {
            return null;
        }
        try {
            return Files.exists(target) ? Files.readAllBytes(target) : null;
        } catch (IOException e) {
            return null;
        }
    }

    public boolean delete(String name) {
        Path target = resolve(name);
        if (target == null) {
            return false;
        }
        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    private Path resolve(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        Path target = root.resolve(name).normalize();
        return target.startsWith(root) ? target : null;
    }
}
