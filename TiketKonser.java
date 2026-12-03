import java.util.Locale;
import java.util.Scanner;

public class TiketKonser {
    static final int HARGA_REGULER = 150000;
    static final int HARGA_FESTIVAL = 300000;
    static final int HARGA_VIP = 750000;
    static final int BIAYA_ADMIN = 5000;
    static final int KUOTA = 50;
    static final int BATAS_TERBATAS = 20;
    static final int MAX_TIKET = 10;
    static final int MAX_DATA = 20;
    static final int MAX_PENONTON = 10;
    static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan;
        do {
            tampilkanMenuUtama();
            pilihan = (int) Math.min(bacaNonNegatif("Pilih menu: "), 99);
            switch (pilihan) {
                case 1: menuPemesanan(); break;
                case 2: menuRekapPenjualan(); break;
                case 3: menuAnggaranRombongan(); break;
                case 4: tampilkanInfo(); break;
                case 5: System.out.println("Program selesai. Selamat menonton!"); break;
                default: System.out.println("[ERROR] Pilihan menu tidak valid! Pilih angka 1 - 5.");
            }
            if (pilihan != 5) {
                System.out.print("Tekan Enter untuk kembali ke menu...");
                sc.nextLine();
            }
        } while (pilihan != 5);
    }

    static void tampilkanMenuUtama() {
        System.out.println();
        System.out.println("=== SISTEM PEMESANAN TIKET KONSER ===");
        System.out.println("1. Pemesanan Tiket");
        System.out.println("2. Rekap Penjualan Tiket");
        System.out.println("3. Anggaran Tiket Rombongan");
        System.out.println("4. Informasi Program");
        System.out.println("5. Keluar");
    }

    static void menuPemesanan() {
        System.out.println("--- Pemesanan Tiket ---");
        System.out.println("1. Reguler  (" + rp(HARGA_REGULER) + ")");
        System.out.println("2. Festival (" + rp(HARGA_FESTIVAL) + ")");
        System.out.println("3. VIP      (" + rp(HARGA_VIP) + ")");
        int kat = bacaRentang("Pilih kategori (1-3): ", 1, 3);
        int jumlah = bacaJumlah("Jumlah tiket (1-" + MAX_TIKET + "): ", MAX_TIKET);

        long harga = hargaKategori(kat);
        long subtotal = harga * jumlah;
        int persen = hitungDiskon(jumlah);
        long diskon = subtotal * persen / 100;
        long admin = (long) BIAYA_ADMIN * jumlah;
        long total = subtotal - diskon + admin;

        System.out.println("Kategori      : " + namaKategori(kat));
        System.out.println("Subtotal      : " + rp(subtotal));
        System.out.println(String.format("%-14s: ", "Diskon (" + persen + "%)") + rp(diskon));
        System.out.println("Biaya admin   : " + rp(admin));
        System.out.println("Total bayar   : " + rp(total));
        System.out.println("Jenis pesanan : " + klasifikasiPesanan(jumlah));

        long bayar = bacaNonNegatif("Uang bayar (Rp): ");
        if (bayar >= total) {
            System.out.println("Status        : LUNAS, kembalian " + rp(bayar - total));
        } else {
            System.out.println("Status        : KURANG " + rp(total - bayar));
        }
    }

    static void menuRekapPenjualan() {
        System.out.println("--- Rekap Penjualan Tiket ---");
        int n = bacaJumlah("Jumlah pesanan (1-" + MAX_DATA + "): ", MAX_DATA);
        int[] kat = new int[n];
        int[] qty = new int[n];
        int totalTiket = 0, idxMax = 0;
        long pendapatan = 0;
        int[] perKategori = new int[4];

        for (int k = 0; k < n; k++) {
            System.out.println("Pesanan ke-" + (k + 1));
            kat[k] = bacaRentang("  Kategori (1-3): ", 1, 3);
            qty[k] = bacaJumlah("  Jumlah tiket (1-" + MAX_TIKET + "): ", MAX_TIKET);
            totalTiket += qty[k];
            pendapatan += (long) hargaKategori(kat[k]) * qty[k];
            perKategori[kat[k]] += qty[k];
            if (qty[k] > qty[idxMax]) idxMax = k;
        }
        int min = qty[0];
        for (int k = 1; k < n; k++) {
            if (qty[k] < min) min = qty[k];
        }
        double rata = (double) totalTiket / n;
        int sisa = KUOTA - totalTiket;

        System.out.println("No | Kategori | Jumlah");
        for (int k = 0; k < n; k++) {
            System.out.println((k + 1) + "  | " + namaKategori(kat[k]) + " | " + qty[k]);
        }
        System.out.println("Total tiket   : " + totalTiket);
        System.out.println("Pendapatan    : " + rp(pendapatan));
        System.out.println("Min per pesan : " + min);
        System.out.println("Maks per pesan: " + qty[idxMax] + " (pesanan ke-" + (idxMax + 1) + ")");
        System.out.println("Rata-rata     : " + String.format(Locale.US, "%.2f", rata) + " tiket/pesanan");
        System.out.println("Reguler " + perKategori[1] + ", Festival " + perKategori[2] + ", VIP " + perKategori[3]);
        System.out.println("Sisa kuota    : " + Math.max(sisa, 0));
        System.out.println("Status kuota  : " + klasifikasiKuota(sisa));
    }

    static void menuAnggaranRombongan() {
        System.out.println("--- Anggaran Tiket Rombongan ---");
        int n = bacaJumlah("Jumlah penonton (1-" + MAX_PENONTON + "): ", MAX_PENONTON);
        String[] nama = new String[n];
        long[] biaya = new long[n];
        long total = 0;
        int idxMax = 0, k = 0;

        while (k < n) {
            System.out.println("Penonton ke-" + (k + 1));
            nama[k] = bacaNama("  Nama: ");
            int kat = bacaRentang("  Kategori (1-3): ", 1, 3);
            biaya[k] = hargaKategori(kat) + BIAYA_ADMIN;
            total += biaya[k];
            if (biaya[k] > biaya[idxMax]) idxMax = k;
            k++;
        }
        long anggaran = bacaNonNegatif("Anggaran (Rp): ");

        System.out.println("Rincian biaya (tiket + admin):");
        for (int i = 0; i < n; i++) {
            System.out.println((i + 1) + ". " + nama[i] + " : " + rp(biaya[i]));
        }
        System.out.println("Total biaya   : " + rp(total));
        System.out.println("Termahal      : " + nama[idxMax] + " (" + rp(biaya[idxMax]) + ")");
        System.out.println("Rata-rata     : " + rp(total / n));
        if (anggaran >= total) {
            System.out.println("Status        : CUKUP, sisa " + rp(anggaran - total));
        } else {
            System.out.println("Status        : KURANG " + rp(total - anggaran));
        }
    }

    static void tampilkanInfo() {
        System.out.println("--- Informasi Program ---");
        System.out.println("Total = (harga x jumlah) - diskon + (admin x jumlah)");
        System.out.println("Diskon: 3-4 tiket 5%, 5 tiket ke atas 10%");
        System.out.println("Jenis pesanan: PERORANGAN (<3), KELOMPOK (3-5), ROMBONGAN (>5)");
        System.out.println("Kuota sesi: " + KUOTA + " tiket; TERSEDIA (sisa >" + BATAS_TERBATAS
                + "), TERBATAS (1-" + BATAS_TERBATAS + "), HABIS (0)");
    }

    static int hitungDiskon(int jumlah) {
        if (jumlah >= 5) return 10;
        else if (jumlah >= 3) return 5;
        else return 0;
    }

    static long hargaKategori(int kat) {
        switch (kat) {
            case 1: return HARGA_REGULER;
            case 2: return HARGA_FESTIVAL;
            default: return HARGA_VIP;
        }
    }

    static String namaKategori(int kat) {
        switch (kat) {
            case 1: return "Reguler";
            case 2: return "Festival";
            default: return "VIP";
        }
    }

    static String klasifikasiPesanan(int jumlah) {
        if (jumlah < 3) return "PERORANGAN";
        else if (jumlah <= 5) return "KELOMPOK";
        else return "ROMBONGAN";
    }

    static String klasifikasiKuota(int sisa) {
        if (sisa <= 0) return "HABIS";
        else if (sisa <= BATAS_TERBATAS) return "TERBATAS";
        else return "TERSEDIA";
    }

    static String rp(long x) {
        return "Rp " + String.format(Locale.US, "%,d", x);
    }

    static long bacaNonNegatif(String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = sc.nextLine().trim();
            try {
                long x = Long.parseLong(s);
                if (x < 0) {
                    System.out.println("[ERROR] Nilai tidak boleh negatif!");
                } else {
                    return x;
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Input harus berupa angka!");
            }
        }
    }

    static int bacaRentang(String pesan, int min, int max) {
        while (true) {
            long x = bacaNonNegatif(pesan);
            if (x < min || x > max) {
                System.out.println("[ERROR] Pilihan harus antara " + min + " dan " + max + "!");
            } else {
                return (int) x;
            }
        }
    }

    static int bacaJumlah(String pesan, int max) {
        while (true) {
            long x = bacaNonNegatif(pesan);
            if (x == 0) {
                System.out.println("[ERROR] Nilai tidak boleh nol (pembagian dengan nol)!");
            } else if (x > max) {
                System.out.println("[ERROR] Jumlah harus antara 1 dan " + max + "!");
            } else {
                return (int) x;
            }
        }
    }

    static String bacaNama(String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("[ERROR] Nama tidak boleh kosong!");
            } else {
                return s;
            }
        }
    }
}
