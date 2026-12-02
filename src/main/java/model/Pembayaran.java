package model;

import java.time.LocalDate;

/** Catatan satu pembayaran (riwayat). */
public class Pembayaran {
    private final String tagihanId;
    private final String namaTagihan;
    private final KategoriTagihan kategori;
    private final long jumlah;
    private final LocalDate tanggalBayar;
    private final String metode;

    public Pembayaran(Tagihan tagihan, LocalDate tanggalBayar, String metode) {
        this.tagihanId = tagihan.getId();
        this.namaTagihan = tagihan.getNama();
        this.kategori = tagihan.getKategori();
        this.jumlah = tagihan.getJumlah();
        this.tanggalBayar = tanggalBayar;
        this.metode = metode;
    }

    public String getTagihanId() { return tagihanId; }
    public String getNamaTagihan() { return namaTagihan; }
    public KategoriTagihan getKategori() { return kategori; }
    public long getJumlah() { return jumlah; }
    public LocalDate getTanggalBayar() { return tanggalBayar; }
    public String getMetode() { return metode; }
}
