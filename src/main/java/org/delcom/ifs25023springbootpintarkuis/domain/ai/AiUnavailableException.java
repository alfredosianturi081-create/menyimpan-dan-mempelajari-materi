package org.delcom.ifs25023springbootpintarkuis.domain.ai;

import org.delcom.ifs25023springbootpintarkuis.domain.exception.DomainException;

/** Layanan AI tidak dapat dipakai (gagal terhubung, galat, atau hasilnya tidak valid). */
public class AiUnavailableException extends DomainException {
    public AiUnavailableException(String message) {
        super(message);
    }

    public AiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
