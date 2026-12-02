package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.Tagihan;
import util.Format;

import java.util.List;

/** Pengingat jatuh tempo (ditampilkan di dalam aplikasi). */
public class PengingatPage extends Halaman {
    private final AppContext ctx;
    private final VBox root = new VBox(16);
    private final ToggleButton tabDekat = new ToggleButton();
    private final ToggleButton tabLambat = new ToggleButton();
    private final ComboBox<Integer> cbHari = new ComboBox<>();
    private final VBox daftar = new VBox(12);

    public PengingatPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        cbHari.setItems(FXCollections.observableArrayList(7, 14, 30));
        cbHari.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer n) {
                return n == null ? "" : "Dalam " + n + " hari";
            }

            @Override
            public Integer fromString(String s) {
                return null;
            }
        });
        cbHari.setValue(14);
        cbHari.valueProperty().addListener((o, a, b) -> refresh());

        HBox header = UiKit.headerHalaman("Pengingat",
                "Kelola pengingat tagihan agar tidak terlupa.", cbHari);

        ToggleGroup grup = new ToggleGroup();
        tabDekat.setToggleGroup(grup);
        tabLambat.setToggleGroup(grup);
        tabDekat.getStyleClass().add("tab-btn");
        tabLambat.getStyleClass().add("tab-btn");
        tabDekat.setSelected(true);
        grup.selectedToggleProperty().addListener((o, lama, baru) -> {
            if (baru == null && lama != null) {
                lama.setSelected(true);
                return;
            }
            refresh();
        });
        HBox tabs = new HBox(4, tabDekat, tabLambat);

        Label ikon = new Label("🔔");
        Label teks = new Label("Pastikan Anda selalu membayar tagihan tepat waktu!");
        HBox banner = new HBox(10, ikon, teks);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().add("banner");

        VBox kartuUtama = UiKit.kartu(tabs, daftar);
        VBox.setVgrow(kartuUtama, Priority.ALWAYS);
        root.getChildren().addAll(header, kartuUtama, banner);
    }

    private Node kartuTagihan(Tagihan t, boolean terlambat) {
        Label nama = new Label(t.getNama());
        nama.getStyleClass().add("item-nama");
        Label tempo = new Label("Jatuh tempo: " + Format.tanggal(t.getJatuhTempo()));
        tempo.getStyleClass().add(terlambat ? "teks-merah" : "teks-oranye");
        long sisa = ctx.pengingat.sisaHari(t);
        String ketSisa = terlambat ? "Terlambat: " + (-sisa) + " hari"
                : "Sisa: " + (sisa == 0 ? "hari ini" : sisa + " hari");
        Label lblSisa = new Label(ketSisa);
        lblSisa.getStyleClass().add(terlambat ? "teks-merah" : "teks-oranye");

        Button detail = new Button("Lihat Detail");
        detail.getStyleClass().add("btn-outline");
        detail.setOnAction(e -> UiKit.info(
                t.getNama() + "\n\n"
                        + "Kategori: " + t.getKategori().getLabel() + "\n"
                        + "Jumlah: " + Format.rupiah(t.getJumlah()) + "\n"
                        + "Jatuh tempo: " + Format.tanggal(t.getJatuhTempo()) + "\n"
                        + "Status: " + t.getStatus().getLabel() + "\n"
                        + "Berulang: " + (t.isBerulang() ? "Ya" : "Tidak") + "\n"
                        + "Catatan: " + (t.getCatatan() == null || t.getCatatan().isBlank() ? "-" : t.getCatatan())));

        HBox h = new HBox(14,
                UiKit.ikonBulat(UiKit.ikon(t.getKategori()), terlambat ? "merah" : "biru"),
                new VBox(2, nama, tempo, lblSisa), UiKit.spacer(), detail);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;");
        return h;
    }

    @Override
    public void refresh() {
        if (cbHari.getValue() == null) {
            return;
        }
        List<Tagihan> dekat = ctx.pengingat.mendekati(cbHari.getValue());
        List<Tagihan> lambat = ctx.pengingat.terlambat();
        tabDekat.setText("Tagihan Mendekati Jatuh Tempo (" + dekat.size() + ")");
        tabLambat.setText("Tagihan Terlambat (" + lambat.size() + ")");

        boolean tampilLambat = tabLambat.isSelected();
        List<Tagihan> data = tampilLambat ? lambat : dekat;
        daftar.getChildren().clear();
        if (data.isEmpty()) {
            Label kosong = new Label(tampilLambat
                    ? "Tidak ada tagihan yang terlambat 👍"
                    : "Tidak ada tagihan yang mendekati jatuh tempo.");
            kosong.getStyleClass().add("teks-abu");
            daftar.getChildren().add(kosong);
        }
        for (Tagihan t : data) {
            daftar.getChildren().add(kartuTagihan(t, tampilLambat));
        }
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
