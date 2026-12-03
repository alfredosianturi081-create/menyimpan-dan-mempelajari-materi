package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.util.List;

public record KuisDetail(Kuis kuis, String materiTitle, List<Soal> soal) {
}
