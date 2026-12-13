package com.poly.lab6.service.impl;

import com.poly.lab6.dto.RegistrationFilter;
import com.poly.lab6.entity.Registration;
import com.poly.lab6.entity.Workshop;
import com.poly.lab6.repository.RegistrationRepository;
import com.poly.lab6.repository.WorkshopRepository;
import com.poly.lab6.service.MailService;
import com.poly.lab6.service.RegistrationService;
import com.poly.lab6.service.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    MailService mailService;

    @Autowired
    RegistrationRepository registrationRepository;

    @Autowired
    WorkshopRepository workshopRepository;

    @Override
    public List<Registration> findAll() {
        return registrationRepository.findAll(Sort.by("id"));
    }

    @Override
    public Optional<Registration> findById(Integer id) {
        return registrationRepository.findById(id);
    }

    @Override
    public List<Registration> search(RegistrationFilter filter) {
        if (filter.getWorkshopId() != null) {
            checkWorkshopExists(filter.getWorkshopId());
        }
        String studentName = filter.getStudentName() == null ? "" : filter.getStudentName().trim();
        return registrationRepository.search(studentName, blankToNull(filter.getEmail()),
                filter.getPaid(), filter.getWorkshopId(), filter.getRegisterDate());
    }

    @Override
    public List<Registration> searchByDsl(String by, RegistrationFilter filter) {
        return switch (by) {
            case "email" -> registrationRepository.findByEmail(
                    require(blankToNull(filter.getEmail()), "Hãy nhập email"));
            case "paid" -> registrationRepository.findByPaid(
                    require(filter.getPaid(), "Hãy chọn trạng thái thanh toán"));
            case "workshop" -> {
                Integer workshopId = require(filter.getWorkshopId(), "Hãy chọn workshop");
                checkWorkshopExists(workshopId);
                yield registrationRepository.findByWorkshop_Id(workshopId);
            }
            case "date" -> registrationRepository.findByRegisterDate(
                    require(filter.getRegisterDate(), "Hãy chọn ngày đăng ký"));
            case "name" -> registrationRepository.findByStudentNameContainingIgnoreCase(
                    require(blankToNull(filter.getStudentName()), "Hãy nhập tên sinh viên"));
            default -> throw new ServiceException("Tiêu chí tìm kiếm không hợp lệ");
        };
    }

    private void checkWorkshopExists(Integer workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ServiceException("Không tồn tại workshop có mã " + workshopId);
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
    public void create(Registration registration) {
        // Form dang o che do sua (co ma) thi khong duoc them moi: tranh tao ban sao
        if (registration.getId() != null) {
            throw new ServiceException("Đang sửa lượt đăng ký mã " + registration.getId()
                    + ": bấm Update để lưu hoặc Reset để thêm mới");
        }
        save(registration, null); // dang ky moi: chua co workshop cu
        sendConfirmation(registration);
    }

    // Bai 3: dua email xac nhan vao hang doi, tac vu nen se gui. Loi email khong lam hong viec dang ky.
    private void sendConfirmation(Registration registration) {
        try {
            mailService.pushRegistrationConfirmation(registration.getEmail(), registration.getStudentName(),
                    registration.getWorkshop().getTitle(), registration.getWorkshop().getStartDate(),
                    registration.isPaid());
        } catch (RuntimeException e) {
            log.warn("Khong dua duoc email xac nhan vao hang doi: {}", e.getMessage());
        }
    }

    @Override
    public void update(Registration registration) {
        if (registration.getId() == null) {
            throw new ServiceException("Hãy chọn một lượt đăng ký trong danh sách để cập nhật");
        }
        // Lay lua dang ky cu de biet workshop truoc khi sua
        Registration old = registrationRepository.findById(registration.getId())
                .orElseThrow(() -> new ServiceException("Hãy chọn một lượt đăng ký trong danh sách để cập nhật"));
        save(registration, old.getWorkshop().getId());
    }

    @Override
    public void deleteById(Integer id) {
        if (!registrationRepository.existsById(id)) {
            throw new ServiceException("Không tìm thấy lượt đăng ký có mã " + id);
        }
        registrationRepository.deleteById(id);
    }

    // currentWorkshopId: workshop cua luot dang ky truoc khi sua, null neu la dang ky moi
    private void save(Registration registration, Integer currentWorkshopId) {
        Integer workshopId = registration.getWorkshop() == null ? null : registration.getWorkshop().getId();
        Workshop workshop = Optional.ofNullable(workshopId)
                .flatMap(workshopRepository::findById)
                .orElseThrow(() -> new ServiceException("Hãy chọn workshop"));
        // Workshop da dong: khong cho dang ky moi hay doi sang workshop nay,
        // nhung van cho sua luot dang ky cu cua chinh workshop do
        boolean keepsSameWorkshop = workshop.getId().equals(currentWorkshopId);
        if (!workshop.isActive() && !keepsSameWorkshop) {
            throw new ServiceException("Workshop đã đóng, không thể đăng ký");
        }
        // Mot email chi dang ky mot lan cho moi workshop (khong tinh chinh luot dang ky dang sua)
        if (registration.getEmail() != null && registrationRepository.existsDuplicate(
                registration.getEmail().trim(), workshop.getId(), registration.getId())) {
            throw new ServiceException("Email này đã đăng ký workshop này rồi");
        }
        registration.setWorkshop(workshop);
        if (registration.getRegisterDate() == null) {
            registration.setRegisterDate(LocalDate.now());
        }
        try {
            registrationRepository.save(registration);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Không lưu được: hãy nhập đủ thông tin, đúng độ dài");
        }
    }
}
