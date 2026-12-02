package view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.KategoriTagihan;
import model.Tagihan;
import service.TagihanService;

import java.time.LocalDate;

/** Form tambah / ubah tagihan. */
public class FormTagihanPage extends Halaman {
    private final AppContext ctx;
    private final HBox root = new HBox(16);
    private final Label judulForm = new Label();
    private final Label subForm = UiKit.subjudul("");
    private final Label judulIlustrasi = new Label();
    private final ComboBox<KategoriTagihan> cbKategori = new ComboBox<>();
    private final TextField tfNama = new TextField();
    private final TextField tfJumlah = new TextField();
    private final DatePicker dpTempo = new DatePicker();
    private final RadioButton rbBelum = new RadioButton("Belum Dibayar");
    private final RadioButton rbSudah = new RadioButton("Sudah Dibayar");
    private final CheckBox cbBerulang = new CheckBox("Tagihan berulang setiap bulan");
    private final TextField tfCatatan = new TextField();
    private Tagihan awal;
    private final VBox bidangStatus;

    public FormTagihanPage(AppContext ctx) {
        this.ctx = ctx;
        root.getStyleClass().add("page");

        judulForm.getStyleClass().add("judul-halaman");
        cbKategori.setItems(FXCollections.observableArrayList(KategoriTagihan.values()));
        cbKategori.setMaxWidth(Double.MAX_VALUE);
        tfNama.setPromptText("Contoh: PLN Pascabayar");
        tfJumlah.setPromptText("250000");
        HBox.setHgrow(tfJumlah, Priority.ALWAYS);
        tfJumlah.setMaxWidth(Double.MAX_VALUE);
        Label rp = new Label("Rp");
        rp.getStyleClass().add("prefix");
        rp.setMaxHeight(Double.MAX_VALUE);
        HBox jumlah = new HBox(0, rp, tfJumlah);
        jumlah.getStyleClass().add("input-group");
        jumlah.setAlignment(Pos.CENTER_LEFT);
        dpTempo.setMaxWidth(Double.MAX_VALUE);
        ToggleGroup grupStatus = new ToggleGroup();
        rbBelum.setToggleGroup(grupStatus);
        rbSudah.setToggleGroup(grupStatus);
        HBox status = new HBox(18, rbBelum, rbSudah);
        tfCatatan.setPromptText("Contoh: Tagihan bulan November");

        Button batal = new Button("Batal");
        batal.getStyleClass().add("btn-outline");
        batal.setOnAction(e -> ctx.buka("Data Tagihan"));
        Button simpan = new Button("Simpan");
        simpan.getStyleClass().add("btn-primary");
        simpan.setOnAction(e -> simpan());
        HBox tombol = new HBox(10, UiKit.spacer(), batal, simpan);

        bidangStatus = bidang("Status (koreksi)", status);
        Region isiForm = new Region();
        VBox.setVgrow(isiForm, Priority.ALWAYS);
        VBox kartuForm = UiKit.kartu(
                new VBox(2, judulForm, subForm),
                bidang("Kategori *", cbKategori),
                bidang("Nama Tagihan *", tfNama),
                bidang("Jumlah Tagihan *", jumlah),
                bidang("Tanggal Jatuh Tempo *", dpTempo),
                bidangStatus,
                cbBerulang,
                bidang("Catatan (Opsional)", tfCatatan),
                isiForm,
                tombol);
        HBox.setHgrow(kartuForm, Priority.ALWAYS);

        Label gambar = new Label("🧾");
        gambar.setStyle(
                "-fx-font-family: 'Segoe UI Emoji';" +
                        "-fx-font-size: 72px;"
        );
        judulIlustrasi.getStyleClass().add("judul-kartu");
        Label ket = new Label("untuk pengelolaan yang lebih baik.");
        ket.getStyleClass().add("teks-abu");
        VBox ilustrasi = new VBox(10, gambar, judulIlustrasi, ket);
        ilustrasi.setAlignment(Pos.CENTER);
        ilustrasi.getStyleClass().add("kartu");
        ilustrasi.setStyle("-fx-background-color: #e8f0ff;");
        ilustrasi.setPrefWidth(280);
        ilustrasi.setMinWidth(260);

        root.getChildren().addAll(kartuForm, ilustrasi);
        mulai(null);
    }

    private VBox bidang(String label, Node input) {
        Label l = new Label(label);
        l.getStyleClass().add("label-field");
        return new VBox(5, l, input);
    }

    /** Menyiapkan form: null = tagihan baru, selain itu = ubah. */
    public void mulai(Tagihan t) {
        this.awal = t;
        if (t == null) {
            judulForm.setText("Tambah Tagihan");
            subForm.setText("Masukkan informasi tagihan baru.");
            judulIlustrasi.setText("Tambah tagihan");
            cbKategori.setValue(KategoriTagihan.LISTRIK);
            tfNama.clear();
            tfJumlah.clear();
            dpTempo.setValue(LocalDate.now());
            rbBelum.setSelected(true);
            cbBerulang.setSelected(false);
            tfCatatan.clear();
        } else {
            judulForm.setText("Ubah Tagihan");
            subForm.setText("Perbarui informasi tagihan.");
            judulIlustrasi.setText("Ubah tagihan");
            cbKategori.setValue(t.getKategori());
            tfNama.setText(t.getNama());
            tfJumlah.setText(String.valueOf(t.getJumlah()));
            dpTempo.setValue(t.getJatuhTempo());
            rbSudah.setSelected(t.isSudahDibayar());
            rbBelum.setSelected(!t.isSudahDibayar());
            cbBerulang.setSelected(t.isBerulang());
            tfCatatan.setText(t.getCatatan() == null ? "" : t.getCatatan());
        }
        bidangStatus.setVisible(t != null);
        bidangStatus.setManaged(t != null);
    }

    private void simpan() {
        try {
            String digit = tfJumlah.getText().replaceAll("[^0-9]", "");
            if (digit.isEmpty()) {
                throw new IllegalArgumentException("Jumlah tagihan harus diisi dengan angka.");
            }
            Tagihan t = new Tagihan(
                    awal == null ? null : awal.getId(),
                    tfNama.getText().trim(),
                    cbKategori.getValue(),
                    Long.parseLong(digit),
                    dpTempo.getValue(),
                    rbSudah.isSelected(),
                    cbBerulang.isSelected(),
                    tfCatatan.getText().trim());
            TagihanService.validasi(t);
            if (awal == null) {
                ctx.tagihan.tambah(t);
            } else {
                ctx.tagihan.ubah(t);
            }
            ctx.buka("Data Tagihan");
            ctx.refreshSemua();
        } catch (IllegalArgumentException ex) {
            UiKit.peringatan(ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        // form dipertahankan; diisi lewat mulai()
    }

    @Override
    public Node getRoot() {
        return root;
    }
}
