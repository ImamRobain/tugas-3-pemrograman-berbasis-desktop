public class Makanan extends MenuItem {

    private String jenisMakanan; 

    public Makanan(String nama, double harga, String jenisMakanan) {
        super(nama, harga, "makanan");
        this.jenisMakanan = (jenisMakanan == null || jenisMakanan.isBlank())
                            ? "umum" : jenisMakanan;
    }

    public String getJenisMakanan()              { return jenisMakanan; }
    public void   setJenisMakanan(String jenis)  { this.jenisMakanan = jenis; }

    @Override
    public void tampilMenu() {
        System.out.printf("  [Makanan] %-22s %s  (Jenis: %s)%n",
            getNama(), rupiahFormat(getHarga()), jenisMakanan);
    }

    @Override
    public String toFileString() {
        return "MAKANAN|" + getNama() + "|" + getHarga() + "|" + jenisMakanan;
    }

    public static Makanan fromFileString(String baris) {
        String[] parts = baris.split("\\|");
        if (parts.length < 4) throw new IllegalArgumentException("Format file Makanan tidak valid: " + baris);
        String nama  = parts[1];
        double harga = Double.parseDouble(parts[2]);
        String jenis = parts[3];
        return new Makanan(nama, harga, jenis);
    }
}
