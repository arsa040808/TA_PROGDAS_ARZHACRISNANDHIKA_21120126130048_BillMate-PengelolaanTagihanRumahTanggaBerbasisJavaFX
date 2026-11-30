package service;

import model.Tagihan;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Mengambil tagihan yang perlu diperhatikan pengguna.
public class PengingatService {
    private final TagihanService tagihanService;

    public PengingatService(TagihanService tagihanService) {
        this.tagihanService = tagihanService;
    }

    public List<Tagihan> terlambat() {
        List<Tagihan> hasil = new ArrayList<>();
        LocalDate hariIni = LocalDate.now();
        for (Tagihan t : tagihanService.getBelumDibayar()) {
            if (t.getJatuhTempo().isBefore(hariIni)) hasil.add(t);
        }
        return hasil;
    }

    public List<Tagihan> mendekati(int hari) {
        List<Tagihan> hasil = new ArrayList<>();
        LocalDate hariIni = LocalDate.now();
        LocalDate batas = hariIni.plusDays(hari);
        for (Tagihan t : tagihanService.getBelumDibayar()) {
            if (!t.getJatuhTempo().isBefore(hariIni)
                    && !t.getJatuhTempo().isAfter(batas)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public long sisaHari(Tagihan t) {
        return t.getJatuhTempo().toEpochDay() - LocalDate.now().toEpochDay();
    }

    public String teksSisa(Tagihan t) {
        long sisa = sisaHari(t);
        if (sisa < 0) return "Terlambat " + (-sisa) + " hari";
        if (sisa == 0) return "Hari ini";
        return sisa + " hari lagi";
    }
}
