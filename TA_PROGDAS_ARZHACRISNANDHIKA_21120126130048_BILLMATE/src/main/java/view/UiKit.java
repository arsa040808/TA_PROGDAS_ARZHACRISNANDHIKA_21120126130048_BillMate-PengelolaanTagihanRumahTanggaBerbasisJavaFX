package view;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.KategoriTagihan;
import model.StatusTagihan;
import util.Format;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Komponen UI kecil yang dipakai berulang. */
public final class UiKit {
    private UiKit() {
    }

    // ---------- teks & layout ----------

    public static Label judul(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("judul-halaman");
        return l;
    }

    public static Label subjudul(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("subjudul-halaman");
        return l;
    }

    public static Label judulKartu(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("judul-kartu");
        return l;
    }

    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static VBox kartu(Node... isi) {
        VBox b = new VBox(12, isi);
        b.getStyleClass().add("kartu");
        return b;
    }

    public static HBox headerHalaman(String judul, String sub, Node kanan) {
        VBox kiri = new VBox(2, judul(judul), subjudul(sub));
        HBox h = new HBox(12, kiri, spacer());
        if (kanan != null) {
            h.getChildren().add(kanan);
        }
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static StackPane ikonBulat(String emoji, String warna) {
        Label l = new Label(emoji);
        l.setStyle(
                "-fx-font-family: 'Segoe UI Emoji';" +
                        "-fx-font-size: 24px;"
        );
        l.getStyleClass().add("ikon-emoji");
        StackPane p = new StackPane(l);
        p.getStyleClass().addAll("ikon-bulat", "ikon-" + warna);
        p.setMinSize(42, 42);
        p.setPrefSize(42, 42);
        p.setMaxSize(42, 42);
        return p;
    }

    public static Label badge(String teks, String warna) {
        Label l = new Label(teks);
        l.getStyleClass().addAll("badge", "badge-" + warna);
        return l;
    }

    public static Label badgeStatus(StatusTagihan s) {
        String warna = switch (s) {
            case SUDAH_DIBAYAR -> "hijau";
            case BELUM_DIBAYAR -> "oranye";
            case TERLAMBAT -> "merah";
        };
        return badge(s.getLabel(), warna);
    }

    public static String ikon(KategoriTagihan k) {
        return switch (k) {
            case LISTRIK -> "⚡";
            case AIR -> "💧";
            case INTERNET -> "📶";
            case GAS -> "🔥";
            case KEBERSIHAN -> "🧹";
            case LAINNYA -> "📦";
        };
    }

    // ---------- tabel ----------

    /** Tabel yang tingginya mengikuti jumlah baris. */
    public static <T> TableView<T> tabel(int minBaris) {
        TableView<T> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Belum ada data"));
        t.setFixedCellSize(46);
        t.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(t.getItems().size(), minBaris) * 46.0 + 42,
                t.getItems()));
        t.setMinHeight(Region.USE_PREF_SIZE);
        t.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(t, Priority.ALWAYS);
        return t;
    }

    public static <T> TableColumn<T, String> kol(TableView<T> tbl, String judul, Function<T, String> isi) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setCellValueFactory(x -> new SimpleStringProperty(isi.apply(x.getValue())));
        c.setSortable(false);
        tbl.getColumns().add(c);
        return c;
    }

    public static <T> TableColumn<T, T> kolNode(TableView<T> tbl, String judul, Function<T, Node> pembuat) {
        TableColumn<T, T> c = new TableColumn<>(judul);
        c.setCellValueFactory(x -> new ReadOnlyObjectWrapper<>(x.getValue()));
        c.setCellFactory(col -> new TableCell<T, T>() {
            @Override
            protected void updateItem(T item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(null);
                if (kosong || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(pembuat.apply(item));
                }
            }
        });
        c.setSortable(false);
        tbl.getColumns().add(c);
        return c;
    }

    // ---------- konverter ----------

    public static List<YearMonth> opsiBulan(int mundur, int maju) {
        List<YearMonth> hasil = new ArrayList<>();
        YearMonth sekarang = YearMonth.now();
        for (int i = -mundur; i <= maju; i++) {
            hasil.add(sekarang.plusMonths(i));
        }
        return hasil;
    }

    public static StringConverter<YearMonth> konverterBulan() {
        return new StringConverter<YearMonth>() {
            @Override
            public String toString(YearMonth ym) {
                return ym == null ? "" : Format.bulan(ym);
            }

            @Override
            public YearMonth fromString(String s) {
                return null;
            }
        };
    }

    /** Label sumbu angka: 250rb, 1,2jt. */
    public static StringConverter<Number> konverterRibuan() {
        return new StringConverter<Number>() {
            @Override
            public String toString(Number n) {
                long v = n.longValue();
                if (v == 0) {
                    return "0";
                }
                if (v >= 1_000_000) {
                    return String.format(java.util.Locale.ROOT, "%.1fjt", v / 1_000_000.0).replace('.', ',');
                }
                return (v / 1000) + "rb";
            }

            @Override
            public Number fromString(String s) {
                return 0;
            }
        };
    }

    // ---------- dialog ----------

    public static void info(String pesan) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, pesan, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void peringatan(String pesan) {
        Alert a = new Alert(Alert.AlertType.WARNING, pesan, ButtonType.OK);
        a.setHeaderText("Data belum valid");
        a.showAndWait();
    }

    public static boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
