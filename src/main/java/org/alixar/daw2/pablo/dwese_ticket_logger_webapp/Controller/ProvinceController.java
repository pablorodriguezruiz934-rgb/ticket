package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.Controller;

import jakarta.validation.Valid;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.repositories.ProvinceRepository;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.repositories.RegionRepository;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entities.Province;
import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entities.Region;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.util.*;


@Controller
@RequestMapping("/provinces")
public class ProvinceController {

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private MessageSource messageSource;


    @GetMapping
    public String listProvinces(Model model) throws SQLException {
        List<Province> listProvinces = null;
        Map<Long, String> regionNames = new HashMap<>();
        try {
            listProvinces = provinceRepository.findAll();
            for (Region region : regionRepository.findAll()) {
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
        Province province = new Province();
        province.setRegion(new Region());
        model.addAttribute("province", province); // Crear un nuevo objeto Province
        model.addAttribute("listRegions", regionRepository.findAll()); // Regiones para rellenar el <select>
        return "province-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }


    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes) throws SQLException {
        try {
            Optional<Province> province = provinceRepository.findById(id);
            if (province.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "No se ha encontrado la provincia.");
                return "redirect:/provinces";
            }
            model.addAttribute("province", province.get());
            model.addAttribute("listRegions", regionRepository.findAll());
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al obtener la provincia.");
            return  "redirect:/provinces";
        }
        return "province-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }


    @PostMapping("/insert")
    public String insertProvince(@Valid @ModelAttribute("province") Province province, BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) throws SQLException {
        try {
            if (result.hasErrors()) {
                model.addAttribute("listRegions", regionRepository.findAll()); // El <select> necesita las regiones
                return "province-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            if (province.getRegion() == null || province.getRegion().getId() == null
                    || !regionRepository.existsById(province.getRegion().getId())) {
                result.rejectValue("region", "province.region.invalid", "Selecciona una región válida.");
                model.addAttribute("listRegions", regionRepository.findAll());
                return "province-form";
            }
            province.setRegion(regionRepository.getReferenceById(province.getRegion().getId()));
            province.setCode(province.getCode().trim().toUpperCase()); // Convertir a mayúsculas
            province.setName(province.getName().trim());
            if (provinceRepository.existsProvinceByCode(province.getCode())) {
                String errorMessage = messageSource.getMessage("msg.province-controller.insert.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/provinces/new";
            }
            provinceRepository.save(province);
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
                model.addAttribute("listRegions", regionRepository.findAll()); // El <select> necesita las regiones
                return "province-form"; // Devuelve el formulario para mostrar los errores de validación
            }
            if (province.getRegion() == null || province.getRegion().getId() == null
                    || !regionRepository.existsById(province.getRegion().getId())) {
                result.rejectValue("region", "province.region.invalid", "Selecciona una región válida.");
                model.addAttribute("listRegions", regionRepository.findAll());
                return "province-form";
            }
            province.setRegion(regionRepository.getReferenceById(province.getRegion().getId()));
            province.setCode(province.getCode().trim().toUpperCase()); // Convertir a mayúsculas
            province.setName(province.getName().trim());
            if (provinceRepository.existsProvinceByCodeAndNotId(province.getCode(), province.getId())) {
                String errorMessage = messageSource.getMessage("msg.province-controller.update.codeExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/provinces/edit?id=" + province.getId();
            }
            provinceRepository.save(province);
        } catch (DataAccessException e) {
            String errorMessage = messageSource.getMessage("msg.province-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }
        return "redirect:/provinces"; // Redirigir a la lista de provincias
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public String deleteProvince(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) throws SQLException {
        try {
            provinceRepository.deleteById(id);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar la provincia.");
        }
        return "redirect:/provinces"; // Redirigir a la lista de provincias
    }
}
