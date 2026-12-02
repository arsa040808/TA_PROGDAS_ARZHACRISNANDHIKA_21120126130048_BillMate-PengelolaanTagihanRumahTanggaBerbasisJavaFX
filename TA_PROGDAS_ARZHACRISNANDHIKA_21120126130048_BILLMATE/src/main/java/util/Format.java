package util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;

/** Pemformat tampilan: rupiah, tanggal, dan nama bulan berbahasa Indonesia. */
public final class Format {
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private static final String[] BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] BULAN_PENDEK = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private Format() {
    }

    public static String rupiah(long nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(ID);
        simbol.setGroupingSeparator('.');
        return "Rp" + new DecimalFormat("#,##0", simbol).format(nilai);
    }

    public static String tanggal(LocalDate tgl) {
        if (tgl == null) {
            return "-";
        }
        return tgl.getDayOfMonth() + " " + BULAN_PENDEK[tgl.getMonthValue() - 1] + " " + tgl.getYear();
    }

    /** Format dd/MM/yyyy. */
    public static String tanggalPendek(LocalDate tgl) {
        if (tgl == null) {
            return "-";
        }
        return String.format("%02d/%02d/%d", tgl.getDayOfMonth(), tgl.getMonthValue(), tgl.getYear());
    }

    public static String bulan(YearMonth ym) {
        return BULAN[ym.getMonthValue() - 1] + " " + ym.getYear();
    }

    public static String bulanPendek(YearMonth ym) {
        return BULAN_PENDEK[ym.getMonthValue() - 1];
    }
}
