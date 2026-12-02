package view;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Jendela utama BillMate: sidebar + area konten. */
public class MainApp extends Application {

    private final BorderPane root = new BorderPane();
    private final Map<String, Button> tombolNav = new LinkedHashMap<>();
    private final Map<String, ScrollPane> bungkus = new HashMap<>();
    private AppContext ctx;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        ctx = new AppContext();
        ctx.daftarkan("Dashboard", new DashboardPage(ctx));
        ctx.daftarkan("Data Tagihan", new DataTagihanPage(ctx));
        ctx.daftarkan("Form", new FormTagihanPage(ctx));
        ctx.daftarkan("Pembayaran", new PembayaranPage(ctx));
        ctx.daftarkan("Pengingat", new PengingatPage(ctx));
        ctx.daftarkan("Riwayat", new RiwayatPage(ctx));
        ctx.daftarkan("Laporan", new LaporanPage(ctx));
        ctx.setPembuka(this::tampilkan);

        root.setLeft(buatSidebar());

        Scene scene = new Scene(root, 1180, 760);
        URL css = getClass().getResource("/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        tampilkan("Dashboard");
        stage.setTitle("BillMate");
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    private VBox buatSidebar() {
        Label ikon = new Label("🏠");
        ikon.getStyleClass().add("logo-ikon");
        Label nama = new Label("BillMate");
        nama.getStyleClass().add("logo-teks");
        HBox logo = new HBox(10, ikon, nama);
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(0, 0, 18, 6));

        VBox sidebar = new VBox(6, logo);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(220);

        String[][] menu = {
                {"Dashboard", "🏠"},
                {"Data Tagihan", "📋"},
                {"Pembayaran", "💳"},
                {"Pengingat", "🔔"},
                {"Riwayat", "🕒"},
                {"Laporan", "📊"}
        };
        for (String[] m : menu) {
            Button b = new Button(m[1] + "   " + m[0]);
            b.getStyleClass().add("nav-item");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> tampilkan(m[0]));
            tombolNav.put(m[0], b);
            sidebar.getChildren().add(b);
        }

        Region isi = new Region();
        VBox.setVgrow(isi, Priority.ALWAYS);
        sidebar.getChildren().add(isi);

        Label tagline = new Label("Selalu tepat waktu, kelola tagihan dengan BillMate!");
        tagline.setWrapText(true);
        tagline.getStyleClass().add("sidebar-tagline");
        sidebar.getChildren().add(tagline);

        Button keluar = new Button("🚪   Keluar");
        keluar.getStyleClass().add("nav-item");
        keluar.setMaxWidth(Double.MAX_VALUE);
        keluar.setOnAction(e -> {
            if (UiKit.konfirmasi("Keluar dari BillMate?")) {
                Platform.exit();
            }
        });
        sidebar.getChildren().add(keluar);
        return sidebar;
    }

    private void tampilkan(String nama) {
        Halaman h = ctx.halaman(nama);
        if (h == null) {
            return;
        }
        h.refresh();
        ScrollPane sp = bungkus.computeIfAbsent(nama, k -> {
            ScrollPane s = new ScrollPane(h.getRoot());
            s.setFitToWidth(true);
            s.setFitToHeight(true);
            s.getStyleClass().add("page-scroll");
            return s;
        });
        root.setCenter(sp);

        String aktif = nama.equals("Form") ? "Data Tagihan" : nama;
        for (Map.Entry<String, Button> e : tombolNav.entrySet()) {
            e.getValue().getStyleClass().remove("aktif");
            if (e.getKey().equals(aktif)) {
                e.getValue().getStyleClass().add("aktif");
            }
        }
    }
}
