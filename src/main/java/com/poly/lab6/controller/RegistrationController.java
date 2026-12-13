package com.poly.lab6.controller;

import com.poly.lab6.dto.RegistrationFilter;
import com.poly.lab6.entity.Registration;
import com.poly.lab6.entity.Workshop;
import com.poly.lab6.service.RegistrationService;
import com.poly.lab6.service.ServiceException;
import com.poly.lab6.service.WorkshopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
public class RegistrationController {

    @Autowired
    RegistrationService registrationService;

    @Autowired
    WorkshopService workshopService;

    @GetMapping("/registration/index")
    public String index(Model model) {
        Registration form = new Registration();
        form.setRegisterDate(LocalDate.now());
        model.addAttribute("form", form);
        return view(model, form);
    }

    @GetMapping("/registration/edit/{id}")
    public String edit(Model model, RedirectAttributes redirect, @PathVariable Integer id) {
        Optional<Registration> registration = registrationService.findById(id);
        if (registration.isEmpty()) {
            redirect.addFlashAttribute("error", "Không tìm thấy lượt đăng ký có mã " + id);
            return "redirect:/registration/index";
        }
        model.addAttribute("form", registration.get());
        return view(model, registration.get());
    }

    @PostMapping("/registration/create")
    public String create(@ModelAttribute("form") Registration form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
            return view(model, form);
        }
        try {
            registrationService.create(form);
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            return view(model, form);
        }
        redirect.addFlashAttribute("message", "Đã thêm lượt đăng ký");
        return "redirect:/registration/index";
    }

    @PostMapping("/registration/update")
    public String update(@ModelAttribute("form") Registration form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
            return view(model, form);
        }
        try {
            registrationService.update(form);
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            return view(model, form);
        }
        redirect.addFlashAttribute("message", "Đã cập nhật lượt đăng ký");
        return "redirect:/registration/edit/" + form.getId();
    }

    @GetMapping("/registration/delete/{id}")
    public String delete(RedirectAttributes redirect, @PathVariable Integer id) {
        try {
            registrationService.deleteById(id);
            redirect.addFlashAttribute("message", "Đã xóa lượt đăng ký");
        } catch (ServiceException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/registration/index";
    }

    // ===== Lab 7, Bai 3 =====

    // Loc ket hop bang @Query; khong nhap gi thi hien tat ca
    @GetMapping("/registration/search")
    public String search(@ModelAttribute("filter") RegistrationFilter filter, BindingResult result,
                         Model model) {
        model.addAttribute("dsl", new RegistrationFilter());
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
        } else {
            try {
                model.addAttribute("items", registrationService.search(filter));
            } catch (ServiceException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return searchView(model);
    }

    // Loc theo mot tieu chi bang DSL
    @GetMapping("/registration/search/dsl")
    public String searchByDsl(@ModelAttribute("dsl") RegistrationFilter dsl, BindingResult result,
                              Model model,
                              @RequestParam(defaultValue = "") String by) {
        model.addAttribute("filter", new RegistrationFilter());
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
        } else {
            try {
                model.addAttribute("items", registrationService.searchByDsl(by, dsl));
            } catch (ServiceException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return searchView(model);
    }

    private String searchView(Model model) {
        model.addAttribute("workshops", workshopService.findAll());
        return "registration/search";
    }

    // Nap danh sach dang ky, danh sach workshop cho o chon va tra ve trang quan ly
    private String view(Model model, Registration form) {
        if (form.getWorkshop() == null) {
            form.setWorkshop(new Workshop()); // de o chon *{workshop.id} khong gap null
        }
        model.addAttribute("items", registrationService.findAll());
        model.addAttribute("workshops", workshopService.findAll());
        return "registration/index";
    }
}
