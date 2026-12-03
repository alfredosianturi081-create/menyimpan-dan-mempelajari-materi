package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Teman belajar yang menemani pengguna. {@link #TANPA} berarti tidak menampilkan teman belajar. */
public enum Maskot {
    KUCING("Mimi si Kucing"),
    BURUNG_HANTU("Pinta si Burung Hantu"),
    ROBOT("Kodi si Robot"),
    TUNAS("Tunas si Kecambah"),
    TANPA("Tanpa teman");

    private final String label;

    Maskot(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
