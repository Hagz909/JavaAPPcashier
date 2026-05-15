package mrksvt.aplikasikasirpbo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * AplikasiKasirPBO dengan penyimpanan riwayat transaksi ke file JSON (riwayat.json).
 *
 * - Memuat riwayat dari riwayat.json saat startup (jika ada).
 * - Menyimpan riwayat ke riwayat.json setiap kali checkout dilakukan.
 *
 * Dependensi: Gson (com.google.code.gson:gson)
 */
public class AplikasiKasirPBO {

    // =======================
    // MODEL DATA (Nested)
    // =======================

    static class Produk {
        private String kode;
        private String nama;
        private double harga;

        public Produk(String kode, String nama, double harga) {
            this.kode = kode;
            this.nama = nama;
            this.harga = harga;
        }

        public String getKode() { return kode; }
        public String getNama() { return nama; }
        public double getHarga() { return harga; }
    }

    static class ItemPesanan {
        private Produk produk;
        private int jumlah;

        public ItemPesanan(Produk produk, int jumlah) {
            this.produk = produk;
            this.jumlah = jumlah;
        }

        public Produk getProduk() { return produk; }
        public int getJumlah() { return jumlah; }
        public double getSubtotal() { return produk.getHarga() * jumlah; }
    }

    // Kelas Transaksi: menyimpan item, total, pajak, bayar, kembalian, waktu
    static class Transaksi {
        private ArrayList<ItemPesanan> daftarItem;
        private double totalBelanja;
        private double pajak;
        private double uangBayar;
        private double kembalian;
        private String waktuTransaksi; // format dd-MM-yyyy HH:mm:ss

        // Konstruktor utama (meng-capture waktu saat dibuat)
        public Transaksi(ArrayList<ItemPesanan> daftarItem, double totalBelanja, double pajak,
                         double uangBayar, double kembalian) {
            this.daftarItem = new ArrayList<>(daftarItem); // duplikasi list agar immutable terhadap keranjang
            this.totalBelanja = totalBelanja;
            this.pajak = pajak;
            this.uangBayar = uangBayar;
            this.kembalian = kembalian;

            LocalDateTime sekarang = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            this.waktuTransaksi = sekarang.format(formatter);
        }

        // getter (Gson menggunakan field langsung, tetapi getter disediakan untuk pemanggilan manual)
        public ArrayList<ItemPesanan> getDaftarItem() { return daftarItem; }
        public double getTotalBelanja() { return totalBelanja; }
        public double getPajak() { return pajak; }
        public double getUangBayar() { return uangBayar; }
        public double getKembalian() { return kembalian; }
        public String getWaktuTransaksi() { return waktuTransaksi; }
    }

    // =======================
    // APLIKASI & STORAGE
    // =======================

    private static final String FILE_RIWAYAT = "riwayat.json"; // file di direktori kerja aplikasi
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static ArrayList<Produk> daftarProduk = new ArrayList<>();
    private static ArrayList<ItemPesanan> keranjang = new ArrayList<>();
    private static ArrayList<Transaksi> riwayatTransaksi = new ArrayList<>();

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        inisialisasiProduk();

        // Muat riwayat dari file JSON (jika ada)
        muatRiwayatDariFile();

        boolean lanjut = true;
        while (lanjut) {
            tampilkanMenuUtama();
            System.out.print("Pilih menu (1-5): ");
            String pilihan = scanner.nextLine();

            switch (pilihan) {
                case "1": tambahKeKeranjang(); break;
                case "2": lihatKeranjang(); break;
                case "3": checkout(); break;
                case "4": tampilkanRiwayatTransaksi(); break;
                case "5": lanjut = false; System.out.println("Terima kasih telah berbelanja kebutuhan vape anda."); break;
                default: System.out.println("Pilihan tidak valid, silakan coba lagi.");
            }
            System.out.println();
        }

        scanner.close();
    }

    // Inisialisasi contoh produk
    private static void inisialisasiProduk() {
        daftarProduk.add(new Produk("P001", "Tesla Invander V3", 500000));
        daftarProduk.add(new Produk("P002", "Dot AIO V2", 1300000));
        daftarProduk.add(new Produk("P003", "Centaurus B80S ", 425000));
        daftarProduk.add(new Produk("P005", "HexOhm Rev G", 3500000));
        daftarProduk.add(new Produk("P006", "Ctulhu Aio", 1450000));
        daftarProduk.add(new Produk("P007", "Killite Pro", 1235000));
        daftarProduk.add(new Produk("P008", "Killite DNA 250c", 1785000));
        daftarProduk.add(new Produk("P009", "San AIO V3", 535000));
        daftarProduk.add(new Produk("P010", "PULSE V5 PRO", 550000));
        daftarProduk.add(new Produk("P011", "LVE Orion II", 773000));
        daftarProduk.add(new Produk("P012", "KUKA Aio ", 405000));
        daftarProduk.add(new Produk("P013", "RAGA Aio DNA 60c", 1342000));
        daftarProduk.add(new Produk("P014", "THERMAL (TRML) T200", 553000));
        daftarProduk.add(new Produk("P015", "THERMAL (TRML) T28", 120000));
        daftarProduk.add(new Produk("P016", "HotCig R233", 325000));
        daftarProduk.add(new Produk("P017", "HotCig R234", 450000));
        daftarProduk.add(new Produk("P018", "HotCig R234 Pro", 513000));
        daftarProduk.add(new Produk("P019", "Centaurus M200", 432000));
        daftarProduk.add(new Produk("P020", "Thelema DNA 250c", 1465000));
        daftarProduk.add(new Produk("P021", "BilletBOX DNA 250c", 1478000));
    }

    private static void tampilkanMenuUtama() {
        System.out.println("=== OPSI PEMBELANJAAN ===");
        System.out.println("1. Tambah Pesanan ke Keranjang");
        System.out.println("2. Lihat Keranjang");
        System.out.println("3. Checkout (Bayar)");
        System.out.println("4. Lihat Riwayat Transaksi");
        System.out.println("5. Keluar");
    }

    private static void tampilkanDaftarProduk() {
        System.out.println("\n========================================");
        System.out.println("            DAFTAR PRODUK VAPING        ");
        System.out.println("========================================");
        System.out.printf("%-8s %-15s %12s\n", "Kode", "Nama", "Harga");
        System.out.println("----------------------------------------");
        for (Produk p : daftarProduk) {
            System.out.printf("%-8s %-15s Rp %,8.0f\n", p.getKode(), p.getNama(), p.getHarga());
        }
        System.out.println("========================================");
    }

    private static Produk cariProduk(String kode) {
        for (Produk p : daftarProduk) {
            if (p.getKode().equalsIgnoreCase(kode)) return p;
        }
        return null;
    }

    // Tambah item ke keranjang (loop sampai input '0')
    private static void tambahKeKeranjang() {
        boolean selesai = false;
        while (!selesai) {
            tampilkanDaftarProduk();
            System.out.println("\n(Masukkan kode '0' untuk kembali ke menu utama)");
            System.out.print("\nMasukkan Kode Produk: ");
            String kode = scanner.nextLine();

            if (kode.equals("0")) { selesai = true; System.out.println("Kembali ke menu utama..."); continue; }

            Produk produkDitemukan = cariProduk(kode);
            if (produkDitemukan != null) {
                System.out.print("Masukkan Jumlah: ");
                try {
                    int jumlah = Integer.parseInt(scanner.nextLine());
                    if (jumlah <= 0) { System.out.println("Jumlah harus lebih dari 0."); continue; }
                    keranjang.add(new ItemPesanan(produkDitemukan, jumlah));
                    System.out.println("✓ Berhasil ditambahkan ke keranjang!\n");
                } catch (NumberFormatException e) {
                    System.out.println("Input jumlah tidak valid, harus berupa angka.\n");
                }
            } else {
                System.out.println("Produk dengan kode " + kode + " tidak ditemukan.\n");
            }
        }
    }

    // Tampilkan isi keranjang sementara
    private static void lihatKeranjang() {
        System.out.println("\n========================================");
        System.out.println("        ISI KERANJANG BELANJA ANDA   ");
        System.out.println("========================================");

        if (keranjang.isEmpty()) {
            System.out.println("Keranjang masih kosong.");
            System.out.println("========================================");
            return;
        }

        double total = 0;
        System.out.printf("%-15s %10s %7s %12s\n", "Nama", "Harga", "Jumlah", "Subtotal");
        System.out.println("----------------------------------------");

        for (ItemPesanan item : keranjang) {
            System.out.printf("%-15s Rp %,7.0f %5d   Rp %,9.0f\n",
                    item.getProduk().getNama(),
                    item.getProduk().getHarga(),
                    item.getJumlah(),
                    item.getSubtotal());
            total += item.getSubtotal();
        }
        System.out.println("========================================");
        System.out.printf("%-33s Rp %,9.0f\n", "Subtotal:", total);

        double pajak = total * 0.12;
        System.out.printf("%-33s Rp %,9.0f\n", "Pajak (12%):", pajak);
        System.out.println("----------------------------------------");

        double totalAkhir = total + pajak;
        System.out.printf("%-33s Rp %,9.0f\n", "TOTAL BELANJA:", totalAkhir);
        System.out.println("========================================");
    }

    // Proses checkout: menghitung, mengambil input bayar, cetak struk, simpan riwayat ke file
    private static void checkout() {
        if (keranjang.isEmpty()) {
            System.out.println("Keranjang kosong, tidak ada yang bisa di-checkout.");
            return;
        }

        lihatKeranjang();

        double subtotal = 0;
        for (ItemPesanan item : keranjang) subtotal += item.getSubtotal();

        double pajak = subtotal * 0.12;
        double totalBelanja = subtotal + pajak;

        double uangBayar = 0;
        while (true) {
            System.out.print("\nMasukkan uang bayar: Rp ");
            try {
                uangBayar = Double.parseDouble(scanner.nextLine());
                if (uangBayar < totalBelanja) {
                    System.out.printf("Uang kurang Rp %,.0f. Silakan masukkan jumlah yang cukup.\n", (totalBelanja - uangBayar));
                } else break;
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid, masukkan angka.");
            }
        }

        double kembalian = uangBayar - totalBelanja;

        System.out.println("\n========================================");
        System.out.println("         STRUK PEMBAYARAN");
        System.out.println("========================================");
        System.out.println("         Transaksi Berhasil!");
        System.out.println("----------------------------------------");
        System.out.printf("Subtotal       : Rp %,12.0f\n", subtotal);
        System.out.printf("Pajak (12%%)    : Rp %,12.0f\n", pajak);
        System.out.println("----------------------------------------");
        System.out.printf("Total Belanja  : Rp %,12.0f\n", totalBelanja);
        System.out.printf("Uang Bayar     : Rp %,12.0f\n", uangBayar);
        System.out.printf("Kembalian      : Rp %,12.0f\n", kembalian);
        System.out.println("========================================");
        System.out.println("        Terima kasih!");
        System.out.println("========================================");

        // Simpan ke memori riwayat dan ke file JSON
        Transaksi tx = new Transaksi(keranjang, totalBelanja, pajak, uangBayar, kembalian);
        riwayatTransaksi.add(tx);
        simpanRiwayatKeFile();

        // Kosongkan keranjang
        keranjang.clear();
    }

    // Tampilkan semua riwayat transaksi dari memori (yang sudah dimuat dari file)
    private static void tampilkanRiwayatTransaksi() {
        System.out.println("\n========================================");
        System.out.println("         RIWAYAT SEMUA TRANSAKSI");
        System.out.println("========================================");

        if (riwayatTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi yang dilakukan.");
            System.out.println("========================================");
            return;
        }

        int nomor = 1;
        for (Transaksi t : riwayatTransaksi) {
            System.out.println("Transaksi #" + nomor++);
            System.out.println("Waktu: " + t.getWaktuTransaksi());
            System.out.println("----------------------------------------");
            System.out.printf("%-15s %10s %7s %12s\n", "Nama", "Harga", "Jumlah", "Subtotal");
            for (ItemPesanan item : t.getDaftarItem()) {
                System.out.printf("%-15s Rp %,7.0f %5d   Rp %,9.0f\n",
                        item.getProduk().getNama(),
                        item.getProduk().getHarga(),
                        item.getJumlah(),
                        item.getSubtotal());
            }
            System.out.println("----------------------------------------");
            System.out.printf("Total Belanja  : Rp %,10.0f\n", t.getTotalBelanja());
            System.out.printf("Pajak (12%%)    : Rp %,10.0f\n", t.getPajak());
            System.out.printf("Uang Bayar     : Rp %,10.0f\n", t.getUangBayar());
            System.out.printf("Kembalian      : Rp %,10.0f\n", t.getKembalian());
            System.out.println("========================================\n");
        }
    }

    // ----------------------------
    // FILE I/O: muat & simpan riwayat JSON
    // ----------------------------

    // Muat riwayat dari riwayat.json (jika file ada)
    private static void muatRiwayatDariFile() {
        File f = new File(FILE_RIWAYAT);
        if (!f.exists()) {
            // belum ada file, mulai dengan list kosong
            riwayatTransaksi = new ArrayList<>();
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            Type listType = new TypeToken<ArrayList<Transaksi>>() {}.getType();
            riwayatTransaksi = gson.fromJson(br, listType);
            if (riwayatTransaksi == null) riwayatTransaksi = new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Gagal memuat riwayat dari file: " + e.getMessage());
            riwayatTransaksi = new ArrayList<>();
        }
    }

    // Simpan riwayatTransaksi (memori) ke FILE_RIWAYAT dalam format JSON rapi
    private static void simpanRiwayatKeFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_RIWAYAT))) {
            String json;
            json = gson.toJson(riwayatTransaksi);
            bw.write(json);
            // flush & close dilakukan otomatis oleh try-with-resources
        } catch (IOException e) {
            System.out.println("Gagal menyimpan riwayat ke file: " + e.getMessage());
        }
    }
}
