package com.poly.lab6.service;

import com.poly.lab6.dto.WorkshopFilter;
import com.poly.lab6.entity.Workshop;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface WorkshopService {

    // Danh sach da sap xep va phan trang
    Page<Workshop> findPage(int page, int size, String sort, String dir);

    // Tim kiem nhieu dieu kien, sap xep theo ngay to chuc hoac hoc phi, co phan trang
    Page<Workshop> search(WorkshopFilter filter, int page, int size, String sort, String dir);

    // Tim theo mot tieu chi bang DSL; by = topic, active, fee, title hoac date
    List<Workshop> searchByDsl(String by, WorkshopFilter filter);

    List<Workshop> findActive();

    List<String> findTopics();

    // Toan bo workshop xep theo tieu de, dung cho o chon
    List<Workshop> findAll();

    Optional<Workshop> findById(Integer id);

    void create(Workshop workshop);

    void update(Workshop workshop);

    void deleteById(Integer id);
}
