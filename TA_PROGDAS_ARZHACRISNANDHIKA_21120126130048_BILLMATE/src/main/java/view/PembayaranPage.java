package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.Pembayaran;
import model.Tagihan;
import util.Format;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Mencatat pembayaran (manual) dan ringkasan pembayaran terbaru. */
public class PembayaranPage extends Halaman {
    private final AppContext ctx;
    private final VBox root = new VBox(16);
    private final TableView<Pembayaran> tabel = UiKit.tabel(3);
    private final Label lblTotal = new Label();
    private final VBox boxTerbaru = new VBox(4);

    public PembayaranPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        HBox header = UiKit.headerHalaman("Pembayaran", "Catat pembayaran tagihan Anda.", null);

        UiKit.kol(tabel, "Tanggal Bayar", p -> Format.tanggalPendek(p.getTanggalBayar()));
        UiKit.kol(tabel, "Nama Tagihan", Pembayaran::getNamaTagihan);
        UiKit.kol(tabel, "Jumlah", p -> Format.rupiah(p.getJumlah()));
        UiKit.kol(tabel, "Metode", Pembayaran::getMetode);
        VBox kartuTabel = UiKit.kartu(UiKit.judulKartu("Pembayaran Terbaru"), tabel);
        HBox.setHgrow(kartuTabel, Priority.ALWAYS);

        Label centang = new Label("✔");
        centang.setStyle("-fx-font-size: 28px; -fx-text-fill: #16a34a;");
        Label ket = new Label("Total Pembayaran\n(bulan ini)");
        ket.getStyleClass().add("teks-abu");
        ket.setAlignment(Pos.CENTER);
        ket.setStyle("-fx-text-alignment: center;");
        lblTotal.getStyleClass().add("stat-nilai");
        lblTotal.setStyle("-fx-text-fill: #1d4ed8;");
        Button btnCatat = new Button("+ Catat Pembayaran");
        btnCatat.getStyleClass().add("btn-primary");
        btnCatat.setMaxWidth(Double.MAX_VALUE);
        btnCatat.setOnAction(e -> catatPembayaran());
        VBox kartuTotal = UiKit.kartu(centang, ket, lblTotal, btnCatat);
        kartuTotal.setAlignment(Pos.CENTER);
        kartuTotal.setPrefWidth(230);
        kartuTotal.setMinWidth(210);

        HBox atas = new HBox(14, kartuTabel, kartuTotal);

        VBox kartuTerbaru = UiKit.kartu(UiKit.judulKartu("Riwayat Pembayaran Terbaru"), boxTerbaru);

        VBox.setVgrow(atas, Priority.ALWAYS);
        root.getChildren().addAll(header, atas, kartuTerbaru);
    }

    private void catatPembayaran() {
        List<Tagihan> belum = ctx.tagihan.getBelumDibayar();
        if (belum.isEmpty()) {
            UiKit.info("Semua tagihan sudah dibayar.");
            return;
        }
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Catat Pembayaran");
        ButtonType simpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpan, ButtonType.CANCEL);

        ComboBox<Tagihan> cbTagihan = new ComboBox<>(FXCollections.observableArrayList(belum));
        cbTagihan.setConverter(new StringConverter<Tagihan>() {
            @Override
            public String toString(Tagihan t) {
                return t == null ? "" : t.getNama() + " - " + Format.rupiah(t.getJumlah())
                        + " (jatuh tempo " + Format.tanggal(t.getJatuhTempo()) + ")";
            }

            @Override
            public Tagihan fromString(String s) {
                return null;
            }
        });
        cbTagihan.getSelectionModel().selectFirst();
        cbTagihan.setPrefWidth(380);
        DatePicker dp = new DatePicker(LocalDate.now());
        ComboBox<String> cbMetode = new ComboBox<>(FXCollections.observableArrayList(
                "Transfer Bank", "Tunai", "QRIS", "E-Wallet", "Lainnya"));
        cbMetode.getSelectionModel().selectFirst();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setStyle("-fx-padding: 18;");
        grid.addRow(0, new Label("Tagihan"), cbTagihan);
        grid.addRow(1, new Label("Tanggal bayar"), dp);
        grid.addRow(2, new Label("Metode"), cbMetode);
        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(bt -> bt == simpan ? Boolean.TRUE : null);

        if (dialog.showAndWait().isPresent()) {
            Tagihan t = cbTagihan.getValue();
            LocalDate tgl = dp.getValue() == null ? LocalDate.now() : dp.getValue();
            Tagihan berikutnya = ctx.tagihan.tandaiLunas(t.getId(), tgl, cbMetode.getValue());
            ctx.refreshSemua();
            if (berikutnya != null) {
                UiKit.info("Tagihan berulang dibuat: " + berikutnya.getNama()
                        + ", jatuh tempo " + Format.tanggal(berikutnya.getJatuhTempo()) + ".");
            }
        }
    }

    @Override
    public void refresh() {
        List<Pembayaran> riwayat = ctx.tagihan.riwayatBulan(null);
        List<Pembayaran> limaTerbaru = new java.util.ArrayList<>();
        for (int i = 0; i < riwayat.size() && i < 5; i++) limaTerbaru.add(riwayat.get(i));
        tabel.getItems().setAll(limaTerbaru);
        lblTotal.setText(Format.rupiah(ctx.tagihan.totalDibayar(YearMonth.now())));

        boxTerbaru.getChildren().clear();
        if (riwayat.isEmpty()) {
            Label kosong = new Label("Belum ada pembayaran.");
            kosong.getStyleClass().add("teks-abu");
            boxTerbaru.getChildren().add(kosong);
        }
        for (int i = 0; i < riwayat.size() && i < 3; i++) {
            Pembayaran p = riwayat.get(i);
            Label centang = new Label("✔");
            centang.getStyleClass().add("teks-hijau");
            Label teks = new Label(p.getNamaTagihan() + " - " + Format.rupiah(p.getJumlah())
                    + " (" + Format.tanggalPendek(p.getTanggalBayar()) + ")");
            HBox baris = new HBox(10, centang, teks);
            baris.setAlignment(Pos.CENTER_LEFT);
            baris.getStyleClass().add("item-baris");
            boxTerbaru.getChildren().add(baris);
        }
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
