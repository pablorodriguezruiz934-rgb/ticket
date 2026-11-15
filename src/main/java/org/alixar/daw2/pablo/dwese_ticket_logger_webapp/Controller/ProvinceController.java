package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.Controller;

import jakarta.validation.Valid;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.dao.ProvinceDAO;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.dao.RegionDAO;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity.Province;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


@Controller
@RequestMapping("/provinces")
public class ProvinceController {

    @Autowired
    private ProvinceDAO provinceDAO;

    @Autowired
    private RegionDAO regionDAO;

    @Autowired
    private MessageSource messageSource;


    @GetMapping
    public String listProvinces(Model model) throws SQLException {
        List<Province> listProvinces = null;
        Map<Long, String> regionNames = new HashMap<>();
        try {
            listProvinces = provinceDAO.listAllProvinces();
            for (Region region : regionDAO.listAllRegions()) {
                regionNames.put(region.getId(), region.getName());
            }
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", "Error al listar las provincias.");
        }
        model.addAttribute("listProvinces", listProvinces); // Pasar la lista de provincias al modelo
        model.addAttribute("regionNames", regionNames); // Pasar el mapa de regiones al modelo
        return "province"; // Nombre de la plantilla Thymeleaf a renderizar
    }


    @GetMapping("/new")
    public String showNewForm(Model model) throws SQLException {
        model.addAttribute("province", new Province()); // Crear un nuevo objeto Province
        model.addAttribute("listRegions", regionDAO.listAllRegions()); // Regiones para rellenar el <select>
        return "province-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }


    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model) throws SQLException {
        Province province = null;
        try {
            province = provinceDAO.getProvinceById(id);
            if (province == null) {
                return "redirect:/provinces";
            }
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", "Error al obtener la provincia.");
        }
        model.addAttribute("province", province);
        model.addAttribute("listRegions", regionDAO.listAllRegions()); // Regiones para rellenar el <select>
        return "province-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }


    @PostMapping("/insert")
    public String insertProvince(@Valid @ModelAttribute("province") Province province, BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) throws SQLException {
        try {
            if (result.hasErrors()) {
                model.addAttribute("listRegions", regionDAO.listAllRegions()); // El <select> necesita las regiones
                return "province-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            province.setCode(province.getCode().trim().toUpperCase()); // Convertir a mayúsculas
            province.setName(province.getName().trim());
            if (provinceDAO.existsProvinceByCode(province.getCode())) {
                String errorMessage = messageSource.getMessage("msg.province-controller.insert.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/provinces/new";
            }
            provinceDAO.insertProvince(province);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.province-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/provinces"; // Redirigir a la lista de provincias
    }


    @PostMapping("/update")
    public String updateProvince(@Valid @ModelAttribute("province") Province province, BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) throws SQLException {
        try {
            if (result.hasErrors()) {
                model.addAttribute("listRegions", regionDAO.listAllRegions()); // El <select> necesita las regiones
                return "province-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            province.setCode(province.getCode().trim().toUpperCase()); // Convertir a mayúsculas
            province.setName(province.getName().trim());
            if (provinceDAO.existsProvinceByCodeAndNotId(province.getCode(), province.getId())) {
                String errorMessage = messageSource.getMessage("msg.province-controller.update.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/provinces/edit?id=" + province.getId();
            }
            provinceDAO.updateProvince(province);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.province-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/provinces"; // Redirigir a la lista de provincias
    }


    @PostMapping("/delete")
    public String deleteProvince(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) throws SQLException {
        try {
            provinceDAO.deleteProvince(id);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar la provincia.");
        }
        return "redirect:/provinces"; // Redirigir a la lista de provincias
    }
}
