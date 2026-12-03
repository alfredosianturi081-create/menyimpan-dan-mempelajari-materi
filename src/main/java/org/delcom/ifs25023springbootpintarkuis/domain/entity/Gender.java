package org.delcom.ifs25023springbootpintarkuis.domain.entity;

public enum Gender {
    PEREMPUAN("Perempuan"),
    LAKI_LAKI("Laki-laki");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
