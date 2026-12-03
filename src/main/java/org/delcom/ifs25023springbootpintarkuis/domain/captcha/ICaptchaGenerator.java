package org.delcom.ifs25023springbootpintarkuis.domain.captcha;

/** Port pembuat CAPTCHA gambar. Implementasinya ada di layer adapter. */
public interface ICaptchaGenerator {

    /** Membuat teks acak beserta gambar PNG-nya. */
    Captcha generate();

    /** @param answer teks yang benar (disimpan di server, tidak pernah dikirim ke browser) */
    record Captcha(String answer, byte[] png) {
    }
}
