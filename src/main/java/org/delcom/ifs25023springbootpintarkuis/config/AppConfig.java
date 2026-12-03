package org.delcom.ifs25023springbootpintarkuis.config;

import org.delcom.ifs25023springbootpintarkuis.adapter.ai.OpenAiQuizGenerator;
import org.delcom.ifs25023springbootpintarkuis.adapter.captcha.ImageCaptchaGenerator;
import org.delcom.ifs25023springbootpintarkuis.adapter.pdf.PdfBoxTextExtractor;
import org.delcom.ifs25023springbootpintarkuis.adapter.presenter.PintarKuisPresenter;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcKuisRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcMateriRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcPengaturanRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcProfilRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcPercobaanRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25023springbootpintarkuis.adapter.repository.SchemaInitializer;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.FileStorage;
import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.ai.IQuizGenerator;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.pdf.ITextExtractor;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IKuisRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IMateriRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPengaturanRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPercobaanRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IProfilRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.captcha.ICaptchaGenerator;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IUserRepository;
import org.delcom.ifs25023springbootpintarkuis.usecase.AuthUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.KuisUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.MateriUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.PengaturanUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.RegistrasiUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.RiwayatUseCase;
import org.delcom.ifs25023springbootpintarkuis.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.io.IOException;

/**
 * Composition root Spring: satu-satunya tempat dependency antar-layer dirakit.
 * View hanya menerima use case/presenter lewat constructor, tidak pernah memanggil {@code new}.
 */
@Configuration
public class AppConfig {

    // ------------------------------------------------------------------ repository

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IMateriRepository materiRepository(DataSource dataSource, IUserRepository users) {
        // Bergantung pada userRepository agar tabel users dibuat lebih dulu (idempoten).
        SchemaInitializer.initialize(dataSource);
        return new JdbcMateriRepository(dataSource);
    }

    @Bean
    public IKuisRepository kuisRepository(DataSource dataSource, IMateriRepository materi) {
        return new JdbcKuisRepository(dataSource);
    }

    @Bean
    public IPercobaanRepository percobaanRepository(DataSource dataSource, IKuisRepository kuis) {
        return new JdbcPercobaanRepository(dataSource);
    }

    @Bean
    public IPengaturanRepository pengaturanRepository(DataSource dataSource, IUserRepository users) {
        return new JdbcPengaturanRepository(dataSource);
    }

    @Bean
    public IProfilRepository profilRepository(DataSource dataSource, IUserRepository users) {
        return new JdbcProfilRepository(dataSource);
    }

    // ------------------------------------------------------------------ adapter lain

    @Bean
    public ICaptchaGenerator captchaGenerator() {
        return new ImageCaptchaGenerator();
    }

    @Bean
    public ITextExtractor textExtractor() {
        return new PdfBoxTextExtractor();
    }

    @Bean
    public IQuizGenerator quizGenerator(
            @Value("${app.ai.endpoint:}") String endpoint,
            @Value("${app.ai.key:}") String key,
            @Value("${app.ai.model:}") String model) {
        return new OpenAiQuizGenerator(endpoint, key, model);
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        FileStorage storage = new FileStorage(uploadDir);
        try {
            storage.init();
        } catch (IOException e) {
            throw new IllegalStateException("Folder upload tidak dapat dibuat: " + storage.getRoot(), e);
        }
        return storage;
    }

    @Bean
    public MateriStorage materiStorage(@Value("${app.materi-dir}") String materiDir) {
        MateriStorage storage = new MateriStorage(materiDir);
        try {
            storage.init();
        } catch (IOException e) {
            throw new IllegalStateException("Folder materi tidak dapat dibuat: " + storage.getRoot(), e);
        }
        return storage;
    }

    @Bean
    public PintarKuisPresenter presenter() {
        return new PintarKuisPresenter();
    }

    // ------------------------------------------------------------------ use case

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public RegistrasiUseCase registrasiUseCase(IUserRepository userRepository, IProfilRepository profilRepository,
                                               IPengaturanRepository pengaturanRepository, ICaptchaGenerator captchaGenerator) {
        return new RegistrasiUseCase(userRepository, profilRepository, pengaturanRepository, captchaGenerator);
    }

    @Bean
    public MateriUseCase materiUseCase(IMateriRepository materiRepository, ITextExtractor textExtractor) {
        return new MateriUseCase(materiRepository, textExtractor);
    }

    @Bean
    public KuisUseCase kuisUseCase(IKuisRepository kuisRepository, IMateriRepository materiRepository,
                                   IQuizGenerator quizGenerator) {
        return new KuisUseCase(kuisRepository, materiRepository, quizGenerator);
    }

    @Bean
    public RiwayatUseCase riwayatUseCase(IPercobaanRepository percobaanRepository, IKuisRepository kuisRepository,
                                         IMateriRepository materiRepository, IPengaturanRepository pengaturanRepository,
                                         KuisUseCase kuisUseCase) {
        return new RiwayatUseCase(percobaanRepository, kuisRepository, materiRepository, pengaturanRepository, kuisUseCase);
    }

    @Bean
    public PengaturanUseCase pengaturanUseCase(IPengaturanRepository pengaturanRepository) {
        return new PengaturanUseCase(pengaturanRepository);
    }

    // ------------------------------------------------------------------ penyemaian dan berkas statis

    /** Membuat akun admin dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword
    ) {
        return args -> {
            try {
                authUseCase.ensureRootAdmin(rootUsername, rootPassword);
            } catch (ValidationException e) {
                throw new IllegalStateException("Konfigurasi admin tidak valid: " + e.getMessage(), e);
            }
        };
    }

    /** Melayani foto profil dari folder upload di path {@code /uploads/**}. PDF materi tidak ikut dilayani. */
    @Bean
    public WebMvcConfigurer uploadsResourceConfigurer(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = fileStorage.getRoot().toUri().toString();
                if (!location.endsWith("/")) {
                    location += "/";
                }
                registry.addResourceHandler(FileStorage.URL_PREFIX + "**").addResourceLocations(location);
            }
        };
    }
}
