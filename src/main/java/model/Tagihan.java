package model;

import java.time.LocalDate;

/** Data satu tagihan. */
public class Tagihan {
    private String id;
    private final String nama;
    private final KategoriTagihan kategori;
    private final long jumlah;
    private final LocalDate jatuhTempo;
    private boolean sudahDibayar;
    private final boolean berulang;
    private final String catatan;

    public Tagihan(String id, String nama, KategoriTagihan kategori, long jumlah,
                   LocalDate jatuhTempo, boolean sudahDibayar, boolean berulang, String catatan) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.jatuhTempo = jatuhTempo;
        this.sudahDibayar = sudahDibayar;
        this.berulang = berulang;
        this.catatan = catatan;
    }

    /** Status otomatis: sudah dibayar, terlambat, atau belum dibayar. */
    public StatusTagihan getStatus() {
        if (sudahDibayar) {
            return StatusTagihan.SUDAH_DIBAYAR;
        }
        return jatuhTempo.isBefore(LocalDate.now()) ? StatusTagihan.TERLAMBAT : StatusTagihan.BELUM_DIBAYAR;
    }

    /** Tagihan untuk periode berikutnya (tagihan berulang). */
    public Tagihan buatPeriodeBerikutnya() {
        return new Tagihan(null, nama, kategori, jumlah, jatuhTempo.plusMonths(1), false, berulang, catatan);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNama() { return nama; }
    public KategoriTagihan getKategori() { return kategori; }
    public long getJumlah() { return jumlah; }
    public LocalDate getJatuhTempo() { return jatuhTempo; }
    public boolean isSudahDibayar() { return sudahDibayar; }
    public void setSudahDibayar(boolean sudahDibayar) { this.sudahDibayar = sudahDibayar; }
    public boolean isBerulang() { return berulang; }
    public String getCatatan() { return catatan; }
}
