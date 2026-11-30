package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import model.KategoriTagihan;
import service.LaporanService.LaporanBulan;
import util.Format;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Laporan pengeluaran per kategori dan tren 6 bulan. */
public class LaporanPage extends Halaman {
    /** Urutan warna sama dengan style.css (.chart-pie.default-colorN). */
    private static final String[] WARNA = {
            "#f59e0b", "#2563eb", "#06b6d4", "#ef4444", "#10b981", "#8b5cf6"
    };

    private final AppContext ctx;
    private final VBox root = new VBox(16);
    private final ComboBox<YearMonth> cbBulan = new ComboBox<>();
    private final PieChart pie = new PieChart();
    private final Label pusat = new Label();
    private final VBox legenda = new VBox(8);
    private final Label lblTotal = new Label();
    private final Label lblPerubahan = new Label();
    private final LineChart<String, Number> garis;
    private final TableView<LaporanBulan> tabelRingkas = UiKit.tabel(6);

    public LaporanPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        cbBulan.setItems(FXCollections.observableArrayList(UiKit.opsiBulan(11, 2)));
        cbBulan.setConverter(UiKit.konverterBulan());
        cbBulan.setValue(YearMonth.now());
        cbBulan.valueProperty().addListener((o, a, b) -> refresh());

        HBox header = UiKit.headerHalaman("Laporan",
                "Ringkasan pengeluaran tagihan Anda.", cbBulan);

        // donut
        pie.setLegendVisible(false);
        pie.setLabelsVisible(false);
        pie.setAnimated(false);
        pie.setStartAngle(90);
        pie.setPrefSize(250, 250);
        pie.setMinSize(250, 250);
        Circle lubang = new Circle(62, Color.WHITE);
        lubang.setMouseTransparent(true);
        pusat.getStyleClass().add("donut-pusat");
        pusat.setMouseTransparent(true);
        StackPane donut = new StackPane(pie, lubang, pusat);
        HBox isiKategori = new HBox(20, donut, legenda);
        isiKategori.setAlignment(Pos.CENTER);
        VBox.setVgrow(isiKategori, Priority.ALWAYS);
        legenda.setAlignment(Pos.CENTER_LEFT);
        VBox kartuKategori = UiKit.kartu(UiKit.judulKartu("Pengeluaran per Kategori"), isiKategori);
        HBox.setHgrow(kartuKategori, Priority.ALWAYS);

        // total + garis
        garis = new LineChart<>(new CategoryAxis(), buatSumbuY());
        garis.setLegendVisible(false);
        garis.setAnimated(false);
        garis.setPrefHeight(210);
        VBox.setVgrow(garis, Priority.ALWAYS);
        lblTotal.getStyleClass().add("total-besar");
        VBox kartuTotal = UiKit.kartu(UiKit.judulKartu("Total Pengeluaran"), lblTotal, lblPerubahan, garis);
        kartuTotal.setPrefWidth(430);
        kartuTotal.setMinWidth(360);

        HBox atas = new HBox(14, kartuKategori, kartuTotal);
        VBox.setVgrow(atas, Priority.ALWAYS);

        UiKit.kol(tabelRingkas, "Bulan", l -> Format.bulan(l.bulan()));
        UiKit.kol(tabelRingkas, "Total Tagihan", l -> Format.rupiah(l.total()));
        UiKit.kol(tabelRingkas, "Sudah Dibayar", l -> Format.rupiah(l.dibayar()));
        UiKit.kol(tabelRingkas, "Belum Dibayar", l -> Format.rupiah(l.belum()));
        VBox kartuRingkas = UiKit.kartu(UiKit.judulKartu("Ringkasan 6 Bulan Terakhir"), tabelRingkas);

        root.getChildren().addAll(header, atas, kartuRingkas);
    }

    private NumberAxis buatSumbuY() {
        NumberAxis y = new NumberAxis();
        y.setTickLabelFormatter(UiKit.konverterRibuan());
        return y;
    }

    @Override
    public void refresh() {
        YearMonth bulan = cbBulan.getValue();
        if (bulan == null) {
            return;
        }
        long total = ctx.tagihan.totalTagihan(bulan);

        // donut + legenda
        Map<KategoriTagihan, Long> perKategori = ctx.laporan.perKategori(bulan);
        List<PieChart.Data> irisan = new ArrayList<>();
        legenda.getChildren().clear();
        int i = 0;
        for (Map.Entry<KategoriTagihan, Long> e : perKategori.entrySet()) {
            irisan.add(new PieChart.Data(e.getKey().getLabel(), e.getValue()));
            String persen = String.format(Locale.ROOT, "%.1f%%", e.getValue() * 100.0 / total)
                    .replace('.', ',');
            Circle titik = new Circle(5, Color.web(WARNA[i % WARNA.length]));
            Label nama = new Label(e.getKey().getLabel());
            Label lblPersen = new Label(persen);
            lblPersen.setStyle("-fx-font-weight: bold;");
            HBox baris = new HBox(8, titik, nama, UiKit.spacer(), lblPersen);
            baris.setAlignment(Pos.CENTER_LEFT);
            baris.setPrefWidth(190);
            legenda.getChildren().add(baris);
            i++;
        }
        pie.getData().setAll(irisan);
        if (irisan.isEmpty()) {
            Label kosong = new Label("Tidak ada tagihan pada bulan ini.");
            kosong.getStyleClass().add("teks-abu");
            legenda.getChildren().add(kosong);
        }
        pusat.setText(Format.rupiah(total));

        // total + perubahan
        lblTotal.setText(Format.rupiah(total));
        long sebelumnya = ctx.tagihan.totalTagihan(bulan.minusMonths(1));
        lblPerubahan.getStyleClass().removeAll("teks-merah", "teks-hijau", "teks-abu");
        if (sebelumnya == 0) {
            lblPerubahan.setText("Belum ada data bulan lalu");
            lblPerubahan.getStyleClass().add("teks-abu");
        } else {
            long persen = Math.round((total - sebelumnya) * 100.0 / sebelumnya);
            if (persen >= 0) {
                lblPerubahan.setText("↑ " + persen + "% dari bulan lalu");
                lblPerubahan.getStyleClass().add("teks-merah");
            } else {
                lblPerubahan.setText("↓ " + (-persen) + "% dari bulan lalu");
                lblPerubahan.getStyleClass().add("teks-hijau");
            }
        }

        // garis 6 bulan
        List<LaporanBulan> enamBulan = ctx.laporan.beberapaBulan(bulan, 6);
        List<LaporanBulan> terbaruDulu = new ArrayList<>(enamBulan);
        Collections.reverse(terbaruDulu);
        tabelRingkas.getItems().setAll(terbaruDulu);

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        for (LaporanBulan l : enamBulan) {
            seri.getData().add(new XYChart.Data<>(Format.bulanPendek(l.bulan()), l.total()));
        }
        garis.getData().setAll(List.of(seri));
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
