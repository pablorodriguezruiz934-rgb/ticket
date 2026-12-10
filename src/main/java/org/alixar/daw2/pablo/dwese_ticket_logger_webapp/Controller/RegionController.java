package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.Controller;
import jakarta.validation.Valid;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.repositories.RegionRepository;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entities.Region;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.services.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataAccessException;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


@Controller
@RequestMapping("/regions")
public class RegionController {

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping
    public String listRegions(Model model) throws SQLException {
        List<Region> listRegions = null;
        try {
            listRegions = regionRepository.findAll();
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", "Error al listar las regiones.");
        }
        model.addAttribute("listRegions", listRegions); // Pasar la lista de regiones al modelo
        return "region"; // Nombre de la plantilla Thymeleaf a renderizar
    }

    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("region", new Region()); // Crear un nuevo objeto Region
        return "region-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }

    /**
     * Muestra el formulario para editar una región existente.
     *
     * @param id    ID de la región a editar.
     * @param model Modelo para pasar datos a la vista.
     * @return El nombre de la plantilla Thymeleaf para el formulario.
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes, Locale locale) {
        try {
            Optional<Region> region = regionRepository.findById(id);
            if (region.isEmpty()) {
                // Si no existe, se vuelve al listado con un aviso (la vista no puede trabajar con una región null)
                String errorMessage = messageSource.getMessage("msg.region-controller.edit.notFound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/regions";
            }
            model.addAttribute("region", region.get());
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.region-controller.edit.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/regions";
        }
        return "region-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }

    @PostMapping("/insert")
    public String insertRegion(@Valid @ModelAttribute("region") Region region, BindingResult result, @RequestParam("imageFile") MultipartFile imageFile, RedirectAttributes redirectAttributes, Locale locale, Model model) {
        try {
            if (result.hasErrors()) {
                return "region-form"; // Devuelve el formulario para mostrar loserrores de validación
            }
            if (regionRepository.existsRegionByCode(region.getCode())) {
                String errorMessage = messageSource.getMessage("msg.regioncontroller.insert.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/regions/new";
            }
            // Guardar la imagen subida
            if (!imageFile.isEmpty()) {
                String fileName = fileStorageService.saveFile(imageFile);
                if (fileName != null) {
                    region.setImage(fileName);
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            messageSource.getMessage("msg.region-form.image.invalid", null,
                                    locale));
                    return "redirect:/regions";
                }

            }
            regionRepository.save(region);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.regioncontroller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }

    @PostMapping("/update")
    public String updateRegion(@Valid @ModelAttribute("region") Region region, BindingResult result,
                               @RequestParam("imageFile") MultipartFile imageFile,
                               RedirectAttributes redirectAttributes, Locale locale, Model model) {
        try {
            if (result.hasErrors()) {
                return "region-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            Optional<Region> existingRegion = regionRepository.findById(region.getId());
            if (existingRegion.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "No se ha encontrado la región.");
                return "redirect:/regions";
            }
            if (regionRepository.existsRegionByCodeAndNotId(region.getCode(), region.getId())) {
                String errorMessage = messageSource.getMessage("msg.regioncontroller.update.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/regions/edit?id=" + region.getId();
            }
            Region regionToUpdate = existingRegion.get();
            regionToUpdate.setCode(region.getCode());
            regionToUpdate.setName(region.getName());
            String oldImage = regionToUpdate.getImage();
            // Guardar la imagen subida
            if (!imageFile.isEmpty()) {
                String fileName = fileStorageService.saveFile(imageFile);
                if (fileName != null) {
                    regionToUpdate.setImage(fileName);
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            messageSource.getMessage("msg.region-form.image.invalid", null,
                                    locale));
                    return "redirect:/regions/edit?id=" + region.getId();
                }

            }
            regionRepository.save(regionToUpdate);
            if (!imageFile.isEmpty() && oldImage != null && !oldImage.isEmpty()
                    && !oldImage.equals(regionToUpdate.getImage())) {
                fileStorageService.deleteFile(oldImage);
            }
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.regioncontroller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public String deleteRegion(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) throws SQLException{
        try {
            Optional<Region> regionEliminada = regionRepository.findById(id);
            if (regionEliminada.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "No se ha encontrado la región.");
                return "redirect:/regions";
            }
            regionRepository.deleteById(id);
            // Eliminar la imagen asociada, si existe
            if (regionEliminada.get().getImage() != null && !regionEliminada.get().getImage().isEmpty()) {
                fileStorageService.deleteFile(regionEliminada.get().getImage());
            }
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar la región.");
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }
}
