package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.time.LocalDateTime;

public record Kuis(int id, int userId, int materiId, String title, KuisSumber sumber,
                   KuisStatus status, LocalDateTime updatedAt) {
}
