package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.PasswordHasher;
import org.delcom.ifs25023springbootpintarkuis.domain.captcha.CaptchaChallenge;
import org.delcom.ifs25023springbootpintarkuis.domain.captcha.ICaptchaGenerator;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kebutuhan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Profil;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RegistrationForm;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Role;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.User;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPengaturanRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IProfilRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Use case pendaftaran dan masuk. Pendaftaran satu langkah yang dilindungi CAPTCHA gambar
 * (tanpa verifikasi nomor HP); login memakai nomor HP atau nama pengguna.
 */
public class RegistrasiUseCase {

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MIN_AGE = 10;
    public static final int MAX_AGE = 100;
    public static final Duration CAPTCHA_TTL = Duration.ofMinutes(5);

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.-]{3,50}");
    /** Nomor seluler Indonesia dalam format E.164: +62 8xx dengan total 10-13 digit setelah +62. */
    private static final Pattern PHONE = Pattern.compile("\\+628\\d{7,11}");
    private static final String LOGIN_FAILED = "Nomor HP atau kata sandi salah";

    private final IUserRepository userRepository;
    private final IProfilRepository profilRepository;
    private final IPengaturanRepository pengaturanRepository;
    private final ICaptchaGenerator captchaGenerator;
    private final Clock clock;

    public RegistrasiUseCase(IUserRepository userRepository, IProfilRepository profilRepository,
                             IPengaturanRepository pengaturanRepository, ICaptchaGenerator captchaGenerator) {
        this(userRepository, profilRepository, pengaturanRepository, captchaGenerator, Clock.systemDefaultZone());
    }

    public RegistrasiUseCase(IUserRepository userRepository, IProfilRepository profilRepository,
                             IPengaturanRepository pengaturanRepository, ICaptchaGenerator captchaGenerator, Clock clock) {
        this.userRepository = userRepository;
        this.profilRepository = profilRepository;
        this.pengaturanRepository = pengaturanRepository;
        this.captchaGenerator = captchaGenerator;
        this.clock = clock;
    }

    /** Soal CAPTCHA baru (berlaku {@link #CAPTCHA_TTL}, sekali pakai). */
    public CaptchaChallenge newCaptcha() {
        ICaptchaGenerator.Captcha captcha = captchaGenerator.generate();
        return new CaptchaChallenge(captcha.answer(), captcha.png(), LocalDateTime.now(clock).plus(CAPTCHA_TTL));
    }

    /** Memvalidasi isian dan CAPTCHA, lalu langsung membuat akun beserta profil dan pengaturan awal. */
    public User register(RegistrationForm form, CaptchaChallenge challenge, String captchaAnswer)
            throws ValidationException {
        String username = form.username() == null ? "" : form.username().trim();
        if (!USERNAME.matcher(username).matches()) {
            throw new ValidationException("Nama pengguna 3-50 karakter: huruf, angka, titik, garis bawah, atau strip");
        }
        String fullName = form.fullName() == null ? "" : form.fullName().trim();
        if (fullName.isEmpty()) {
            throw new ValidationException("Nama lengkap tidak boleh kosong");
        }
        if (form.age() == null || form.age() < MIN_AGE || form.age() > MAX_AGE) {
            throw new ValidationException("Umur harus antara " + MIN_AGE + " dan " + MAX_AGE + " tahun");
        }
        if (form.gender() == null) {
            throw new ValidationException("Pilih gender");
        }
        String phone = normalizePhone(form.phone());
        validatePassword(form.password());
        Set<Kebutuhan> needs = form.needs() == null || form.needs().isEmpty()
                ? EnumSet.noneOf(Kebutuhan.class) : EnumSet.copyOf(form.needs());
        if (needs.isEmpty()) {
            throw new ValidationException("Pilih minimal satu kebutuhan aplikasi");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ValidationException("Nama pengguna '" + username + "' sudah dipakai");
        }
        if (profilRepository.findByPhone(phone).isPresent()) {
            throw new ValidationException("Nomor HP ini sudah terdaftar. Silakan masuk");
        }
        verifyCaptcha(challenge, captchaAnswer);

        User user = userRepository.save(username, PasswordHasher.hash(form.password()), fullName, Role.USER);
        profilRepository.save(new Profil(user.getId(), phone, form.age(), form.gender(), needs, false, null));
        pengaturanRepository.save(user.getId(), Pengaturan.defaults());
        return user;
    }

    private void verifyCaptcha(CaptchaChallenge challenge, String answer) throws ValidationException {
        if (challenge == null) {
            throw new ValidationException("Muat ulang gambar CAPTCHA terlebih dahulu");
        }
        switch (challenge.check(answer, LocalDateTime.now(clock))) {
            case OK -> { }
            case EXPIRED -> throw new ValidationException("CAPTCHA sudah kedaluwarsa. Gambar diganti, coba lagi");
            case USED -> throw new ValidationException("CAPTCHA sudah dipakai. Gambar diganti, coba lagi");
            case WRONG -> throw new ValidationException("Huruf pada gambar belum sesuai. Gambar diganti, coba lagi");
        }
    }

    /** Login dengan nomor HP; nama pengguna juga diterima (mis. untuk admin dan akun lama). */
    public User login(String identifier, String password) throws ValidationException {
        if (identifier == null || identifier.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Nomor HP dan kata sandi wajib diisi");
        }
        Optional<User> found = Optional.empty();
        try {
            String phone = normalizePhone(identifier);
            found = profilRepository.findByPhone(phone).flatMap(profil -> userRepository.findById(profil.userId()));
        } catch (ValidationException notAPhone) {
            // bukan nomor HP: coba sebagai nama pengguna
        }
        if (found.isEmpty()) {
            found = userRepository.findByUsername(identifier.trim());
        }
        if (found.isEmpty() || !PasswordHasher.verify(password, found.get().getPasswordHash())) {
            throw new ValidationException(LOGIN_FAILED);
        }
        return found.get();
    }

    public Optional<Profil> profileOf(int userId) {
        return profilRepository.findByUserId(userId);
    }

    /** Menormalkan "+62 812 3456 7890", "0812...", "62812...", atau "812..." menjadi "+62812...". */
    public static String normalizePhone(String input) throws ValidationException {
        String raw = input == null ? "" : input.replaceAll("[\\s().-]", "");
        String digits = raw.startsWith("+") ? raw.substring(1) : raw;
        if (!digits.matches("\\d+")) {
            throw new ValidationException("Nomor HP hanya boleh berisi angka");
        }
        if (digits.startsWith("62")) {
            // sudah memakai kode negara
        } else if (digits.startsWith("0")) {
            digits = "62" + digits.substring(1);
        } else if (digits.startsWith("8")) {
            digits = "62" + digits;
        }
        String e164 = "+" + digits;
        if (!PHONE.matcher(e164).matches()) {
            throw new ValidationException("Nomor HP tidak valid. Contoh: +62 812 3456 7890");
        }
        return e164;
    }

    /** "+6281234567890" menjadi "+62 812 •••• 7890". */
    public static String maskPhone(String e164) {
        if (e164 == null || e164.length() < 9) {
            return e164 == null ? "" : e164;
        }
        String national = e164.substring(3);
        return "+62 " + national.substring(0, 3) + " •••• " + national.substring(national.length() - 4);
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            throw new ValidationException("Kata sandi minimal " + MIN_PASSWORD_LENGTH + " karakter, gunakan huruf dan angka");
        }
    }
}
