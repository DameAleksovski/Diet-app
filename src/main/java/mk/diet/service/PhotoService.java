package mk.diet.service;

import mk.diet.model.ProgressPhoto;
import mk.diet.repo.ProgressPhotoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Чување на слики од напредокот на диск (папка {@code diet.photos-dir}). */
@Service
@Transactional
public class PhotoService {

    /** Дозволени формати и нивната екстензија. */
    static final Map<String, String> ALLOWED = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp",
            "image/gif", "gif");

    private final ProgressPhotoRepository photos;
    private final Path dir;

    public PhotoService(ProgressPhotoRepository photos, @Value("${diet.photos-dir:./data/photos}") String dir) {
        this.photos = photos;
        this.dir = Path.of(dir).toAbsolutePath().normalize();
    }

    public ProgressPhoto upload(MultipartFile file, LocalDate date, Double weightKg, String note) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Избери слика.");
        }
        String type = file.getContentType();
        String ext = type == null ? null : ALLOWED.get(type.toLowerCase());
        if (ext == null || !looksLikeImage(file)) {
            throw new IllegalArgumentException("Дозволени се само JPG, PNG, WEBP или GIF слики.");
        }
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + "." + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.resolve(name));
        }
        ProgressPhoto p = new ProgressPhoto();
        p.setDate(date != null ? date : LocalDate.now());
        p.setFileName(name);
        p.setContentType(type.toLowerCase());
        p.setWeightKg(weightKg);
        p.setNote(note == null || note.isBlank() ? null : note.strip().substring(0, Math.min(200, note.strip().length())));
        return photos.save(p);
    }

    @Transactional(readOnly = true)
    public List<ProgressPhoto> all() {
        return photos.findAllByOrderByDateDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<ProgressPhoto> allAscending() {
        return photos.findAllByOrderByDateAscIdAsc();
    }

    @Transactional(readOnly = true)
    public Optional<ProgressPhoto> find(Long id) {
        return photos.findById(id);
    }

    public Path pathOf(ProgressPhoto p) {
        Path path = dir.resolve(p.getFileName()).normalize();
        if (!path.startsWith(dir)) {
            throw new IllegalStateException("Невалидна патека");
        }
        return path;
    }

    public void delete(Long id) throws IOException {
        Optional<ProgressPhoto> p = photos.findById(id);
        if (p.isPresent()) {
            Files.deleteIfExists(pathOf(p.get()));
            photos.delete(p.get());
        }
    }

    /** Проверка на „magic bytes“ за да не се прифати друга датотека со лажен тип. */
    private static boolean looksLikeImage(MultipartFile file) throws IOException {
        byte[] h = new byte[12];
        int n;
        try (InputStream in = file.getInputStream()) {
            n = in.readNBytes(h, 0, h.length);
        }
        if (n < 4) return false;
        boolean jpg = (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8;
        boolean png = (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
        boolean gif = h[0] == 'G' && h[1] == 'I' && h[2] == 'F';
        boolean webp = n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
        return jpg || png || gif || webp;
    }
}
