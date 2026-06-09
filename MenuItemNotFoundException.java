/**
 * Exception khusus yang dilempar saat item menu tidak ditemukan.
 * Merupakan checked exception (extends Exception) agar wajib ditangani.
 */
public class MenuItemNotFoundException extends Exception {
    public MenuItemNotFoundException(String pesan) {
        super(pesan);
    }
}
