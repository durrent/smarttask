package id.darrent.smarttask.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SpeechParser — Mengurai kalimat speech-to-text menjadi field task.
 *
 * Contoh input:
 *   "Kerjakan tugas kuliah besok jam 10 di kampus sangat penting"
 *
 * Hasil parsing:
 *   title    = "Kerjakan tugas kuliah"
 *   date     = "4/7/2026"  (tanggal besok)
 *   time     = "10:00"
 *   location = "kampus"
 *   priority = "Sangat Penting"
 */
public class SpeechParser {

    // ── Data class untuk menampung hasil parsing ──────────────────────────
    public static class ParsedResult {
        public String title    = "";
        public String date     = "";
        public String time     = "";
        public String location = "";
        public String priority = "Biasa";  // default

        @Override
        public String toString() {
            return "Title: "    + title    + "\n" +
                   "Date: "     + date     + "\n" +
                   "Time: "     + time     + "\n" +
                   "Location: " + location + "\n" +
                   "Priority: " + priority;
        }
    }

    // ── Public API ────────────────────────────────────────────────────────

    /**
     * Parse kalimat speech menjadi ParsedResult.
     *
     * @param speechText teks mentah dari Speech-to-Text
     * @return ParsedResult berisi title, date, time, location, priority
     */
    public static ParsedResult parse(String speechText) {
        ParsedResult result = new ParsedResult();

        if (speechText == null || speechText.trim().isEmpty()) {
            return result;
        }

        // Normalisasi: lowercase, hapus spasi berlebih
        String text = speechText.toLowerCase(new Locale("id", "ID")).trim();
        text = text.replaceAll("\\s+", " ");

        // 1. Ekstrak PRIORITY (cek "sangat penting" sebelum "penting")
        text = extractPriority(text, result);

        // 2. Ekstrak DATE (hari ini, besok, lusa)
        text = extractDate(text, result);

        // 3. Ekstrak TIME (jam ...)
        text = extractTime(text, result);

        // 4. Ekstrak LOCATION (di ...)
        text = extractLocation(text, result);

        // 5. Sisa teks → TITLE
        result.title = cleanTitle(text);

        return result;
    }

    // ── Private helpers ──────────────────────────────────────────────────

    /**
     * Ekstrak prioritas dari teks.
     * Urutan pengecekan: "sangat penting" → "penting" → default "Biasa".
     */
    private static String extractPriority(String text, ParsedResult result) {
        if (text.contains("sangat penting")) {
            result.priority = "Sangat Penting";
            text = text.replace("sangat penting", "");
        } else if (text.contains("penting")) {
            result.priority = "Penting";
            text = text.replace("penting", "");
        } else {
            result.priority = "Biasa";
        }
        return text;
    }

    /**
     * Ekstrak tanggal dari kata kunci relatif.
     * Didukung: "hari ini", "besok", "lusa".
     * Menghasilkan tanggal aktual dalam format d/M/yyyy.
     */
    private static String extractDate(String text, ParsedResult result) {
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", new Locale("id", "ID"));
        Calendar cal = Calendar.getInstance();

        if (text.contains("lusa")) {
            cal.add(Calendar.DAY_OF_MONTH, 2);
            result.date = sdf.format(cal.getTime());
            text = text.replace("lusa", "");
        } else if (text.contains("besok")) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
            result.date = sdf.format(cal.getTime());
            text = text.replace("besok", "");
        } else if (text.contains("hari ini")) {
            result.date = sdf.format(cal.getTime());
            text = text.replace("hari ini", "");
        }

        return text;
    }

    /**
     * Ekstrak waktu dari pola "jam [angka]" atau "jam [angka]:[angka]".
     *
     * Mendukung variasi:
     *   "jam 10"       → 10:00
     *   "jam 10 30"    → 10:30
     *   "jam 14:30"    → 14:30
     *   "jam 2 siang"  → 14:00
     *   "jam 8 malam"  → 20:00
     *   "jam 10 pagi"  → 10:00
     */
    private static String extractTime(String text, ParsedResult result) {
        // Pola 1: "jam HH:MM"
        Pattern patternColon = Pattern.compile("jam\\s+(\\d{1,2}):(\\d{2})");
        Matcher matcherColon = patternColon.matcher(text);
        if (matcherColon.find()) {
            int hour   = Integer.parseInt(matcherColon.group(1));
            int minute = Integer.parseInt(matcherColon.group(2));
            result.time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            text = text.replace(matcherColon.group(), "");
            return text;
        }

        // Pola 2: "jam [angka] [angka]" (jam menit terpisah spasi)
        Pattern patternTwoNum = Pattern.compile("jam\\s+(\\d{1,2})\\s+(\\d{1,2})(?:\\s+(pagi|siang|sore|malam))?");
        Matcher matcherTwoNum = patternTwoNum.matcher(text);
        if (matcherTwoNum.find()) {
            int hour   = Integer.parseInt(matcherTwoNum.group(1));
            int minute = Integer.parseInt(matcherTwoNum.group(2));
            String period = matcherTwoNum.group(3);
            hour = adjustHourByPeriod(hour, period);
            result.time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            text = text.replace(matcherTwoNum.group(), "");
            return text;
        }

        // Pola 3: "jam [angka]" (hanya jam, menit = 00)
        Pattern patternSingle = Pattern.compile("jam\\s+(\\d{1,2})(?:\\s+(pagi|siang|sore|malam))?");
        Matcher matcherSingle = patternSingle.matcher(text);
        if (matcherSingle.find()) {
            int hour = Integer.parseInt(matcherSingle.group(1));
            String period = matcherSingle.group(2);
            hour = adjustHourByPeriod(hour, period);
            result.time = String.format(Locale.getDefault(), "%02d:%02d", hour, 0);
            text = text.replace(matcherSingle.group(), "");
            return text;
        }

        return text;
    }

    /**
     * Sesuaikan jam berdasarkan keterangan waktu (pagi/siang/sore/malam).
     *
     * - "pagi"   → tetap (asumsi 1–11)
     * - "siang"  → +12 jika jam < 12
     * - "sore"   → +12 jika jam < 12
     * - "malam"  → +12 jika jam < 12
     */
    private static int adjustHourByPeriod(int hour, String period) {
        if (period == null) return hour;
        switch (period) {
            case "siang":
            case "sore":
            case "malam":
                if (hour < 12) hour += 12;
                break;
            case "pagi":
            default:
                // tetap
                break;
        }
        return hour;
    }

    /**
     * Ekstrak lokasi dari pola "di [lokasi]".
     *
     * Lokasi diambil sebagai satu atau beberapa kata setelah "di ",
     * berhenti di kata kunci lain atau akhir kalimat.
     *
     * Contoh:
     *   "di kampus"             → "kampus"
     *   "di rumah nenek"        → "rumah nenek"
     *   "di kantor pusat"       → "kantor pusat"
     */
    private static String extractLocation(String text, ParsedResult result) {
        // "di " diikuti satu atau lebih kata (berhenti di akhir string)
        // Kata-kata stop: jam, besok, hari, penting, sangat
        // Karena kita sudah extract priority/date/time sebelumnya,
        // lokasi tinggal mengambil kata setelah "di " sampai akhir frase.
        Pattern pattern = Pattern.compile("\\bdi\\s+([\\w\\s]+?)\\s*$");
        Matcher matcher = pattern.matcher(text.trim());

        if (matcher.find()) {
            result.location = capitalizeWords(matcher.group(1).trim());
            text = text.replace(matcher.group(), "");
        } else {
            // Fallback: "di" di tengah kalimat — ambil 1-3 kata setelah "di"
            Pattern patternMid = Pattern.compile("\\bdi\\s+(\\w+(?:\\s+\\w+){0,2})");
            Matcher matcherMid = patternMid.matcher(text);
            if (matcherMid.find()) {
                result.location = capitalizeWords(matcherMid.group(1).trim());
                text = text.replace(matcherMid.group(), "");
            }
        }

        return text;
    }

    /**
     * Bersihkan sisa teks menjadi judul yang rapi.
     * Hapus spasi berlebih dan capitalize huruf pertama.
     */
    private static String cleanTitle(String text) {
        // Hapus spasi berlebih
        text = text.replaceAll("\\s+", " ").trim();

        if (text.isEmpty()) return "";

        // Capitalize huruf pertama
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    /**
     * Capitalize setiap kata. "rumah nenek" → "Rumah Nenek"
     */
    private static String capitalizeWords(String text) {
        if (text == null || text.isEmpty()) return text;

        String[] words = text.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) sb.append(" ");
            sb.append(word.substring(0, 1).toUpperCase())
              .append(word.substring(1));
        }
        return sb.toString();
    }
}
