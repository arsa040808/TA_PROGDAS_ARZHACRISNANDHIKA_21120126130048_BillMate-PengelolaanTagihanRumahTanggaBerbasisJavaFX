package service;

import model.KategoriTagihan;
import model.Tagihan;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Menghitung ringkasan pengeluaran tagihan.
public class LaporanService {
    // Class biasa menggantikan record agar lebih mudah dipahami.
    public static class LaporanBulan {
        private YearMonth bulan;
        private long total;
        private long dibayar;
        private long belum;

        public LaporanBulan(YearMonth bulan, long total, long dibayar, long belum) {
            this.bulan = bulan;
            this.total = total;
            this.dibayar = dibayar;
            this.belum = belum;
        }
        public YearMonth bulan() { return bulan; }
        public long total() { return total; }
        public long dibayar() { return dibayar; }
        public long belum() { return belum; }
    }

    private final TagihanService tagihanService;
    public LaporanService(TagihanService tagihanService) {
        this.tagihanService = tagihanService;
    }

    public Map<KategoriTagihan, Long> perKategori(YearMonth bulan) {
        Map<KategoriTagihan, Long> hasil = new EnumMap<>(KategoriTagihan.class);
        for (Tagihan t : tagihanService.cari(null, null, null, bulan)) {
            Long nilaiLama = hasil.get(t.getKategori());
            if (nilaiLama == null) nilaiLama = 0L;
            hasil.put(t.getKategori(), nilaiLama + t.getJumlah());
        }
        return hasil;
    }

    public List<LaporanBulan> beberapaBulan(YearMonth akhir, int n) {
        List<LaporanBulan> hasil = new ArrayList<>();
        for (int i = n - 1; i >= 0; i--) {
            YearMonth ym = akhir.minusMonths(i);
            long total = tagihanService.totalTagihan(ym);
            long belum = tagihanService.totalBelumDibayar(ym);
            hasil.add(new LaporanBulan(ym, total, total - belum, belum));
        }
        return hasil;
    }
}
