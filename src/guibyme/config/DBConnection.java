package guibyme.config;

/**
 * Class DBConnection digunakan untuk menghubungkan aplikasi ke database MySQL.
 * Class ini menerapkan konsep Singleton, sehingga hanya ada satu koneksi
 * database yang digunakan oleh seluruh aplikasi.
 *
 * Menggunakan pola desain Singleton agar tidak terjadi banyak koneksi
 * yang terbuka sekaligus, yang dapat memboroskan sumber daya server.
 */
public class DBConnection {

    // ===================== KONFIGURASI DATABASE =====================

    // Alamat server database (localhost berarti database berada di komputer sendiri)
    private static final String HOST = "localhost";

    // Port default MySQL — standar port yang digunakan MySQL Server
    private static final String PORT = "3306";

    // Nama database yang akan digunakan oleh aplikasi kasir ini
    private static final String DB_NAME = "kasir_db";

    // Username untuk login ke MySQL — "root" adalah akun administrator default
    private static final String USERNAME = "root";

    // Password MySQL (kosong karena instalasi default MySQL tidak menggunakan password)
    private static final String PASSWORD = "Bujang#5567";

    /**
     * URL koneksi JDBC yang dibentuk dari komponen HOST, PORT, dan DB_NAME di atas.
     *
     * Parameter tambahan pada URL:
     * - useSSL=false          : menonaktifkan SSL karena koneksi lokal tidak memerlukannya
     * - serverTimezone=Asia/Jakarta : memastikan zona waktu database sesuai WIB
     *
     * Hasil akhir URL: jdbc:mysql://localhost:3306/kasir_db?useSSL=false&serverTimezone=Asia/Jakarta
     */
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&serverTimezone=Asia/Jakarta";


    // ===================== SINGLETON =====================

    /**
     * Variabel statis yang menyimpan satu-satunya objek Connection.
     * Dideklarasikan static agar dibagi oleh seluruh aplikasi (bukan per-objek).
     * Awalnya null karena koneksi belum pernah dibuat.
     */
    private static java.sql.Connection instance = null;


    // ===================== MEMUAT DRIVER MYSQL =====================

    /**
     * Static initializer block — dieksekusi SATU KALI saat class ini pertama kali dimuat JVM.
     * Tujuannya adalah mendaftarkan driver JDBC MySQL ke dalam sistem Java,
     * sehingga DriverManager tahu cara membuat koneksi ke MySQL.
     */
    static {
        try {
            // Memuat kelas driver JDBC MySQL secara dinamis menggunakan nama fully-qualified.
            // Ini diperlukan agar java.sql.DriverManager dapat menemukan dan menggunakan
            // driver MySQL saat membuat koneksi di method getInstance().
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {
            // Jika driver tidak ditemukan di classpath (JAR MySQL Connector belum ditambahkan),
            // lemparkan RuntimeException agar program segera berhenti dengan pesan yang jelas.
            throw new RuntimeException(
                    "Driver MySQL JDBC tidak ditemukan di classpath: com.mysql.cj.jdbc.Driver", e);
        }
    }


    /**
     * Constructor dibuat private agar tidak ada kode lain yang bisa
     * membuat objek DBConnection dengan kata kunci "new".
     * Ini adalah syarat utama pola desain Singleton.
     */
    private DBConnection() {}


    /**
     * Method untuk mendapatkan satu-satunya objek koneksi database (Singleton).
     *
     * Logika:
     * 1. Jika koneksi belum pernah dibuat (null) → buat koneksi baru.
     * 2. Jika koneksi sebelumnya sudah ditutup (isClosed) → buat koneksi baru.
     * 3. Jika koneksi masih aktif → langsung kembalikan koneksi yang ada.
     *
     * @return objek {@link java.sql.Connection} yang aktif ke database
     * @throws java.sql.SQLException jika koneksi ke database gagal dibuat
     */
    /**
     * Mengembalikan satu-satunya instance koneksi database (Singleton, thread-safe).
     * Menggunakan synchronized agar aman diakses dari beberapa thread sekaligus.
     *
     * @return Connection yang aktif
     * @throws java.sql.SQLException jika koneksi gagal dibuat
     */
    public static synchronized java.sql.Connection getInstance() throws java.sql.SQLException {
        if (instance == null || instance.isClosed()) {
            instance = java.sql.DriverManager.getConnection(URL, USERNAME, PASSWORD);
        }
        return instance;
    }
}
