package mk.diet.web;

import mk.diet.model.ProgressPhoto;
import mk.diet.model.WeightEntry;
import mk.diet.service.DietService;
import mk.diet.service.PhotoService;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/photos")
public class PhotoController {

    private final PhotoService photos;
    private final DietService diet;

    public PhotoController(PhotoService photos, DietService diet) {
        this.photos = photos;
        this.diet = diet;
    }

    @GetMapping
    public String gallery(Model model) {
        List<ProgressPhoto> asc = photos.allAscending();
        model.addAttribute("photos", photos.all());
        model.addAttribute("first", asc.isEmpty() ? null : asc.get(0));
        model.addAttribute("last", asc.size() < 2 ? null : asc.get(asc.size() - 1));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("currentWeight", diet.latestWeight().map(WeightEntry::getWeightKg).orElse(null));
        return "photos";
    }

    @PostMapping
    public String upload(@RequestParam("file") MultipartFile file,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                         @RequestParam(required = false) Double weightKg,
                         @RequestParam(required = false) String note,
                         RedirectAttributes ra) throws IOException {
        LocalDate day = date != null ? date : LocalDate.now();
        if (weightKg == null) {
            // ако не е внесена тежина, земи го мерењето од тој ден (ако постои)
            weightKg = diet.weightOn(day).map(WeightEntry::getWeightKg).orElse(null);
        }
        if (weightKg != null && (weightKg < 20 || weightKg > 400)) {
            ra.addFlashAttribute("error", "Тежината мора да биде помеѓу 20 и 400 kg.");
            return "redirect:/photos";
        }
        try {
            photos.upload(file, day, weightKg, note);
            ra.addFlashAttribute("ok", "Сликата е зачувана.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/photos";
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> file(@PathVariable Long id) {
        return photos.find(id)
                .map(p -> {
                    Path path = photos.pathOf(p);
                    if (!Files.exists(path)) {
                        return ResponseEntity.notFound().<Resource>build();
                    }
                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType(p.getContentType()))
                            .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePrivate())
                            .header("X-Content-Type-Options", "nosniff")
                            .<Resource>body(new PathResource(path));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) throws IOException {
        photos.delete(id);
        return "redirect:/photos";
    }
}
