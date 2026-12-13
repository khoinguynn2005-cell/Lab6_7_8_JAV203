package com.poly.lab6.service.impl;

import com.poly.lab6.dto.WorkshopFilter;
import com.poly.lab6.entity.Workshop;
import com.poly.lab6.repository.RegistrationRepository;
import com.poly.lab6.repository.WorkshopRepository;
import com.poly.lab6.service.ServiceException;
import com.poly.lab6.service.WorkshopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private static final int DEFAULT_PAGE_SIZE = 4;
    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<String> SORT_FIELDS =
            Set.of("id", "title", "topic", "fee", "startDate", "capacity");

    @Autowired
    WorkshopRepository workshopRepository;

    @Autowired
    RegistrationRepository registrationRepository;

    @Override
    public Page<Workshop> findPage(int page, int size, String sort, String dir) {
        // Gia tri la tren URL thi quay ve mac dinh
        String field = SORT_FIELDS.contains(sort) ? sort : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Sort order = Sort.by(direction, field);
        if (!field.equals("id")) {
            order = order.and(Sort.by("id")); // giu thu tu on dinh giua cac trang
        }

        // So dong moi trang: nho hon 1 thi dung mac dinh, lon hon toi da thi lay toi da
        int pageSize = size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        // Dua so trang ve trong khoang hop le
        int lastPage = (int) Math.max((workshopRepository.count() - 1) / pageSize, 0);
        int number = Math.min(Math.max(page, 0), lastPage);

        return workshopRepository.findAll(PageRequest.of(number, pageSize, order));
    }

    @Override
    public Page<Workshop> search(WorkshopFilter filter, int page, int size, String sort, String dir) {
        checkFeeRange(filter.getMinFee(), filter.getMaxFee());

        // Chi cho sap theo ngay to chuc hoac hoc phi
        String field = "fee".equals(sort) ? "fee" : "startDate";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort order = Sort.by(direction, field).and(Sort.by("id"));

        int pageSize = size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        // Chan so trang am va so trang lon den muc tran so
        int number = Math.min(Math.max(page, 0), Integer.MAX_VALUE / pageSize);

        Page<Workshop> result = query(filter, PageRequest.of(number, pageSize, order));
        if (result.getTotalPages() > 0 && number >= result.getTotalPages()) {
            // Vuot qua trang cuoi thi lay trang cuoi
            result = query(filter, PageRequest.of(result.getTotalPages() - 1, pageSize, order));
        }
        return result;
    }

    @Override
    public List<Workshop> searchByDsl(String by, WorkshopFilter filter) {
        return switch (by) {
            case "topic" -> workshopRepository.findByTopic(
                    require(blankToNull(filter.getTopic()), "Hãy chọn chủ đề"));
            case "active" -> workshopRepository.findByActive(
                    require(filter.getActive(), "Hãy chọn trạng thái"));
            case "fee" -> {
                Double min = require(filter.getMinFee(), "Hãy nhập học phí thấp nhất");
                Double max = require(filter.getMaxFee(), "Hãy nhập học phí cao nhất");
                checkFeeRange(min, max);
                yield workshopRepository.findByFeeBetween(min, max);
            }
            case "title" -> workshopRepository.findByTitleContainingIgnoreCase(
                    require(blankToNull(filter.getKeyword()), "Hãy nhập từ khóa tiêu đề"));
            case "date" -> workshopRepository.findByStartDateAfter(
                    require(filter.getStartAfter(), "Hãy chọn ngày"));
            default -> throw new ServiceException("Tiêu chí tìm kiếm không hợp lệ");
        };
    }

    @Override
    public List<Workshop> findActive() {
        return workshopRepository.findActiveWorkshops();
    }

    @Override
    public List<String> findTopics() {
        return workshopRepository.findAllTopics();
    }

    private Page<Workshop> query(WorkshopFilter filter, Pageable pageable) {
        String keyword = filter.getKeyword() == null ? "" : filter.getKeyword().trim();
        return workshopRepository.searchWorkshops(keyword, blankToNull(filter.getTopic()),
                filter.getMinFee(), filter.getMaxFee(), filter.getActive(), pageable);
    }

    private void checkFeeRange(Double min, Double max) {
        if (min != null && max != null && min > max) {
            throw new ServiceException("Học phí thấp nhất không được lớn hơn học phí cao nhất");
        }
    }

    // Chuoi rong coi nhu khong nhap
    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private <T> T require(T value, String message) {
        if (value == null) {
            throw new ServiceException(message);
        }
        return value;
    }

    @Override
    public List<Workshop> findAll() {
        return workshopRepository.findAll(Sort.by("title"));
    }

    @Override
    public Optional<Workshop> findById(Integer id) {
        return workshopRepository.findById(id);
    }

    @Override
    public void create(Workshop workshop) {
        // Form dang o che do sua (co ma) thi khong duoc them moi: tranh tao ban sao
        if (workshop.getId() != null) {
            throw new ServiceException("Đang sửa workshop mã " + workshop.getId()
                    + ": bấm Update để lưu hoặc Reset để thêm mới");
        }
        checkDuplicate(workshop);
        save(workshop);
    }

    @Override
    public void update(Workshop workshop) {
        if (workshop.getId() == null || !workshopRepository.existsById(workshop.getId())) {
            throw new ServiceException("Hãy chọn một workshop trong danh sách để cập nhật");
        }
        checkDuplicate(workshop);
        save(workshop);
    }

    @Override
    public void deleteById(Integer id) {
        if (!workshopRepository.existsById(id)) {
            throw new ServiceException("Không tìm thấy workshop có mã " + id);
        }
        if (registrationRepository.existsByWorkshopId(id)) {
            throw new ServiceException("Không thể xóa: workshop này đã có sinh viên đăng ký");
        }
        try {
            workshopRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Không thể xóa: workshop đang được sử dụng");
        }
    }

    // Trung: cung tieu de, chu de va ngay to chuc voi mot workshop khac (khong tinh chinh no)
    private void checkDuplicate(Workshop workshop) {
        if (workshop.getTitle() == null || workshop.getTopic() == null || workshop.getStartDate() == null) {
            return; // thieu du lieu thi de buoc luu bao loi
        }
        if (workshopRepository.existsDuplicate(workshop.getTitle().trim(), workshop.getTopic().trim(),
                workshop.getStartDate(), workshop.getId())) {
            throw new ServiceException("Workshop này đã tồn tại (cùng tiêu đề, chủ đề và ngày tổ chức)");
        }
    }

    private void save(Workshop workshop) {
        try {
            workshopRepository.save(workshop);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Không lưu được: hãy nhập đủ thông tin, đúng độ dài");
        }
    }
}
