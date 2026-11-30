package service;

import model.KategoriTagihan;
import model.Pembayaran;
import model.StatusTagihan;
import model.Tagihan;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Mengelola data tagihan dan pembayaran dengan ArrayList dan perulangan biasa.
public class TagihanService {
    private final List<Tagihan> daftar = new ArrayList<>();
    private final List<Pembayaran> riwayat = new ArrayList<>();

    public static void validasi(Tagihan t) {
        if (t.getNama() == null || t.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama tagihan tidak boleh kosong.");
        }
        if (t.getKategori() == null) {
            throw new IllegalArgumentException("Kategori harus dipilih.");
        }
        if (t.getJumlah() <= 0) {
            throw new IllegalArgumentException("Jumlah tagihan harus lebih dari 0.");
        }
        if (t.getJatuhTempo() == null) {
            throw new IllegalArgumentException("Tanggal jatuh tempo harus diisi.");
        }
    }

    public void tambah(Tagihan t) {
        validasi(t);
        t.setId(UUID.randomUUID().toString());
        daftar.add(t);
        if (t.isSudahDibayar()) {
            riwayat.add(new Pembayaran(t, LocalDate.now(), "Tunai"));
        }
    }

    public void ubah(Tagihan baru) {
        validasi(baru);
        for (int i = 0; i < daftar.size(); i++) {
            Tagihan lama = daftar.get(i);
            if (lama.getId().equals(baru.getId())) {
                daftar.set(i, baru);
                if (!lama.isSudahDibayar() && baru.isSudahDibayar()) {
                    riwayat.add(new Pembayaran(baru, LocalDate.now(), "Tunai"));
                } else if (lama.isSudahDibayar() && !baru.isSudahDibayar()) {
                    hapusRiwayat(baru.getId());
                }
                return;
            }
        }
        throw new IllegalArgumentException("Tagihan tidak ditemukan.");
    }

    public void hapus(String id) {
        for (int i = daftar.size() - 1; i >= 0; i--) {
            if (daftar.get(i).getId().equals(id)) {
                daftar.remove(i);
            }
        }
        hapusRiwayat(id);
    }

    private void hapusRiwayat(String id) {
        for (int i = riwayat.size() - 1; i >= 0; i--) {
            if (id.equals(riwayat.get(i).getTagihanId())) {
                riwayat.remove(i);
            }
        }
    }

    // Mengembalikan tagihan berikutnya jika tagihan berulang, atau null jika tidak.
    public Tagihan tandaiLunas(String id, LocalDate tanggalBayar, String metode) {
        Tagihan t = null;
        for (Tagihan data : daftar) {
            if (data.getId().equals(id)) {
                t = data;
                break;
            }
        }
        if (t == null) {
            throw new IllegalArgumentException("Tagihan tidak ditemukan.");
        }
        if (t.isSudahDibayar()) {
            throw new IllegalStateException("Tagihan ini sudah dibayar.");
        }

        t.setSudahDibayar(true);
        riwayat.add(new Pembayaran(t, tanggalBayar, metode));

        if (!t.isBerulang()) {
            return null;
        }

        Tagihan calon = t.buatPeriodeBerikutnya();
        for (Tagihan data : daftar) {
            if (data.getNama().equalsIgnoreCase(calon.getNama())
                    && data.getKategori() == calon.getKategori()
                    && data.getJatuhTempo().equals(calon.getJatuhTempo())) {
                return null;
            }
        }
        calon.setId(UUID.randomUUID().toString());
        daftar.add(calon);
        return calon;
    }

    public List<Tagihan> getSemua() {
        return cari(null, null, null, null);
    }

    // Menyaring data dengan if biasa, lalu mengurutkannya berdasarkan tanggal.
    public List<Tagihan> cari(String kataKunci, KategoriTagihan kategori,
                              StatusTagihan status, YearMonth bulan) {
        List<Tagihan> hasil = new ArrayList<>();
        String q = kataKunci == null ? "" : kataKunci.trim().toLowerCase();

        for (Tagihan t : daftar) {
            boolean cocok = true;
            if (!q.isEmpty() && !t.getNama().toLowerCase().contains(q)
                    && (t.getCatatan() == null || !t.getCatatan().toLowerCase().contains(q))) {
                cocok = false;
            }
            if (kategori != null && t.getKategori() != kategori) cocok = false;
            if (status != null && t.getStatus() != status) cocok = false;
            if (bulan != null && !YearMonth.from(t.getJatuhTempo()).equals(bulan)) cocok = false;
            if (cocok) hasil.add(t);
        }
        urutkanTagihan(hasil);
        return hasil;
    }

    private void urutkanTagihan(List<Tagihan> data) {
        for (int i = 0; i < data.size(); i++) {
            for (int j = 0; j < data.size() - 1 - i; j++) {
                if (data.get(j).getJatuhTempo().isAfter(data.get(j + 1).getJatuhTempo())) {
                    Tagihan sementara = data.get(j);
                    data.set(j, data.get(j + 1));
                    data.set(j + 1, sementara);
                }
            }
        }
    }

    public List<Tagihan> getBelumDibayar() {
        List<Tagihan> hasil = new ArrayList<>();
        for (Tagihan t : daftar) {
            if (!t.isSudahDibayar()) hasil.add(t);
        }
        urutkanTagihan(hasil);
        return hasil;
    }

    public List<Tagihan> tagihanTerdekat(int jumlah) {
        List<Tagihan> semua = getBelumDibayar();
        List<Tagihan> hasil = new ArrayList<>();
        for (int i = 0; i < semua.size() && i < jumlah; i++) {
            hasil.add(semua.get(i));
        }
        return hasil;
    }

    public List<Pembayaran> riwayatBulan(YearMonth bulan) {
        List<Pembayaran> hasil = new ArrayList<>();
        for (Pembayaran p : riwayat) {
            if (bulan == null || YearMonth.from(p.getTanggalBayar()).equals(bulan)) {
                hasil.add(p);
            }
        }
        // Riwayat terbaru ditampilkan lebih dulu.
        for (int i = 0; i < hasil.size(); i++) {
            for (int j = 0; j < hasil.size() - 1 - i; j++) {
                if (hasil.get(j).getTanggalBayar().isBefore(hasil.get(j + 1).getTanggalBayar())) {
                    Pembayaran sementara = hasil.get(j);
                    hasil.set(j, hasil.get(j + 1));
                    hasil.set(j + 1, sementara);
                }
            }
        }
        return hasil;
    }

    public long totalTagihan(YearMonth bulan) {
        long total = 0;
        for (Tagihan t : cari(null, null, null, bulan)) total += t.getJumlah();
        return total;
    }

    public long totalBelumDibayar(YearMonth bulan) {
        long total = 0;
        for (Tagihan t : cari(null, null, null, bulan)) {
            if (!t.isSudahDibayar()) total += t.getJumlah();
        }
        return total;
    }

    public long totalDibayar(YearMonth bulan) {
        long total = 0;
        for (Pembayaran p : riwayatBulan(bulan)) total += p.getJumlah();
        return total;
    }

    public void isiDataContoh() {
        YearMonth b = YearMonth.now();
        tambahContoh("PLN Pascabayar", KategoriTagihan.LISTRIK, 250_000, b.atDay(5), true, true, "Transfer Bank");
        tambahContoh("PDAM", KategoriTagihan.AIR, 100_000, b.atDay(10), false, true, null);
        tambahContoh("IndiHome", KategoriTagihan.INTERNET, 300_000, b.atDay(15), false, true, null);
        tambahContoh("Gas LPG", KategoriTagihan.GAS, 200_000, b.atDay(20), true, false, "Tunai");
        tambahContoh("Iuran RT", KategoriTagihan.KEBERSIHAN, 50_000, b.atDay(25), false, true, null);
    }

    private void tambahContoh(String nama, KategoriTagihan kategori, long jumlah,
                              LocalDate tempo, boolean lunas, boolean berulang, String metode) {
        Tagihan t = new Tagihan(UUID.randomUUID().toString(), nama, kategori, jumlah, tempo, lunas, berulang, "");
        daftar.add(t);
        if (lunas) riwayat.add(new Pembayaran(t, tempo, metode));
    }
}
