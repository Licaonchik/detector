import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileTypeDetector {

    private record Signature(String type, byte[] bytes) {}

    private static final List<Signature> SIGNATURES = List.of(
            new Signature("jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
            new Signature("png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}),
            new Signature("gif", new byte[]{0x47, 0x49, 0x46, 0x38}),
            new Signature("webp", new byte[]{0x52, 0x49, 0x46, 0x46}), // RIFF (далее WEBP на смещении 8)
            new Signature("mp3", new byte[]{0x49, 0x44, 0x33}),         // ID3
            new Signature("mp3", new byte[]{(byte) 0xFF, (byte) 0xFB}), // MPEG frame
            new Signature("mp3", new byte[]{(byte) 0xFF, (byte) 0xF3}),
            new Signature("mp3", new byte[]{(byte) 0xFF, (byte) 0xF2})
    );

    private static final int MAX_SIGNATURE_LENGTH = 12;

    public static String detectFileType(String filePath) {
        try (FileInputStream in = new FileInputStream(filePath)) {
            byte[] header = in.readNBytes(MAX_SIGNATURE_LENGTH);
            if (header.length == 0) {
                return "Пустой файл";
            }

            // Особая проверка для WebP: RIFF....WEBP
            if (header.length >= 12
                    && header[0] == 0x52 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x46
                    && header[8] == 0x57 && header[9] == 0x45 && header[10] == 0x42 && header[11] == 0x50) {
                return "webp";
            }

            for (Signature sig : SIGNATURES) {
                if (header.length >= sig.bytes().length
                        && Arrays.equals(Arrays.copyOf(header, sig.bytes().length), sig.bytes())) {
                    return sig.type();
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения " + filePath + ": " + e.getMessage());
            return "Ошибка чтения";
        }
        return "Неизвестно";
    }

    public static void main(String[] args) {
        String mp3Path = "C:\\Users\\ROG\\Downloads\\Linkin Park - Lost (hitmos.fm).mp3";
        String webpPath = "C:\\Users\\ROG\\Downloads\\i.webp";

        System.out.println("Тип файла  " + detectFileType(mp3Path));
        System.out.println("Тип файла  " + detectFileType(webpPath));
    }
}