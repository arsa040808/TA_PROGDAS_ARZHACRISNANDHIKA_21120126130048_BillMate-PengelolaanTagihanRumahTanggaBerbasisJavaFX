package model;

/** Kategori tagihan rumah tangga. */
public enum KategoriTagihan {
    LISTRIK("Listrik"),
    AIR("Air"),
    INTERNET("Internet"),
    GAS("Gas"),
    KEBERSIHAN("Iuran Kebersihan"),
    LAINNYA("Lainnya");

    private final String label;

    KategoriTagihan(String label) {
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
