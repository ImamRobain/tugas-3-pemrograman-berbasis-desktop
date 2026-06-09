public class Diskon extends MenuItem {

    private double persentaseDiskon; // 0–100

    public Diskon(String namaPromo, double hargaMinimum, double persentaseDiskon) {
        super(namaPromo, hargaMinimum, "diskon");
        if (persentaseDiskon < 0 || persentaseDiskon > 100)
            throw new IllegalArgumentException("Persentase diskon harus antara 0 dan 100.");
        this.persentaseDiskon = persentaseDiskon;
    }

    // ── Getter & Setter ─────────────────────────────────────
    public double getPersentaseDiskon()               { return persentaseDiskon; }
    public void   setPersentaseDiskon(double persen)  {
        if (persen < 0 || persen > 100)
            throw new IllegalArgumentException("Persentase diskon harus antara 0 dan 100.");
        this.persentaseDiskon = persen;
    }

    /**
     *
     * @param totalBelanja 
     * @return 
     */
    public double getNilaiDiskon(double totalBelanja) {
        return totalBelanja * (persentaseDiskon / 100.0);
    }

    /**
     * Implementasi polymorphism: menampilkan info promo diskon.
     * getHarga() dipakai sebagai harga minimum pembelian untuk promo berlaku.
     */
    @Override
    public void tampilMenu() {
        System.out.printf("  [Promo]   %-22s Diskon %.0f%%  (Min. belanja: %s)%n",
            getNama(), persentaseDiskon, rupiahFormat(getHarga()));
    }

    /**
     * Format untuk disimpan ke file teks.
     * Format: DISKON|namaPromo|hargaMinimum|persentaseDiskon
     */
    @Override
    public String toFileString() {
        return "DISKON|" + getNama() + "|" + getHarga() + "|" + persentaseDiskon;
    }

    /**
     * Membangun objek Diskon dari baris file.
     */
    public static Diskon fromFileString(String baris) {
        String[] parts = baris.split("\\|");
        if (parts.length < 4) throw new IllegalArgumentException("Format file Diskon tidak valid: " + baris);
        String nama    = parts[1];
        double hargaMin = Double.parseDouble(parts[2]);
        double persen   = Double.parseDouble(parts[3]);
        return new Diskon(nama, hargaMin, persen);
    }
}
