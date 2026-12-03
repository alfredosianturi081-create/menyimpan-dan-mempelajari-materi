package org.delcom.ifs25023springbootpintarkuis.adapter.ai;

import org.delcom.ifs25023springbootpintarkuis.domain.ai.AiUnavailableException;
import org.delcom.ifs25023springbootpintarkuis.domain.ai.IQuizGenerator;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Pembuat soal lewat layanan AI yang kompatibel dengan OpenAI:
 * {@code POST {endpoint}/chat/completions} dengan header {@code Authorization: Bearer <key>}.
 * Pengaturan (endpoint, key, model) berasal dari {@code .env}. Kegagalan apa pun dilaporkan sebagai
 * {@link AiUnavailableException} agar tampilan dapat menawarkan jalur manual.
 */
public class OpenAiQuizGenerator implements IQuizGenerator {

    private static final Logger LOG = LoggerFactory.getLogger(OpenAiQuizGenerator.class);
    private static final int MAX_TEXT = 14_000;
    private static final int ATTEMPTS = 2;

    private final String endpoint;
    private final String key;
    private final String model;
    private final HttpClient http;
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final Duration requestTimeout;

    public OpenAiQuizGenerator(String endpoint, String key, String model) {
        this(endpoint, key, model, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build(),
                Duration.ofSeconds(120));
    }

    OpenAiQuizGenerator(String endpoint, String key, String model, HttpClient http, Duration requestTimeout) {
        this.endpoint = endpoint == null ? "" : endpoint.trim();
        this.key = key == null ? "" : key.trim();
        this.model = model == null ? "" : model.trim();
        this.http = http;
        this.requestTimeout = requestTimeout;
    }

    @Override
    public List<Soal> generate(String materiTitle, String materiText, int count, String difficulty, String focus)
            throws AiUnavailableException {
        String text = materiText == null ? "" : materiText.trim();
        if (text.length() > MAX_TEXT) {
            text = text.substring(0, MAX_TEXT);
        }
        String prompt = buildPrompt(materiTitle, text, count, difficulty, focus);
        Exception lastFailure = null;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            String reply = chat(SYSTEM_PROMPT, prompt);   // galat koneksi langsung dilempar, tidak diulang
            try {
                List<Soal> soal = parse(reply);
                if (!soal.isEmpty()) {
                    return soal;
                }
                lastFailure = new IllegalStateException("AI tidak menghasilkan soal");
            } catch (IOException | JacksonException e) {
                lastFailure = e;
            }
        }
        LOG.warn("Balasan AI tidak dapat dipakai: {}", lastFailure == null ? "-" : lastFailure.getMessage());
        throw new AiUnavailableException("Format balasan AI tidak dikenali, coba lagi");
    }

    static final String SYSTEM_PROMPT = "Kamu adalah pembuat soal latihan untuk mahasiswa. Semua soal harus bersumber "
            + "dari materi yang diberikan, tidak mengarang fakta di luar materi. Jawab HANYA dengan JSON valid tanpa teks lain.";

    static String buildPrompt(String title, String text, int count, String difficulty, String focus) {
        return "Buat " + count + " soal pilihan ganda berbahasa Indonesia dari materi berikut.\n"
                + "Tingkat kesulitan: " + difficulty + "."
                + (focus == null || focus.isBlank() ? "" : "\nFokus topik: " + focus.trim() + ".") + "\n"
                + "Aturan: tepat 4 pilihan per soal, hanya satu jawaban benar, pilihan tidak diawali huruf A/B/C/D.\n"
                + "\"kunci\" adalah indeks angka (0-3) pilihan yang benar. \"topik\" adalah nama topik singkat. "
                + "\"pembahasan\" menjelaskan alasan jawaban benar (1-3 kalimat). "
                + "\"rujukan\" menyebut bagian materi yang menjadi sumber.\n"
                + "Format:\n{\"soal\":[{\"pertanyaan\":\"...\",\"opsi\":[\"...\",\"...\",\"...\",\"...\"],"
                + "\"kunci\":0,\"topik\":\"...\",\"pembahasan\":\"...\",\"rujukan\":\"...\"}]}\n\n"
                + "Judul materi: " + title + "\nIsi materi:\n-----\n" + text + "\n-----";
    }

    private String chat(String system, String user) throws AiUnavailableException {
        if (endpoint.isEmpty() || key.isEmpty() || model.isEmpty()) {
            throw new AiUnavailableException("Pengaturan AI belum lengkap di file .env");
        }
        try {
            String body = mapper.writeValueAsString(Map.of(
                    "model", model,
                    "temperature", 0.4,
                    "messages", List.of(
                            Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", user))));
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint.replaceAll("/+$", "") + "/chat/completions"))
                    .timeout(requestTimeout)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + key)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                String detail = response.body() == null ? "" : response.body().substring(0, Math.min(200, response.body().length()));
                LOG.error("Layanan AI membalas {}: {}", response.statusCode(), detail);
                throw new AiUnavailableException("Layanan AI membalas dengan kode " + response.statusCode());
            }
            String content = mapper.readTree(response.body()).path("choices").path(0).path("message")
                    .path("content").asString("");
            if (content.isBlank()) {
                throw new AiUnavailableException("Balasan AI kosong");
            }
            return content;
        } catch (HttpTimeoutException e) {
            throw new AiUnavailableException("Layanan AI terlalu lama merespons", e);
        } catch (IOException e) {
            LOG.error("Gagal menghubungi layanan AI: {}", e.toString());
            throw new AiUnavailableException("Layanan AI tidak dapat dihubungi", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiUnavailableException("Permintaan ke layanan AI dibatalkan", e);
        } catch (IllegalArgumentException | JacksonException e) {
            throw new AiUnavailableException("Pengaturan atau balasan layanan AI tidak valid", e);
        }
    }

    /** Mengurai balasan: membuang pagar kode ```json, lalu membaca objek {"soal":[...]}. */
    List<Soal> parse(String reply) throws IOException {
        String cleaned = reply.replaceAll("(?i)```json|```", "");
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IOException("balasan bukan JSON");
        }
        JsonNode array = mapper.readTree(cleaned.substring(start, end + 1)).path("soal");
        List<Soal> result = new ArrayList<>();
        if (!array.isArray()) {
            return result;
        }
        for (JsonNode node : array) {
            List<String> options = new ArrayList<>();
            for (JsonNode option : node.path("opsi")) {
                options.add(option.asString("").replaceFirst("^[A-Fa-f][.)]\\s+", "").trim());
            }
            result.add(new Soal(node.path("pertanyaan").asString("").trim(), options, keyIndex(node.path("kunci")),
                    node.path("topik").asString("").trim(), node.path("pembahasan").asString("").trim(),
                    node.path("rujukan").asString("").trim()));
        }
        return result;
    }

    /** Kunci boleh berupa angka (0-3), teks angka ("1"), atau huruf ("B"). */
    private static int keyIndex(JsonNode key) {
        if (key.isNumber()) {
            return key.asInt(-1);
        }
        String text = key.asString("").trim();
        if (text.isEmpty()) {
            return -1;
        }
        if (text.matches("\\d+")) {
            return Integer.parseInt(text);
        }
        return "ABCDEF".indexOf(Character.toUpperCase(text.charAt(0)));
    }
}
