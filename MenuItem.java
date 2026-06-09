public abstract class MenuItem {

    private String nama;
    private double harga;
    private String kategori;

    
    public MenuItem(String nama, double harga, String kategori) {
        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama item tidak boleh kosong.");
        if (harga <= 0)
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        this.nama     = nama;
        this.harga    = harga;
        this.kategori = kategori;
    }

    
    public String getNama()     { return nama; }
    public double getHarga()    { return harga; }
    public String getKategori() { return kategori; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        this.nama = nama;
    }

    public void setHarga(double harga) {
        if (harga <= 0)
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        this.harga = harga;
    }

    public void setKategori(String kategori) { this.kategori = kategori; }

 
    public abstract void tampilMenu();

    public static String rupiahFormat(double angka) {
        long bulat = (long) angka;
        String s   = Long.toString(bulat);
        StringBuilder sb = new StringBuilder();
        int mulai = s.length() % 3;
        if (mulai > 0) sb.append(s, 0, mulai);
        for (int i = mulai; i < s.length(); i += 3) {
            if (sb.length() > 0) sb.append('.');
            sb.append(s, i, i + 3);
        }
        return "Rp " + sb.toString();
    }


    public abstract String toFileString();
}
