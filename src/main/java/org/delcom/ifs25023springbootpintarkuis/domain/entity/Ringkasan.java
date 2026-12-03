package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.util.List;

/** Data dashboard dan progres belajar seorang pengguna. */
public record Ringkasan(int materi, int percobaan, int minggu, int target, int rata, int peningkatan,
                        RiwayatItem terakhir, List<TrenTitik> tren, List<TopikLemah> topik) {
}
