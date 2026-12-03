package org.delcom.ifs25023springbootpintarkuis.domain.exception;

/** Checked exception dasar untuk seluruh kegagalan aturan domain aplikasi PintarKuis. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
