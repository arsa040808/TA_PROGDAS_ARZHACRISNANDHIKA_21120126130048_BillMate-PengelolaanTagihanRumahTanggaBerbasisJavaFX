package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Pembayaran;
import util.Format;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Riwayat pembayaran. */
public class RiwayatPage extends Halaman {
    private final AppContext ctx;
    private final VBox root = new VBox(16);
    private final ComboBox<String> cbBulan = new ComboBox<>();
    private final List<YearMonth> opsiBulan = UiKit.opsiBulan(11, 1);
    private final TableView<Pembayaran> tabel = UiKit.tabel(5);
    private final Label lblTotal = new Label();
    private final Label lblJumlah = new Label();
    private boolean siap = false;

    public RiwayatPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        List<String> bln = new ArrayList<>();
        bln.add("Semua bulan");
        for (YearMonth ym : opsiBulan) {
            bln.add(Format.bulan(ym));
        }
        cbBulan.setItems(FXCollections.observableArrayList(bln));
        cbBulan.getSelectionModel().select(opsiBulan.indexOf(YearMonth.now()) + 1);
        cbBulan.valueProperty().addListener((o, a, b) -> refresh());

        HBox header = UiKit.headerHalaman("Riwayat Pembayaran",
                "Lihat riwayat pembayaran tagihan Anda.", cbBulan);

        UiKit.kol(tabel, "Tanggal Bayar", p -> Format.tanggalPendek(p.getTanggalBayar()));
        UiKit.kol(tabel, "Nama Tagihan", p -> UiKit.ikon(p.getKategori()) + "  " + p.getNamaTagihan());
        UiKit.kol(tabel, "Jumlah", p -> Format.rupiah(p.getJumlah()));
        UiKit.kol(tabel, "Metode", Pembayaran::getMetode);

        Label ket = new Label("Total Pengeluaran");
        ket.getStyleClass().add("teks-abu");
        lblTotal.getStyleClass().add("stat-nilai");
        lblTotal.setStyle("-fx-text-fill: #1d4ed8;");
        lblJumlah.getStyleClass().add("teks-abu");
        HBox bawah = new HBox(14, new VBox(2, ket, lblTotal), UiKit.spacer(), lblJumlah);
        bawah.setAlignment(Pos.CENTER_LEFT);

        VBox kartuUtama = UiKit.kartu(tabel, bawah);
        VBox.setVgrow(kartuUtama, Priority.ALWAYS);
        root.getChildren().addAll(header, kartuUtama);
        siap = true;
    }

    @Override
    public void refresh() {
        if (!siap) {
            return;
        }
        int i = cbBulan.getSelectionModel().getSelectedIndex();
        YearMonth bulan = i > 0 ? opsiBulan.get(i - 1) : null;
        List<Pembayaran> data = ctx.tagihan.riwayatBulan(bulan);
        tabel.getItems().setAll(data);
        long total = 0;
        for (Pembayaran pembayaran : data) {
            total = total + pembayaran.getJumlah();
        }
        lblTotal.setText(Format.rupiah(total));
        lblJumlah.setText(data.size() + " pembayaran");
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
