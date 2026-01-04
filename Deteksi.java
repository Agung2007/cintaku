public class Deteksi {

    public static String analisis(int tidur, int screenTime, int aktivitas, int air) {
        int skor = 0;
        StringBuilder hasil = new StringBuilder();

        // ANALISIS TIDUR
        if (tidur >= 7 && tidur <= 9) skor += 2;
        else if (tidur >= 5) skor += 1;
        else skor -= 2;

        // ANALISIS SCREEN TIME
        if (screenTime <= 4) skor += 2;
        else if (screenTime <= 6) skor += 0;
        else skor -= 2;

        // ANALISIS AKTIVITAS
        if (aktivitas >= 30) skor += 2;
        else if (aktivitas >= 15) skor += 1;
        else skor -= 1;

        // ANALISIS AIR
        if (air >= 8) skor += 2;
        else if (air >= 5) skor += 1;
        else skor -= 1;

        // STATUS
        String status;
        if (skor >= 6) status = "SEHAT ✅";
        else if (skor >= 2) status = "PERLU PERBAIKAN ⚠️";
        else status = "TIDAK SEHAT ❌";

                // OUTPUT 
        hasil.append("Skor Kebiasaan : ").append(skor).append("\n");
        hasil.append("Status         : ").append(status).append("\n\n");
        hasil.append("Saran:\n");

        String[] saran = new String[4];

        saran[0] = (tidur < 7) ? "- Kurangi begadang." : "";
        saran[1] = (screenTime > 6) ? "- Kurangi screen time." : "";
        saran[2] = (aktivitas < 30) ? "- Tingkatkan aktivitas fisik." : "";
        saran[3] = (air < 8) ? "- Perbanyak minum air." : "";

        for (int i = 0; i < saran.length; i++) {
            if (!saran[i].equals("")) {
                hasil.append(saran[i]).append("\n");
            }
        }

        return hasil.toString();
    }
}
