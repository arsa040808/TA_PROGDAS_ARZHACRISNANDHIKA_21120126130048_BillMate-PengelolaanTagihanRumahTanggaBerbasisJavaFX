package view;

import service.LaporanService;
import service.PengingatService;
import service.TagihanService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Penghubung service dan navigasi antar halaman. */
public class AppContext {
    public final TagihanService tagihan = new TagihanService();
    public final PengingatService pengingat = new PengingatService(tagihan);
    public final LaporanService laporan = new LaporanService(tagihan);

    private final Map<String, Halaman> daftarHalaman = new LinkedHashMap<>();
    private Consumer<String> pembuka = nama -> { };

    public AppContext() {
        tagihan.isiDataContoh();
    }

    public void daftarkan(String nama, Halaman halaman) {
        daftarHalaman.put(nama, halaman);
    }

    public Halaman halaman(String nama) {
        return daftarHalaman.get(nama);
    }

    public void setPembuka(Consumer<String> pembuka) {
        this.pembuka = pembuka;
    }

    public void buka(String nama) {
        pembuka.accept(nama);
    }

    public void refreshSemua() {
        for (Halaman halaman : daftarHalaman.values()) {
            halaman.refresh();
        }
    }
}
