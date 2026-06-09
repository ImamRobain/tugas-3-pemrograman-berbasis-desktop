public class Minuman extends MenuItem {

    private String jenisMinuman;

    public Minuman(String nama, double harga, String jenisMinuman) {
        super(nama, harga, "minuman");
        this.jenisMinuman = (jenisMinuman == null || jenisMinuman.isBlank())
                            ? "umum" : jenisMinuman;
    }

    public String getJenisMinuman()              { return jenisMinuman; }
    public void   setJenisMinuman(String jenis)  { this.jenisMinuman = jenis; }

    @Override
    public void tampilMenu() {
        System.out.printf("  [Minuman] %-22s %s  (Jenis: %s)%n",
            getNama(), rupiahFormat(getHarga()), jenisMinuman);
    }


    @Override
    public String toFileString() {
        return "MINUMAN|" + getNama() + "|" + getHarga() + "|" + jenisMinuman;
    }

    public static Minuman fromFileString(String baris) {
        String[] parts = baris.split("\\|");
        if (parts.length < 4) throw new IllegalArgumentException("Format file Minuman tidak valid: " + baris);
        String nama  = parts[1];
        double harga = Double.parseDouble(parts[2]);
        String jenis = parts[3];
        return new Minuman(nama, harga, jenis);
    }
}
