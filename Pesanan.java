import java.util.ArrayList;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Kelas Pesanan mencatat daftar item yang dipesan beserta jumlahnya.
 * Menghitung total, menerapkan diskon, pajak, dan biaya layanan.
 * Struk dapat dicetak ke konsol maupun disimpan ke file.
 */
public class Pesanan {

    // Inner class untuk menyimpan pasangan MenuItem + jumlah yang dipesan
    private static class ItemPesanan {
        MenuItem item;
        int      jumlah;
        ItemPesanan(MenuItem item, int jumlah) {
            this.item   = item;
            this.jumlah = jumlah;
        }
    }

    private ArrayList<ItemPesanan> daftarPesanan;
    private static final double PAJAK          = 0.10;
    private static final double BIAYA_LAYANAN  = 20_000;
    private static final String FILE_STRUK_DIR = "struk/";

    public Pesanan() {
        daftarPesanan = new ArrayList<>();
    }

    // ── Tambah item ─────────────────────────────────────────

    /**
     * Menambahkan item ke keranjang.
     * Jika item sudah ada, jumlahnya ditambah (tidak duplikat).
     * Kelas Diskon tidak bisa dipesan langsung.
     */
    public void tambahItem(MenuItem item, int jumlah) {
        if (item instanceof Diskon)
            throw new IllegalArgumentException("Promo diskon tidak bisa dipesan langsung.");
        if (jumlah <= 0)
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");

        for (ItemPesanan ip : daftarPesanan) {
            if (ip.item.getNama().equalsIgnoreCase(item.getNama())) {
                ip.jumlah += jumlah;
                return;
            }
        }
        daftarPesanan.add(new ItemPesanan(item, jumlah));
    }

    /** Apakah keranjang kosong? */
    public boolean kosong() { return daftarPesanan.isEmpty(); }

    /** Reset keranjang. */
    public void reset() { daftarPesanan.clear(); }

    // ── Hitung total ─────────────────────────────────────────

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan ip : daftarPesanan)
            total += ip.item.getHarga() * ip.jumlah;
        return total;
    }

    // ── Struk ke konsol ──────────────────────────────────────

    /**
     * Menghitung dan mencetak struk ke konsol.
     * Diskon diambil dari daftar promo (ArrayList<Diskon>) yang dikelola Menu.
     * Jika tidak ada promo, cek logika bawaan (>50rb = gratis 1 minuman, >100rb = 10%).
     */
    public void cetakStruk(ArrayList<Diskon> promoList) {
        String[] baris = bangunBarisStruk(promoList);
        for (String b : baris) System.out.println(b);
    }

    /**
     * Menyimpan struk ke file teks di folder "struk/".
     * Nama file mengandung timestamp agar tidak tertimpa.
     */
    public void simpanStruk(ArrayList<Diskon> promoList) {
        new File(FILE_STRUK_DIR).mkdirs();
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String namaFile = FILE_STRUK_DIR + "struk_" + timestamp + ".txt";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            for (String b : bangunBarisStruk(promoList)) {
                bw.write(b);
                bw.newLine();
            }
            System.out.println("  [✓] Struk disimpan ke '" + namaFile + "'.");
        } catch (IOException e) {
            System.out.println("  [!] Gagal menyimpan struk: " + e.getMessage());
        }
    }

    // ── Internal: bangun baris struk ─────────────────────────

    private String[] bangunBarisStruk(ArrayList<Diskon> promoList) {
        double totalKeseluruhan = hitungTotal();

        // Tentukan diskon yang berlaku
        String namaDiskon   = "";
        double nilaiDiskon  = 0;
        boolean gratis1Min  = false;
        String  namaMinGratis = "";
        double  hargaMinGratis = 0;

        // Cek promo dari daftar Diskon (custom dari pemilik)
        if (!promoList.isEmpty()) {
            // Pakai promo dengan harga minimum tertinggi yang terpenuhi
            Diskon promoTerpilih = null;
            for (Diskon d : promoList) {
                if (totalKeseluruhan >= d.getHarga()) {
                    if (promoTerpilih == null || d.getHarga() > promoTerpilih.getHarga())
                        promoTerpilih = d;
                }
            }
            if (promoTerpilih != null) {
                namaDiskon  = promoTerpilih.getNama();
                nilaiDiskon = promoTerpilih.getNilaiDiskon(totalKeseluruhan);
            }
        } else {
            // Logika diskon bawaan
            if (totalKeseluruhan > 100_000) {
                namaDiskon  = "Diskon 10%";
                nilaiDiskon = totalKeseluruhan * 0.10;
            } else if (totalKeseluruhan > 50_000) {
                // Gratis 1 minuman pertama di keranjang
                for (ItemPesanan ip : daftarPesanan) {
                    if (ip.item.getKategori().equalsIgnoreCase("minuman")) {
                        gratis1Min     = true;
                        namaMinGratis  = ip.item.getNama();
                        hargaMinGratis = ip.item.getHarga();
                        nilaiDiskon    = hargaMinGratis;
                        namaDiskon     = "Beli 1 Gratis 1 Minuman";
                        break;
                    }
                }
            }
        }

        double totalSetelahDiskon = totalKeseluruhan - nilaiDiskon;
        double pajak              = totalSetelahDiskon * PAJAK;
        double grandTotal         = totalSetelahDiskon + pajak + BIAYA_LAYANAN;

        // Susun baris struk
        ArrayList<String> baris = new ArrayList<>();
        baris.add("");
        baris.add(pad('=', 52));
        baris.add("                   STRUK PESANAN");
        baris.add("                 WARUNG BAHAGIA");
        baris.add(pad('=', 52));
        baris.add(String.format("  %-22s %4s  %10s  %10s",
            "Item", "Qty", "Harga", "Subtotal"));
        baris.add(pad('-', 52));

        for (ItemPesanan ip : daftarPesanan) {
            double subtotal = ip.item.getHarga() * ip.jumlah;
            baris.add(String.format("  %-22s %4dx  %s  %s",
                ip.item.getNama(), ip.jumlah,
                MenuItem.rupiahFormat(ip.item.getHarga()),
                MenuItem.rupiahFormat(subtotal)));
        }

        baris.add(pad('-', 52));
        baris.add(String.format("  %-38s %s", "Total Keseluruhan:", MenuItem.rupiahFormat(totalKeseluruhan)));

        if (nilaiDiskon > 0) {
            baris.add("");
            if (gratis1Min) {
                baris.add("  *** SELAMAT! BELI 1 GRATIS 1 MINUMAN ***");
                baris.add(String.format("  Gratis 1x %-28s -%s",
                    namaMinGratis + ":", MenuItem.rupiahFormat(hargaMinGratis)));
            } else {
                baris.add("  *** SELAMAT! PROMO BERLAKU: " + namaDiskon + " ***");
                baris.add(String.format("  %-38s -%s", namaDiskon + ":", MenuItem.rupiahFormat(nilaiDiskon)));
            }
            baris.add(String.format("  %-38s %s", "Total Setelah Diskon:", MenuItem.rupiahFormat(totalSetelahDiskon)));
        } else {
            baris.add("  (Tidak ada diskon)");
        }

        baris.add(pad('-', 52));
        baris.add(String.format("  %-38s %s", "Pajak 10%:", MenuItem.rupiahFormat(pajak)));
        baris.add(String.format("  %-38s %s", "Biaya Pelayanan:", MenuItem.rupiahFormat(BIAYA_LAYANAN)));
        baris.add(pad('=', 52));
        baris.add(String.format("  %-38s %s", "GRAND TOTAL:", MenuItem.rupiahFormat(grandTotal)));
        baris.add(pad('=', 52));
        baris.add("        Terima kasih telah berkunjung!");
        baris.add(pad('=', 52));
        baris.add("");

        return baris.toArray(new String[0]);
    }

    private static String pad(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }

    // ── Getter daftar pesanan (untuk keperluan lain) ─────────
    public ArrayList<MenuItem> getItemList() {
        ArrayList<MenuItem> list = new ArrayList<>();
        for (ItemPesanan ip : daftarPesanan) list.add(ip.item);
        return list;
    }
}
