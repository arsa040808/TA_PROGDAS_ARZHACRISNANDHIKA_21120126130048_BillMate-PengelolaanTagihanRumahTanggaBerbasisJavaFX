package view;

import javafx.scene.Node;

// ABSTRACTION: class dasar untuk semua halaman aplikasi.
public abstract class Halaman {
    // Setiap halaman wajib menyediakan tampilan dan fungsi refresh.
    public abstract Node getRoot();
    public abstract void refresh();
}
