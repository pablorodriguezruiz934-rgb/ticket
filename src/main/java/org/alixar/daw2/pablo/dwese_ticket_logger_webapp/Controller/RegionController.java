package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.Controller;
import jakarta.validation.Valid;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.dao.RegionDAO;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataAccessException;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;


@Controller
@RequestMapping("/regions")
public class RegionController {

    @Autowired
    private RegionDAO regionDAO;

    @Autowired
    private MessageSource messageSource;

    @GetMapping
    public String listRegions(Model model) throws SQLException {
        List<Region> listRegions = null;
        try {
            listRegions = regionDAO.listAllRegions();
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

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model) throws SQLException{
        Region region = null;
        try {
            region = regionDAO.getRegionById(id);
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", "Error al obtener la región.");
        }
        model.addAttribute("region", region);
        return "region-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }

    @PostMapping("/insert")
    public String insertRegion(@Valid @ModelAttribute("region") Region region, BindingResult result, RedirectAttributes redirectAttributes, Locale locale) throws SQLException{
        try {
            if (result.hasErrors()) {
                return "region-form"; // Devuelve el formulario para mostrar loserrores de validación
            }
            if (regionDAO.existsRegionByCode(region.getCode())) {
                String errorMessage = messageSource.getMessage("msg.regioncontroller.insert.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/regions/new";
            }
            regionDAO.insertRegion(region);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.regioncontroller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }

    @PostMapping("/update")
    public String updateRegion(@Valid @ModelAttribute("region") Region region, BindingResult result, RedirectAttributes redirectAttributes, Locale locale) throws SQLException{
        try {
            if (result.hasErrors()) {
                return "region-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            if (regionDAO.existsRegionByCodeAndNotId(region.getCode(), region.getId())) {
                String errorMessage = messageSource.getMessage("msg.regioncontroller.update.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/regions/edit?id=" + region.getId();
            }
            regionDAO.updateRegion(region);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.regioncontroller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }


    @PostMapping("/delete")
    public String deleteRegion(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) throws SQLException{
        try {
            regionDAO.deleteRegion(id);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar la región.");
        }
        return "redirect:/regions"; // Redirigir a la lista de regiones
    }
}