import java.util.Scanner;
import java.util.ArrayList;

public class Main {

    static Scanner sc      = new Scanner(System.in);
    static Menu    menu    = new Menu();
    static Pesanan pesanan = new Pesanan();

    public static void main(String[] args) {
        menu.muatDariFile();
        if (menu.jumlahItem() == 0) inisialisasiMenu();

        menuUtama();
        sc.close();
    }


    static void inisialisasiMenu() {
        // Makanan
        menu.tambahItem(new Makanan("Nasi Padang",  15000, "nasi"));
        menu.tambahItem(new Makanan("Ayam Bakar",   20000, "bakar"));
        menu.tambahItem(new Makanan("Mie Goreng",   12000, "mie"));
        menu.tambahItem(new Makanan("Nasi Goreng",  13000, "nasi"));
        menu.tambahItem(new Makanan("Soto Ayam",    14000, "berkuah"));
        // Minuman
        menu.tambahItem(new Minuman("Es Teh Manis",  5000, "es"));
        menu.tambahItem(new Minuman("Jus Alpukat",  12000, "jus"));
        menu.tambahItem(new Minuman("Es Jeruk",      7000, "es"));
        menu.tambahItem(new Minuman("Air Mineral",   4000, "air"));
        menu.tambahItem(new Minuman("Kopi Hitam",    8000, "panas"));
        // Promo default
        menu.tambahItem(new Diskon("Promo Hemat",  50_000, 5));
        menu.tambahItem(new Diskon("Promo Royal", 100_000, 10));
        System.out.println("  [i] Data menu awal dimuat.");
    }

    static void menuUtama() {
        boolean jalan = true;
        while (jalan) {
            garis('=', 46);
            System.out.println("       SELAMAT DATANG DI WARUNG BAHAGIA");
            garis('=', 46);
            System.out.println("  [1] Pemesanan");
            System.out.println("  [2] Manajemen Menu (Pemilik)");
            System.out.println("  [3] Simpan Menu ke File");
            System.out.println("  [0] Keluar");
            garis('-', 46);
            System.out.print("  Pilih menu: ");
            String pilihan = sc.nextLine().trim();

            switch (pilihan) {
                case "1": menuPemesanan();  break;
                case "2": menuManajemen();  break;
                case "3": menu.simpanKeFile(); break;
                case "0":
                    System.out.println("\n  Terima kasih! Sampai jumpa!");
                    jalan = false;
                    break;
                default:
                    System.out.println("  [!] Pilihan tidak valid.\n");
            }
        }
    }

    static void menuPemesanan() {
        pesanan.reset();
        boolean jalan = true;
        while (jalan) {
            garis('=', 46);
            System.out.println("              MENU PEMESANAN");
            garis('=', 46);
            System.out.println("  [1] Lihat Daftar Menu");
            System.out.println("  [2] Tambah Pesanan");
            System.out.println("  [3] Lihat Keranjang & Bayar");
            System.out.println("  [0] Kembali ke Menu Utama");
            garis('-', 46);
            System.out.print("  Pilih menu: ");
            String pilihan = sc.nextLine().trim();

            switch (pilihan) {
                case "1": menu.tampilkanSemua(); break;
                case "2": inputPesanan(); break;
                case "3":
                    if (pesanan.kosong()) {
                        System.out.println("\n  [!] Belum ada pesanan.\n");
                    } else {
                        ArrayList<Diskon> promoList = kumpulkanPromo();
                        pesanan.cetakStruk(promoList);
                        pesanan.simpanStruk(promoList);
                    }
                    break;
                case "0": jalan = false; break;
                default: System.out.println("  [!] Pilihan tidak valid.\n");
            }
        }
    }

    static void inputPesanan() {
        menu.tampilkanSemua();
        System.out.println("  Masukkan nama menu yang ingin dipesan.");
        System.out.println("  Ketik 'selesai' untuk mengakhiri.\n");

        boolean inputJalan = true;
        while (inputJalan) {
            System.out.print("  Nama menu: ");
            String namaInput = sc.nextLine().trim();

            if (namaInput.equalsIgnoreCase("selesai")) {
                System.out.println("  Pesanan selesai diinput.\n");
                inputJalan = false;
                continue;
            }

            MenuItem found;
            try {
                found = menu.cariItem(namaInput);
            } catch (MenuItemNotFoundException e) {
                System.out.println("  [!] " + e.getMessage() + " Coba lagi atau ketik 'selesai'.");
                continue;
            }


            if (found instanceof Diskon) {
                System.out.println("  [!] Promo tidak bisa dipesan sebagai item. Silakan pilih makanan atau minuman.");
                continue;
            }


            int jumlah = inputAngkaPositif("  Jumlah: ");
            if (jumlah == -1) continue;

            try {
                pesanan.tambahItem(found, jumlah);
                System.out.printf("  [✓] %s x%d ditambahkan ke keranjang.%n%n",
                    found.getNama(), jumlah);
            } catch (IllegalArgumentException e) {
                System.out.println("  [!] " + e.getMessage());
            }
        }
    }


    static void menuManajemen() {
        boolean jalan = true;
        while (jalan) {
            garis('=', 46);
            System.out.println("          MANAJEMEN MENU RESTORAN");
            garis('=', 46);
            System.out.println("  [1] Lihat Semua Menu");
            System.out.println("  [2] Tambah Menu Baru");
            System.out.println("  [3] Ubah Harga Menu");
            System.out.println("  [4] Hapus Menu");
            System.out.println("  [0] Kembali");
            garis('-', 46);
            System.out.print("  Pilih menu: ");
            String pilihan = sc.nextLine().trim();

            switch (pilihan) {
                case "1": menu.tampilkanSemua(); break;
                case "2": tambahMenuBaru(); break;
                case "3": ubahHargaMenu(); break;
                case "4": hapusMenu(); break;
                case "0": jalan = false; break;
                default: System.out.println("  [!] Pilihan tidak valid.\n");
            }
        }
    }

    static void tambahMenuBaru() {
        System.out.println("\n  === TAMBAH MENU BARU ===");
        System.out.println("  (Ketik 'selesai' pada Nama untuk berhenti)\n");

        boolean lanjut = true;
        while (lanjut) {
            System.out.print("  Nama menu baru: ");
            String nama = sc.nextLine().trim();
            if (nama.equalsIgnoreCase("selesai")) { lanjut = false; continue; }
            if (nama.isEmpty()) { System.out.println("  [!] Nama tidak boleh kosong."); continue; }

            // Pilih tipe
            String tipe = "";
            while (true) {
                System.out.print("  Tipe (makanan/minuman/diskon): ");
                tipe = sc.nextLine().trim().toLowerCase();
                if (tipe.equals("makanan") || tipe.equals("minuman") || tipe.equals("diskon")) break;
                System.out.println("  [!] Tipe harus 'makanan', 'minuman', atau 'diskon'.");
            }

            String atribut = "";
            if (tipe.equals("makanan")) {
                System.out.print("  Jenis makanan (nasi/mie/bakar/dll): ");
                atribut = sc.nextLine().trim();
            } else if (tipe.equals("minuman")) {
                System.out.print("  Jenis minuman (es/jus/panas/dll): ");
                atribut = sc.nextLine().trim();
            }

            double harga = inputHargaPositif(
                tipe.equals("diskon") ? "  Harga minimum berlakunya promo (Rp): " : "  Harga (Rp): ");
            if (harga == -1) continue;

            double persen = 0;
            if (tipe.equals("diskon")) {
                System.out.print("  Persentase diskon (0-100): ");
                try {
                    persen = Double.parseDouble(sc.nextLine().trim());
                    if (persen < 0 || persen > 100) {
                        System.out.println("  [!] Persen harus antara 0–100.");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  [!] Input tidak valid."); continue;
                }
            }

            System.out.printf("%n  Tambah: %s | %s | Rp %.0f%s ? (Ya/tidak): ",
                tipe, nama, harga, tipe.equals("diskon") ? " | Diskon " + persen + "%" : "");
            if (!sc.nextLine().trim().equalsIgnoreCase("Ya")) {
                System.out.println("  [✗] Dibatalkan.\n"); continue;
            }

            try {
                switch (tipe) {
                    case "makanan": menu.tambahItem(new Makanan(nama, harga, atribut)); break;
                    case "minuman": menu.tambahItem(new Minuman(nama, harga, atribut)); break;
                    case "diskon":  menu.tambahItem(new Diskon(nama, harga, persen));   break;
                }
                System.out.println("  [✓] '" + nama + "' berhasil ditambahkan!\n");
            } catch (IllegalArgumentException e) {
                System.out.println("  [!] " + e.getMessage());
            }
        }
    }

    static void ubahHargaMenu() {
        menu.tampilkanSemua();
        int idx = pilihNomorMenu("ubah harga");
        if (idx == -1) return;

        MenuItem target = menu.getItem(idx);
        System.out.printf("%n  Menu dipilih   : %s%n", target.getNama());
        System.out.printf("  Harga sekarang : %s%n", MenuItem.rupiahFormat(target.getHarga()));

        double hargaBaru = inputHargaPositif("  Harga baru (Rp): ");
        if (hargaBaru == -1) return;

        System.out.printf("%n  Ubah harga '%s' menjadi %s ? (Ya/tidak): ",
            target.getNama(), MenuItem.rupiahFormat(hargaBaru));
        if (sc.nextLine().trim().equalsIgnoreCase("Ya")) {
            try {
                menu.ubahHarga(idx, hargaBaru);
                System.out.println("  [✓] Harga berhasil diubah!\n");
            } catch (Exception e) {
                System.out.println("  [!] " + e.getMessage());
            }
        } else {
            System.out.println("  [✗] Dibatalkan.\n");
        }
    }

    static void hapusMenu() {
        menu.tampilkanSemua();
        int idx = pilihNomorMenu("hapus");
        if (idx == -1) return;

        MenuItem target = menu.getItem(idx);
        System.out.printf("%n  Menu yang akan dihapus: %s (%s) - %s%n",
            target.getNama(), target.getKategori(), MenuItem.rupiahFormat(target.getHarga()));
        System.out.print("  Yakin ingin menghapus? (Ya/tidak): ");

        if (sc.nextLine().trim().equalsIgnoreCase("Ya")) {
            try {
                menu.hapusItem(idx);
                System.out.println("  [✓] Menu '" + target.getNama() + "' berhasil dihapus!\n");
            } catch (IndexOutOfBoundsException e) {
                System.out.println("  [!] " + e.getMessage());
            }
        } else {
            System.out.println("  [✗] Dibatalkan.\n");
        }
    }

    static ArrayList<Diskon> kumpulkanPromo() {
        ArrayList<Diskon> result = new ArrayList<>();
        for (MenuItem item : menu.getDaftarItem()) {
            if (item instanceof Diskon) result.add((Diskon) item);
        }
        return result;
    }

    static int pilihNomorMenu(String aksi) {
        while (true) {
            System.out.printf("  Masukkan nomor menu yang ingin di%s (0 = batal): ", aksi);
            String input = sc.nextLine().trim();
            if (input.equals("0")) { System.out.println("  Dibatalkan.\n"); return -1; }
            try {
                int nomor = Integer.parseInt(input);
                if (nomor >= 1 && nomor <= menu.jumlahItem()) return nomor - 1;
                System.out.printf("  [!] Masukkan angka antara 1 - %d.%n", menu.jumlahItem());
            } catch (NumberFormatException e) {
                System.out.println("  [!] Input tidak valid.");
            }
        }
    }

    static int inputAngkaPositif(String prompt) {
        System.out.print(prompt);
        try {
            int n = Integer.parseInt(sc.nextLine().trim());
            if (n > 0) return n;
            System.out.println("  [!] Jumlah harus lebih dari 0.");
        } catch (NumberFormatException e) {
            System.out.println("  [!] Input tidak valid.");
        }
        return -1;
    }

    static double inputHargaPositif(String prompt) {
        System.out.print(prompt);
        try {
            double h = Double.parseDouble(sc.nextLine().trim());
            if (h > 0) return h;
            System.out.println("  [!] Harga harus lebih dari 0.");
        } catch (NumberFormatException e) {
            System.out.println("  [!] Input tidak valid.");
        }
        return -1;
    }

    static void garis(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(ch);
        System.out.println(sb.toString());
    }
}
