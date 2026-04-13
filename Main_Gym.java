package PraktikumPemlan;

import java.util.*;

abstract class Member {
    private String id;
    private String nama;
    private int saldo;

    public Member(String id, String nama) {
        this.id = id;
        this.nama = nama;
        saldo = 0;
    }

    public String getId() {
        return id;
    }

    public int getSaldo() {
        return saldo;
    }

    public void topUp(int jumlah) {
        saldo += jumlah;
    }

    public String getInfo() {
        return id + " | " + nama + " | " + getTipe() + " | saldo: " + saldo;
    }

    public int buy(String layanan, int sesi) {
        int harga = getHarga(layanan);
        if (harga == -1) return -1; // layanan tidak valid

        int hargaDasar = harga * sesi;

        int total = hitungPembayaran(hargaDasar, sesi);

        if (saldo < total) return -2; // saldo tidak cukup

        saldo -= total;
        return total;
    }

    protected int getHarga(String layanan) {
    switch (layanan) {
            case "cardio": return 20000;
            case "yoga": return 25000;
            case "personal_training": return 40000;
            default: return -1;
        }
    }

    public abstract int hitungPembayaran(int hargaDasar, int sesi);
    public abstract String getTipe();
}

class Regular extends Member {

    public Regular(String id, String nama) {
        super(id, nama);
    }

    @Override
    public int hitungPembayaran(int hargaDasar, int sesi) {
        int diskon = 0;

        if (sesi > 5) {
            diskon = (int)(0.1 * hargaDasar);
        }

        int subtotal = hargaDasar - diskon;
        int pajak = (int)(0.05 * subtotal);

        return Math.max(subtotal + pajak, 0);
    }

    @Override
    public String getTipe() {
        return "REGULER";
    }
}

class VIP extends Member {

    public VIP(String id, String nama) {
        super(id, nama);
    }

    @Override 
    public int hitungPembayaran(int hargaDasar, int sesi) {
        int diskon = (int)(0.15 * hargaDasar);

        if (sesi > 5) {
            diskon += (int)(0.1 * hargaDasar);
        }

        int subtotal = hargaDasar - diskon;
        int pajak = (int)(0.05 * subtotal);

        return Math.max(subtotal + pajak, 0);

    }
    
    @Override
    public String getTipe() {
        return "VIP";
    }
}

class GymSystem {
    private List<Member> members = new ArrayList<>();

    public Member cariMember(String id) {
        for (Member m : members) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }

    public void tambahMember(String tipe, String id, String nama) {
        if (cariMember(id) != null) {
            System.out.println("Member sudah terdaftar");
            return;
        }

        Member m;
        if (tipe.equals("REGULER")) {
            m = new Regular(id, nama);
        } else {
            m = new VIP(id, nama);
        }

        members.add(m);
        System.out.println(tipe + " " + id + " berhasil ditambahkan");
    }

    public void topUp(String id, int jumlah) {
        Member m = cariMember(id);

        if (m == null) {
            System.out.println("Member tidak ditemukan");
            return;
        }

        m.topUp(jumlah);
        System.out.println("Saldo " + id + ": " + m.getSaldo());
    }

    public void buy(String id, String layanan, int sesi) {
        Member m = cariMember(id);

        if (m == null) {
            System.out.println("Member tidak ditemukan");
            return;
        }

        int result = m.buy(layanan, sesi);

        if (result == -1) {
            System.out.println("Layanan tidak valid");
        } else if (result == -2) {
            System.out.println("Saldo " + id + " tidak cukup");
        } else {
            System.out.println("Total bayar " + id + ": " + result);
            System.out.println("Saldo " + id + ": " + m.getSaldo());
        }
    }

    public void check(String id) {
        Member m = cariMember(id);

        if (m == null) {
            System.out.println("Member tidak ditemukan");
        } else {
            System.out.println(m.getInfo());
        }
    }

    public void count() {
        System.out.println("Total member: " + members.size());
    }
}

public class Main_Gym {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GymSystem gym = new GymSystem();

        int n = sc.nextInt();

        for (int i = 0; i < n; i++) {
            String cmd = sc.next();

            switch (cmd) {
                case "ADD":
                    String tipe = sc.next();
                    String id = sc.next();
                    String nama = sc.next();
                    gym.tambahMember(tipe, id, nama);
                    break;

                case "TOPUP":
                    id = sc.next();
                    int jumlah = sc.nextInt();
                    gym.topUp(id, jumlah);
                    break;

                case "BUY":
                    id = sc.next();
                    String layanan = sc.next();
                    int sesi = sc.nextInt();
                    gym.buy(id, layanan, sesi);
                    break;

                case "CHECK":
                    id = sc.next();
                    gym.check(id);
                    break;

                case "COUNT":
                    gym.count();
                    break;
            }
        }
    }
}