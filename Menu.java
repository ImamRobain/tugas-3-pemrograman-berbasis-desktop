import java.util.ArrayList;
import java.io.*;

public class Menu {

    private ArrayList<MenuItem> daftarItem;
    private static final String FILE_MENU = "menu.txt";

    public Menu() {
        daftarItem = new ArrayList<>();
    }

    public void tambahItem(MenuItem item) {
        if (item == null) throw new IllegalArgumentException("Item tidak boleh null.");
        daftarItem.add(item);
    }

    public MenuItem cariItem(String nama) throws MenuItemNotFoundException {
        for (MenuItem item : daftarItem) {
            if (item.getNama().equalsIgnoreCase(nama)) return item;
        }
        throw new MenuItemNotFoundException("Menu '" + nama + "' tidak ditemukan.");
    }

    public MenuItem getItem(int index) {
        if (index < 0 || index >= daftarItem.size())
            throw new IndexOutOfBoundsException("Nomor menu tidak valid: " + (index + 1));
        return daftarItem.get(index);
    }

    public void ubahHarga(int index, double hargaBaru) {
        getItem(index).setHarga(hargaBaru);
    }

    public void hapusItem(int index) {
        if (index < 0 || index >= daftarItem.size())
            throw new IndexOutOfBoundsException("Nomor menu tidak valid.");
        daftarItem.remove(index);
    }

    public int jumlahItem() { return daftarItem.size(); }

    public ArrayList<MenuItem> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    public void tampilkanSemua() {
        System.out.println();
        garis('=', 52);
        System.out.printf("  %-4s %-24s %s%n", "No.", "Nama Menu", "Harga / Info");
        garis('=', 52);

        tampilkanPerKategori("makanan",  "[ MAKANAN ]");
        tampilkanPerKategori("minuman",  "[ MINUMAN ]");
        tampilkanPerKategori("diskon",   "[ PROMO / DISKON ]");

        garis('=', 52);
        System.out.println();
    }

    private void tampilkanPerKategori(String kategori, String label) {
        boolean adaItem = false;
        for (MenuItem item : daftarItem) {
            if (item.getKategori().equalsIgnoreCase(kategori)) { adaItem = true; break; }
        }
        if (!adaItem) return;

        System.out.println("  " + label);
        garis('-', 52);
        for (int i = 0; i < daftarItem.size(); i++) {
            MenuItem item = daftarItem.get(i);
            if (item.getKategori().equalsIgnoreCase(kategori)) {
                System.out.printf("  [%2d] ", i + 1);
                item.tampilMenu(); // polymorphism
            }
        }
        System.out.println();
    }

    public void simpanKeFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_MENU))) {
            for (MenuItem item : daftarItem) {
                bw.write(item.toFileString());
                bw.newLine();
            }
            System.out.println("  [✓] Daftar menu berhasil disimpan ke '" + FILE_MENU + "'.");
        } catch (IOException e) {
            System.out.println("  [!] Gagal menyimpan menu: " + e.getMessage());
        }
    }

    public void muatDariFile() {
        File file = new File(FILE_MENU);
        if (!file.exists()) {
            System.out.println("  [i] File menu tidak ditemukan, memulai dengan menu kosong.");
            return;
        }
        daftarItem.clear();
        int berhasil = 0, gagal = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                baris = baris.trim();
                if (baris.isEmpty()) continue;
                try {
                    String tipe = baris.split("\\|")[0].toUpperCase();
                    switch (tipe) {
                        case "MAKANAN": daftarItem.add(Makanan.fromFileString(baris)); berhasil++; break;
                        case "MINUMAN": daftarItem.add(Minuman.fromFileString(baris)); berhasil++; break;
                        case "DISKON":  daftarItem.add(Diskon.fromFileString(baris));  berhasil++; break;
                        default:
                            System.out.println("  [!] Tipe tidak dikenal, baris dilewati: " + baris);
                            gagal++;
                    }
                } catch (Exception e) {
                    System.out.println("  [!] Baris rusak dilewati (" + e.getMessage() + "): " + baris);
                    gagal++;
                }
            }
        } catch (IOException e) {
            System.out.println("  [!] Gagal memuat menu: " + e.getMessage());
            return;
        }
        System.out.printf("  [✓] Menu dimuat: %d item berhasil%s.%n",
            berhasil, gagal > 0 ? ", " + gagal + " baris gagal" : "");
    }

    static void garis(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < panjang; i++) sb.append(karakter);
        System.out.println(sb.toString());
    }
}