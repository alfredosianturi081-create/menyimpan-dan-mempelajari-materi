package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.util.List;

public record HasilDetail(Percobaan percobaan, Kuis kuis, String materiTitle, int materiId, List<HasilSoal> soal) {
}
