package model;

/** Status tagihan; dihitung otomatis, tidak disimpan. */
public enum StatusTagihan {
    BELUM_DIBAYAR("Belum dibayar"),
    SUDAH_DIBAYAR("Sudah dibayar"),
    TERLAMBAT("Terlambat");

    private final String label;

    StatusTagihan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
