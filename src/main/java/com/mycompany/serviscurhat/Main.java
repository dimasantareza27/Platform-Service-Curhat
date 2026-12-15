package com.mycompany.serviscurhat;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * Antarmuka JavaFX untuk Ruang Dengar (servisCurhat).
 * Method model mencetak ke System.out; output itu dialihkan ke outputArea.
 */
public class Main extends Application {

    private static final String FILE_TXT = "data_curhat.txt";
    private static final String FILE_SER = "data_curhat.ser";

    // Collection Framework
    private final ArrayList<Penulis> daftarPenulis = new ArrayList<>();
    private final HashMap<String, Integer> ratingPenulis = new HashMap<>(); // kodeAnonim -> rating
    private Konselor konselor;

    private final TextArea outputArea = new TextArea();
    private final ListView<Post> feedView = new ListView<>();
    private ComboBox<Penulis> penulisBox;
    private final Label lblNama = new Label();
    private final Label lblKode = new Label();
    private final Label lblAsal = new Label();
    private final Label lblUmur = new Label();
    private final Label lblPeran = new Label();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setPrefRowCount(8);
        System.setOut(new PrintStream(new TextAreaOutputStream(outputArea), true, StandardCharsets.UTF_8));

        initModel();

        // ===== Header =====
        Label judul = new Label("RUANG DENGAR");
        judul.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subjudul = new Label("Platform Curhat Anonim - tempat bercerita tanpa dihakimi");
        subjudul.setStyle("-fx-text-fill: #e8e4ff;");
        VBox header = new VBox(4, judul, subjudul);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(14));
        header.setStyle("-fx-background-color: #4a3f8f;");

        // ===== Kiri: dinding curhat =====
        Label lblFeed = new Label("Dinding Curhat");
        lblFeed.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        setupFeed();
        VBox.setVgrow(feedView, Priority.ALWAYS);

        FlowPane feedButtons = new FlowPane(8, 8,
                btn("🤗 Beri Support", this::beriSupport),
                btn("✏️ Edit", this::editTerpilih),
                btn("🗑️ Hapus", this::hapusTerpilih));
        VBox left = new VBox(8, lblFeed, feedView, feedButtons);
        left.setPadding(new Insets(12));
        HBox.setHgrow(left, Priority.ALWAYS);

        // ===== Kanan: form & panel model =====
        VBox right = new VBox(12, buildFormPanel(), buildPenulisPanel(), buildKonselorPanel(), buildFilePanel());
        right.setPadding(new Insets(12));
        ScrollPane rightScroll = new ScrollPane(right);
        rightScroll.setFitToWidth(true);
        rightScroll.setPrefWidth(420);
        rightScroll.setMinWidth(420);

        HBox content = new HBox(left, rightScroll);

        // ===== Bawah: output =====
        Label lblOut = new Label("Output Program");
        lblOut.setStyle("-fx-font-weight: bold;");
        Button clear = btn("Bersihkan", () -> outputArea.clear());
        HBox outHead = new HBox(10, lblOut, clear);
        outHead.setAlignment(Pos.CENTER_LEFT);
        VBox bottom = new VBox(6, outHead, outputArea);
        bottom.setPadding(new Insets(0, 12, 12, 12));

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);
        root.setBottom(bottom);

        refreshFeed();
        updateInfoPenulis();

        primaryStage.setTitle("Ruang Dengar - Servis Curhat");
        primaryStage.setScene(new Scene(root, 1100, 760));
        primaryStage.show();
    }

    // ------------------------------------------------------------------
    // Model
    // ------------------------------------------------------------------
    private void initModel() {
        ServisCurhat.seedContoh();

        Penulis p1 = new Penulis("Rina", "PNL-001", "Mahasiswa Manajemen Informatika", 20);
        Penulis p2 = new PenulisTerpercaya("Budi", "PNL-002", "Mahasiswa Teknik", 21, "Pendengar Baik", 120);
        daftarPenulis.add(p1);
        daftarPenulis.add(p2);

        konselor = new Konselor("Bu Sinta", "Kesehatan Mental Mahasiswa");
        konselor.tambahTopik(new TopikKonseling("Manajemen Stres Akademik", 30));
        konselor.tambahTopik(new TopikKonseling("Kecemasan Sosial", 45));
    }

    private Penulis penulisAktif() {
        return penulisBox.getValue();
    }

    // ------------------------------------------------------------------
    // Panel UI
    // ------------------------------------------------------------------
    private VBox buildFormPanel() {
        TextArea isi = new TextArea();
        isi.setPromptText("Tulis curhatanmu di sini...");
        isi.setWrapText(true);
        isi.setPrefRowCount(4);

        ComboBox<String> mood = new ComboBox<>();
        mood.getItems().addAll("💬 Umum", "🌧️ Butuh Masukan", "☕ Sekadar Luapan", "🌟 Bahagia", "😔 Sedih");
        mood.setValue("💬 Umum");
        mood.setMaxWidth(Double.MAX_VALUE);

        TextField nick = new TextField();
        nick.setPromptText("Nama samaran (kosong = Anonim)");
        TextField kategori = new TextField();
        kategori.setPromptText("Kategori masalah (isi jika butuh saran)");

        Button kirim = btn("Kirim Curhatan", () -> {
            if (isi.getText() == null || isi.getText().isBlank()) {
                System.out.println("❌ Isi curhatan tidak boleh kosong.");
                return;
            }
            boolean butuhSaran = kategori.getText() != null && !kategori.getText().isBlank();
            if (butuhSaran) {
                ServisCurhat.createPost(isi.getText(), mood.getValue(), nick.getText(), kategori.getText());
                System.out.println("✅ Curhatan minta saran berhasil diunggah!");
            } else {
                ServisCurhat.createPost(isi.getText(), mood.getValue(), nick.getText());
                System.out.println("✅ Curhatan berhasil diunggah!");
            }
            isi.clear();
            nick.clear();
            kategori.clear();
            refreshFeed();
        });
        kirim.setStyle("-fx-background-color: #4a3f8f; -fx-text-fill: white; -fx-font-weight: bold;");
        kirim.setMaxWidth(Double.MAX_VALUE);

        return section("Tulis Curhatan", isi, mood, nick, kategori, kirim);
    }

    private VBox buildPenulisPanel() {
        penulisBox = new ComboBox<>();
        penulisBox.getItems().addAll(daftarPenulis);
        penulisBox.setValue(daftarPenulis.get(0));
        penulisBox.setMaxWidth(Double.MAX_VALUE);
        penulisBox.setConverter(new StringConverter<Penulis>() {
            @Override
            public String toString(Penulis p) {
                return p == null ? "" : p.getNama() + " (" + p.getKodeAnonim() + ")";
            }

            @Override
            public Penulis fromString(String s) {
                return null;
            }
        });
        penulisBox.setOnAction(e -> updateInfoPenulis());

        GridPane info = new GridPane();
        info.setHgap(10);
        info.setVgap(4);
        info.addRow(0, new Label("Nama"), lblNama);
        info.addRow(1, new Label("Kode Anonim"), lblKode);
        info.addRow(2, new Label("Asal"), lblAsal);
        info.addRow(3, new Label("Umur"), lblUmur);
        info.addRow(4, new Label("Peran"), lblPeran);
        lblPeran.setWrapText(true);
        lblAsal.setWrapText(true);

        FlowPane buttons = new FlowPane(8, 8,
                btn("Tampilkan Data", () -> penulisAktif().tampilkanData()),
                btn("Tampilkan Profil", () -> penulisAktif().tampilkanProfil()),
                btn("Aktivitas Penulis", () -> {
                    penulisAktif().lakukanAktivitas();
                    penulisAktif().menulis();
                }),
                btn("Daftar & Rating (Collection)", this::tampilkanKoleksi));

        return section("Penulis", penulisBox, info, buttons);
    }

    private VBox buildKonselorPanel() {
        FlowPane buttons = new FlowPane(8, 8,
                btn("Topik Konseling", () -> konselor.tampilkanTopik()),
                btn("Konselor Mendampingi", () -> {
                    konselor.mendampingi(penulisAktif());
                    konselor.lakukanAktivitas();
                }),
                btn("Jadwal Konselor", () -> konselor.tampilkanJadwal()));

        TextField rating = new TextField();
        rating.setPromptText("Rating 1 - 5");
        rating.setPrefWidth(110);
        TextField catatan = new TextField();
        catatan.setPromptText("Catatan (opsional)");
        HBox.setHgrow(catatan, Priority.ALWAYS);
        Button beri = btn("Beri Rating", () -> beriRating(rating, catatan));
        HBox ratingRow = new HBox(8, new Label("Rating:"), rating, catatan, beri);
        ratingRow.setAlignment(Pos.CENTER_LEFT);

        return section("Konselor: " + konselor.getNama(), buttons, ratingRow);
    }

    private VBox buildFilePanel() {
        FlowPane buttons = new FlowPane(8, 8,
                btn("Simpan & Baca File (.txt)", this::simpanDanBacaTxt),
                btn("Serialize & Deserialize (.ser)", this::serializeDeserialize));
        return section("Penyimpanan", buttons);
    }

    private VBox section(String title, javafx.scene.Node... nodes) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        VBox box = new VBox(8);
        box.getChildren().add(t);
        box.getChildren().addAll(nodes);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cfcbe6; -fx-border-radius: 6; -fx-background-radius: 6;"
                + " -fx-background-color: #faf9ff;");
        return box;
    }

    private Button btn(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    // ------------------------------------------------------------------
    // Feed
    // ------------------------------------------------------------------
    private void setupFeed() {
        feedView.setCellFactory(lv -> new ListCell<Post>() {
            @Override
            protected void updateItem(Post item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText("#" + item.getId() + "  " + item.toString().trim());
                    setWrapText(true);
                    prefWidthProperty().bind(lv.widthProperty().subtract(30));
                }
            }
        });
    }

    private void refreshFeed() {
        feedView.getItems().setAll(ServisCurhat.getPostList());
    }

    private Post terpilih() {
        Post p = feedView.getSelectionModel().getSelectedItem();
        if (p == null) {
            System.out.println("❌ Pilih salah satu curhatan di dinding terlebih dahulu.");
        }
        return p;
    }

    private void beriSupport() {
        Post p = terpilih();
        if (p == null) {
            return;
        }
        if (ServisCurhat.giveSupport(p.getId())) {
            System.out.println("🤗 Kamu berhasil memberikan dukungan ke curhatan #" + p.getId() + "!");
            feedView.refresh();
        } else {
            System.out.println("❌ Curhatan dengan ID tersebut tidak ditemukan.");
        }
    }

    private void hapusTerpilih() {
        Post p = terpilih();
        if (p == null) {
            return;
        }
        if (ServisCurhat.deletePost(p.getId())) {
            System.out.println("🗑️ Curhatan #" + p.getId() + " dihapus.");
            refreshFeed();
        }
    }

    private void editTerpilih() {
        Post p = terpilih();
        if (p == null) {
            return;
        }
        TextArea ta = new TextArea(p.getContent());
        ta.setWrapText(true);
        ta.setPrefRowCount(4);
        TextField mood = new TextField(p.getMood());
        TextField nick = new TextField(p.getNickname());

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(8);
        g.setPadding(new Insets(10));
        g.addRow(0, new Label("Isi"), ta);
        g.addRow(1, new Label("Mood"), mood);
        g.addRow(2, new Label("Nama Samaran"), nick);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Edit Curhatan #" + p.getId());
        d.getDialogPane().setContent(g);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
            p.setContent(ta.getText());
            p.setMood(mood.getText());
            p.setNickname(nick.getText());
            feedView.refresh();
            System.out.println("✅ Data curhatan #" + p.getId() + " berhasil diperbarui!");
        });
    }

    // ------------------------------------------------------------------
    // Aksi model
    // ------------------------------------------------------------------
    private void updateInfoPenulis() {
        Penulis p = penulisAktif();
        if (p == null) {
            return;
        }
        lblNama.setText(": " + p.getNama());
        lblKode.setText(": " + p.getKodeAnonim());
        lblAsal.setText(": " + p.getAsal());
        lblUmur.setText(": " + p.getUmur());
        lblPeran.setText(": " + p.getPeran());
    }

    private void beriRating(TextField ratingField, TextField catatanField) {
        Penulis p = penulisAktif();
        try {
            int rating = Integer.parseInt(ratingField.getText().trim());
            String catatan = catatanField.getText();
            if (catatan == null || catatan.isBlank()) {
                konselor.beriRating(p.getNama(), rating);
            } else {
                konselor.beriRating(p.getNama(), rating, catatan);
            }
            ratingPenulis.put(p.getKodeAnonim(), rating);
            ratingField.clear();
            catatanField.clear();
        } catch (NumberFormatException e) {
            System.out.println("❌ Rating harus berupa angka bulat (contoh: 4).");
        } catch (RatingTidakValidException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private void tampilkanKoleksi() {
        System.out.println("=== ArrayList<Penulis> ===");
        for (Penulis p : daftarPenulis) {
            System.out.println("- " + p.getNama() + " [" + p.getKodeAnonim() + "] : " + p.getPeran());
        }
        System.out.println("=== HashMap<String, Integer> rating ===");
        if (ratingPenulis.isEmpty()) {
            System.out.println("(belum ada rating)");
        }
        for (Map.Entry<String, Integer> e : ratingPenulis.entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
        System.out.println("Jumlah curhatan di dinding: " + ServisCurhat.getPostList().size());
    }

    private void simpanDanBacaTxt() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE_TXT, StandardCharsets.UTF_8))) {
            for (Post p : ServisCurhat.getPostList()) {
                w.write(p.getId() + "|" + p.getKategoriPost() + "|" + p.getMood() + "|" + p.getNickname()
                        + "|" + p.getSupportCount() + "|" + p.getContent().replace("\r", " ").replace("\n", " "));
                w.newLine();
            }
            System.out.println("✅ Data disimpan ke " + FILE_TXT);
        } catch (IOException e) {
            System.out.println("❌ Gagal menulis file: " + e.getMessage());
            return;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(FILE_TXT, StandardCharsets.UTF_8))) {
            System.out.println("--- Isi " + FILE_TXT + " ---");
            String line;
            while ((line = r.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("❌ Gagal membaca file: " + e.getMessage());
        }
    }

    private void serializeDeserialize() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_SER))) {
            oos.writeObject(penulisAktif());
            oos.writeObject(new ArrayList<Post>(ServisCurhat.getPostList()));
            System.out.println("✅ Objek penulis dan curhatan diserialize ke " + FILE_SER);
        } catch (IOException e) {
            System.out.println("❌ Gagal serialize: " + e.getMessage());
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_SER))) {
            Penulis pulih = (Penulis) ois.readObject();
            @SuppressWarnings("unchecked")
            ArrayList<Post> posts = (ArrayList<Post>) ois.readObject();
            System.out.println("--- Objek hasil deserialize ---");
            pulih.tampilkanData();
            System.out.println("Jumlah curhatan terpulihkan: " + posts.size());
            for (Post p : posts) {
                System.out.println("#" + p.getId() + " " + p.getNickname() + ": " + p.getContent());
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("❌ Gagal deserialize: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Pengalihan System.out ke TextArea
    // ------------------------------------------------------------------
    private static class TextAreaOutputStream extends OutputStream {
        private final TextArea area;
        private final ByteArrayOutputStream buf = new ByteArrayOutputStream();

        TextAreaOutputStream(TextArea area) {
            this.area = area;
        }

        @Override
        public synchronized void write(int b) {
            buf.write(b);
            if (b == '\n') {
                flush();
            }
        }

        @Override
        public synchronized void flush() {
            if (buf.size() == 0) {
                return;
            }
            String s = buf.toString(StandardCharsets.UTF_8);
            buf.reset();
            Platform.runLater(() -> area.appendText(s));
        }
    }
}
