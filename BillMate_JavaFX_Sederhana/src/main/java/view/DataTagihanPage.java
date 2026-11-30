package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.KategoriTagihan;
import model.StatusTagihan;
import model.Tagihan;
import util.Format;
import java.time.LocalDate;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Daftar tagihan: cari, filter, ubah, hapus. */
public class DataTagihanPage extends Halaman {
    private final AppContext ctx;
    private final VBox root = new VBox(16);
    private final TextField txtCari = new TextField();
    private final ToggleGroup grupKategori = new ToggleGroup();
    private final ComboBox<String> cbStatus = new ComboBox<>();
    private final ComboBox<String> cbBulan = new ComboBox<>();
    private final List<YearMonth> opsiBulan = UiKit.opsiBulan(6, 6);
    private final TableView<Tagihan> tabel = UiKit.tabel(5);
    private final Label lblInfo = new Label();
    private KategoriTagihan kategoriAktif = null;
    private boolean siap = false;

    public DataTagihanPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        Button btnTambah = new Button("+ Tambah Tagihan");
        btnTambah.getStyleClass().add("btn-primary");
        btnTambah.setOnAction(e -> bukaForm(null));
        HBox header = UiKit.headerHalaman("Data Tagihan",
                "Kelola semua tagihan rumah tangga Anda.", btnTambah);

        txtCari.setPromptText("🔍  Cari tagihan...");
        txtCari.setPrefWidth(260);

        List<String> st = new ArrayList<>();
        st.add("Semua status");
        for (StatusTagihan s : StatusTagihan.values()) {
            st.add(s.getLabel());
        }
        cbStatus.setItems(FXCollections.observableArrayList(st));
        cbStatus.getSelectionModel().selectFirst();

        List<String> bln = new ArrayList<>();
        bln.add("Semua bulan");
        for (YearMonth ym : opsiBulan) {
            bln.add(Format.bulan(ym));
        }
        cbBulan.setItems(FXCollections.observableArrayList(bln));
        cbBulan.getSelectionModel().selectFirst();

        HBox chips = new HBox(8);
        ToggleButton semua = chip("Semua", null);
        chips.getChildren().add(semua);
        for (KategoriTagihan k : KategoriTagihan.values()) {
            chips.getChildren().add(chip(k.getLabel(), k));
        }
        semua.setSelected(true);

        grupKategori.selectedToggleProperty().addListener((o, lama, baru) -> {
            if (baru == null) {
                if (lama != null) {
                    lama.setSelected(true);
                }
                return;
            }
            kategoriAktif = (KategoriTagihan) baru.getUserData();
            refresh();
        });
        txtCari.textProperty().addListener((o, a, b) -> refresh());
        cbStatus.valueProperty().addListener((o, a, b) -> refresh());
        cbBulan.valueProperty().addListener((o, a, b) -> refresh());

        HBox filter = new HBox(8, txtCari, cbStatus, cbBulan);
        filter.setAlignment(Pos.CENTER_LEFT);

        UiKit.kol(tabel, "Kategori", t -> UiKit.ikon(t.getKategori()) + "  " + t.getKategori().getLabel());
        UiKit.kol(tabel, "Nama Tagihan", Tagihan::getNama);
        UiKit.kol(tabel, "Jumlah", t -> Format.rupiah(t.getJumlah()));
        UiKit.kol(tabel, "Tanggal Jatuh Tempo", t -> Format.tanggal(t.getJatuhTempo()));
        UiKit.kolNode(tabel, "Status", t -> UiKit.badgeStatus(t.getStatus()));
        UiKit.kolNode(tabel, "Aksi", this::tombolAksi).setMaxWidth(110);

        lblInfo.getStyleClass().add("teks-abu");
        VBox kartu = UiKit.kartu(filter, chips, tabel, lblInfo);
        VBox.setVgrow(kartu, Priority.ALWAYS);
        root.getChildren().addAll(header, kartu);
        siap = true;
    }

    private ToggleButton chip(String teks, KategoriTagihan k) {
        ToggleButton b = new ToggleButton(teks);
        b.setUserData(k);
        b.setToggleGroup(grupKategori);
        b.getStyleClass().add("chip");
        return b;
    }

    private Node tombolAksi(Tagihan t) {
        Button ubah = new Button("✎");
        ubah.getStyleClass().add("icon-btn");
        ubah.setOnAction(e -> bukaForm(t));
        Button hapus = new Button("🗑");
        hapus.getStyleClass().addAll("icon-btn", "hapus");
        hapus.setOnAction(e -> {
            if (UiKit.konfirmasi("Hapus tagihan \"" + t.getNama() + "\"?\nRiwayat pembayarannya juga akan ikut dihapus.")) {
                ctx.tagihan.hapus(t.getId());
                ctx.refreshSemua();
            }
        });
        return new HBox(2, ubah, hapus);
    }

    private void bukaForm(Tagihan awal) {
        FormTagihanPage form = (FormTagihanPage) ctx.halaman("Form");
        form.mulai(awal);
        ctx.buka("Form");
    }

    @Override
    public void refresh() {
        if (!siap) {
            return;
        }
        int is = cbStatus.getSelectionModel().getSelectedIndex();
        int ib = cbBulan.getSelectionModel().getSelectedIndex();
        StatusTagihan status = is > 0 ? StatusTagihan.values()[is - 1] : null;
        YearMonth bulan = ib > 0 ? opsiBulan.get(ib - 1) : null;
        List<Tagihan> hasil = ctx.tagihan.cari(txtCari.getText(), kategoriAktif, status, bulan);
        tabel.getItems().setAll(hasil);
        lblInfo.setText("Menampilkan " + hasil.size() + " dari " + ctx.tagihan.getSemua().size() + " data");
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
