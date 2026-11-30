package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Tagihan;
import service.LaporanService.LaporanBulan;
import util.Format;

import java.time.YearMonth;
import java.util.List;

/** Dashboard: ringkasan, grafik 6 bulan, tagihan terdekat. */
public class DashboardPage extends Halaman {
    private final AppContext ctx;
    private final VBox root = new VBox(18);
    private final ComboBox<YearMonth> cbBulan = new ComboBox<>();
    private final Label lblTotal = new Label();
    private final Label lblDibayar = new Label();
    private final Label lblBelum = new Label();
    private final BarChart<String, Number> grafik;
    private final VBox boxTerdekat = new VBox(4);
    private final Label judulDaftar = UiKit.judulKartu("Daftar Tagihan");
    private final TableView<Tagihan> tabel = UiKit.tabel(3);

    public DashboardPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        cbBulan.setItems(FXCollections.observableArrayList(UiKit.opsiBulan(11, 2)));
        cbBulan.setConverter(UiKit.konverterBulan());
        cbBulan.setValue(YearMonth.now());
        cbBulan.valueProperty().addListener((o, a, b) -> refresh());

        HBox header = UiKit.headerHalaman("Halo, Pengguna!",
                "Kelola tagihan rumah tangga Anda dengan lebih mudah.", cbBulan);

        HBox stat = new HBox(14,
                statKartu("📄", "Total Tagihan", lblTotal, "biru"),
                statKartu("✅", "Sudah Dibayar", lblDibayar, "hijau"),
                statKartu("❗", "Belum Dibayar", lblBelum, "merah"));

        // grafik
        NumberAxis y = new NumberAxis();
        y.setTickLabelFormatter(UiKit.konverterRibuan());
        grafik = new BarChart<>(new CategoryAxis(), y);
        grafik.setLegendVisible(false);
        grafik.setAnimated(false);
        grafik.setCategoryGap(28);
        grafik.setPrefHeight(220);
        VBox.setVgrow(grafik, Priority.ALWAYS);
        VBox kartuGrafik = UiKit.kartu(
                new HBox(8, UiKit.judulKartu("Grafik Pengeluaran"), UiKit.spacer(), smallLabel("6 Bulan")),
                grafik);
        HBox.setHgrow(kartuGrafik, Priority.ALWAYS);

        // terdekat
        Hyperlink lihatDekat = new Hyperlink("Lihat Semua →");
        lihatDekat.setOnAction(e -> ctx.buka("Pengingat"));
        Region isiDekat = new Region();
        VBox.setVgrow(isiDekat, Priority.ALWAYS);
        VBox kartuDekat = UiKit.kartu(UiKit.judulKartu("Tagihan Terdekat"), boxTerdekat, isiDekat, lihatDekat);
        kartuDekat.setPrefWidth(330);
        kartuDekat.setMinWidth(300);

        HBox tengah = new HBox(14, kartuGrafik, kartuDekat);

        // daftar
        Hyperlink lihatSemua = new Hyperlink("Lihat Semua →");
        lihatSemua.setOnAction(e -> ctx.buka("Data Tagihan"));
        UiKit.kol(tabel, "Nama Tagihan", t -> UiKit.ikon(t.getKategori()) + "  " + t.getNama());
        UiKit.kol(tabel, "Jumlah", t -> Format.rupiah(t.getJumlah()));
        UiKit.kol(tabel, "Jatuh Tempo", t -> Format.tanggal(t.getJatuhTempo()));
        UiKit.kolNode(tabel, "Status", t -> UiKit.badgeStatus(t.getStatus()));
        VBox kartuDaftar = UiKit.kartu(
                new HBox(8, judulDaftar, UiKit.spacer(), lihatSemua), tabel);

        VBox.setVgrow(tengah, Priority.ALWAYS);
        VBox.setVgrow(kartuDaftar, Priority.ALWAYS);
        root.getChildren().addAll(header, stat, tengah, kartuDaftar);
    }

    private Label smallLabel(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("teks-abu");
        return l;
    }

    private HBox statKartu(String ikon, String judul, Label nilai, String warna) {
        Label j = new Label(judul);
        j.getStyleClass().add("stat-judul");
        nilai.getStyleClass().add("stat-nilai");
        HBox h = new HBox(12, UiKit.ikonBulat(ikon, warna), new VBox(2, j, nilai));
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().addAll("kartu", "stat-" + warna);
        h.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(h, Priority.ALWAYS);
        return h;
    }

    private Node itemTerdekat(Tagihan t) {
        Label nama = new Label(t.getNama());
        nama.getStyleClass().add("item-nama");
        Label tempo = new Label("Jatuh tempo: " + Format.tanggal(t.getJatuhTempo()));
        tempo.getStyleClass().add("teks-abu");
        long sisa = ctx.pengingat.sisaHari(t);
        Label badge = UiKit.badge(ctx.pengingat.teksSisa(t), sisa <= 3 ? "merah" : "oranye");
        HBox h = new HBox(10, UiKit.ikonBulat(UiKit.ikon(t.getKategori()), "biru"),
                new VBox(1, nama, tempo), UiKit.spacer(), badge);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("item-baris");
        return h;
    }

    @Override
    public void refresh() {
        YearMonth bulan = cbBulan.getValue();
        if (bulan == null) {
            return;
        }
        long total = ctx.tagihan.totalTagihan(bulan);
        long belum = ctx.tagihan.totalBelumDibayar(bulan);
        lblTotal.setText(Format.rupiah(total));
        lblDibayar.setText(Format.rupiah(total - belum));
        lblBelum.setText(Format.rupiah(belum));

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        for (LaporanBulan l : ctx.laporan.beberapaBulan(bulan, 6)) {
            seri.getData().add(new XYChart.Data<>(Format.bulanPendek(l.bulan()), l.total()));
        }
        grafik.getData().setAll(List.of(seri));

        boxTerdekat.getChildren().clear();
        List<Tagihan> dekat = ctx.tagihan.tagihanTerdekat(3);
        if (dekat.isEmpty()) {
            Label kosong = new Label("Semua tagihan sudah dibayar 🎉");
            kosong.getStyleClass().add("teks-abu");
            boxTerdekat.getChildren().add(kosong);
        }
        for (Tagihan t : dekat) {
            boxTerdekat.getChildren().add(itemTerdekat(t));
        }

        List<Tagihan> bulanIni = ctx.tagihan.cari(null, null, null, bulan);
        judulDaftar.setText("Daftar Tagihan - " + Format.bulan(bulan));
        List<Tagihan> limaTagihan = new java.util.ArrayList<>();
        for (int i = 0; i < bulanIni.size() && i < 5; i++) {
            limaTagihan.add(bulanIni.get(i));
        }
        tabel.getItems().setAll(limaTagihan);
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
