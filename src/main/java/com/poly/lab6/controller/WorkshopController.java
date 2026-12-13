package com.poly.lab6.controller;

import com.poly.lab6.dto.WorkshopFilter;
import com.poly.lab6.entity.Workshop;
import com.poly.lab6.service.ServiceException;
import com.poly.lab6.service.WorkshopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class WorkshopController {

    @Autowired
    WorkshopService workshopService;

    @GetMapping("/")
    public String home() {
        return "redirect:/workshop/index";
    }

    // ===== Trang cong khai: chi xem danh sach, sap xep, phan trang =====

    @GetMapping("/workshop/index")
    public String index(Model model,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "4") int size,
                        @RequestParam(defaultValue = "id") String sort,
                        @RequestParam(defaultValue = "asc") String dir) {
        fillPage(model, page, size, sort, dir);
        return "workshop/index";
    }

    // ===== Trang quan ly (/workshop/manage/**): chi ADMIN va STAFF, do AuthInterceptor bao ve =====

    @GetMapping("/workshop/manage/index")
    public String manageIndex(Model model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "4") int size,
                              @RequestParam(defaultValue = "id") String sort,
                              @RequestParam(defaultValue = "asc") String dir) {
        model.addAttribute("form", new Workshop());
        return view(model, page, size, sort, dir);
    }

    @GetMapping("/workshop/manage/edit/{id}")
    public String edit(Model model, RedirectAttributes redirect,
                       @PathVariable Integer id,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "4") int size,
                       @RequestParam(defaultValue = "id") String sort,
                       @RequestParam(defaultValue = "asc") String dir) {
        Optional<Workshop> workshop = workshopService.findById(id);
        if (workshop.isEmpty()) {
            redirect.addFlashAttribute("error", "Không tìm thấy workshop có mã " + id);
            return redirectToIndex(redirect, page, size, sort, dir);
        }
        model.addAttribute("form", workshop.get());
        return view(model, page, size, sort, dir);
    }

    @PostMapping("/workshop/manage/create")
    public String create(@ModelAttribute("form") Workshop form, BindingResult result,
                         Model model, RedirectAttributes redirect,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "4") int size,
                         @RequestParam(defaultValue = "id") String sort,
                         @RequestParam(defaultValue = "asc") String dir) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
            return view(model, page, size, sort, dir);
        }
        try {
            workshopService.create(form);
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            return view(model, page, size, sort, dir);
        }
        redirect.addFlashAttribute("message", "Đã thêm workshop");
        return redirectToIndex(redirect, page, size, sort, dir);
    }

    @PostMapping("/workshop/manage/update")
    public String update(@ModelAttribute("form") Workshop form, BindingResult result,
                         Model model, RedirectAttributes redirect,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "4") int size,
                         @RequestParam(defaultValue = "id") String sort,
                         @RequestParam(defaultValue = "asc") String dir) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
            return view(model, page, size, sort, dir);
        }
        try {
            workshopService.update(form);
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            return view(model, page, size, sort, dir);
        }
        redirect.addFlashAttribute("message", "Đã cập nhật workshop");
        addListState(redirect, page, size, sort, dir);
        return "redirect:/workshop/manage/edit/" + form.getId();
    }

    @GetMapping("/workshop/manage/delete/{id}")
    public String delete(RedirectAttributes redirect,
                         @PathVariable Integer id,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "4") int size,
                         @RequestParam(defaultValue = "id") String sort,
                         @RequestParam(defaultValue = "asc") String dir) {
        try {
            workshopService.deleteById(id);
            redirect.addFlashAttribute("message", "Đã xóa workshop");
        } catch (ServiceException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectToIndex(redirect, page, size, sort, dir);
    }

    // ===== Lab 7: tim kiem (cong khai) =====

    // Bai 2 va 4: tim nhieu dieu kien bang @Query, co sap xep va phan trang
    @GetMapping("/workshop/search")
    public String search(@ModelAttribute("filter") WorkshopFilter filter, BindingResult result,
                         Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "4") int size,
                         @RequestParam(defaultValue = "startDate") String sort,
                         @RequestParam(defaultValue = "asc") String dir) {
        model.addAttribute("dsl", new WorkshopFilter());
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
        } else {
            try {
                Page<Workshop> found = workshopService.search(filter, page, size, sort, dir);
                model.addAttribute("page", found);
                model.addAttribute("items", found.getContent());
                Sort.Order order = found.getSort().iterator().next();
                sort = order.getProperty();
                dir = order.getDirection().name().toLowerCase();
            } catch (ServiceException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return searchView(model, sort, dir);
    }

    // Bai 1: tim theo mot tieu chi bang DSL
    @GetMapping("/workshop/search/dsl")
    public String searchByDsl(@ModelAttribute("dsl") WorkshopFilter dsl, BindingResult result,
                              Model model,
                              @RequestParam(defaultValue = "") String by) {
        model.addAttribute("filter", new WorkshopFilter());
        if (result.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không đúng định dạng");
        } else {
            try {
                model.addAttribute("items", workshopService.searchByDsl(by, dsl));
            } catch (ServiceException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return searchView(model, "startDate", "asc");
    }

    // Bai 6: workshop dang mo, dung @NamedQuery
    @GetMapping("/workshop/search/active")
    public String searchActive(Model model) {
        model.addAttribute("filter", new WorkshopFilter());
        model.addAttribute("dsl", new WorkshopFilter());
        model.addAttribute("items", workshopService.findActive());
        return searchView(model, "startDate", "asc");
    }

    private String searchView(Model model, String sort, String dir) {
        model.addAttribute("topics", workshopService.findTopics());
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "workshop/search";
    }

    // ===== Ham dung chung =====

    // Nap danh sach da sap xep, phan trang vao Model
    private void fillPage(Model model, int page, int size, String sort, String dir) {
        Page<Workshop> result = workshopService.findPage(page, size, sort, dir);
        Sort.Order order = result.getSort().iterator().next(); // tieu chi sap xep thuc te
        model.addAttribute("page", result);
        model.addAttribute("sort", order.getProperty());
        model.addAttribute("dir", order.getDirection().name().toLowerCase());
    }

    // Trang quan ly: form va bang co nut Edit, Delete
    private String view(Model model, int page, int size, String sort, String dir) {
        fillPage(model, page, size, sort, dir);
        return "workshop/manage";
    }

    private String redirectToIndex(RedirectAttributes redirect, int page, int size, String sort, String dir) {
        addListState(redirect, page, size, sort, dir);
        return "redirect:/workshop/manage/index";
    }

    private void addListState(RedirectAttributes redirect, int page, int size, String sort, String dir) {
        redirect.addAttribute("page", page);
        redirect.addAttribute("size", size);
        redirect.addAttribute("sort", sort);
        redirect.addAttribute("dir", dir);
    }
}
