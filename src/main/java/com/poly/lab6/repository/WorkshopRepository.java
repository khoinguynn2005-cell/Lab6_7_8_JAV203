package com.poly.lab6.repository;

import com.poly.lab6.dto.WorkshopReport;
import com.poly.lab6.entity.Workshop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Integer> {

    // ===== Bai 1: DSL - Spring tu sinh truy van tu ten ham =====

    List<Workshop> findByTopic(String topic);

    List<Workshop> findByActive(boolean active);

    List<Workshop> findByFeeBetween(Double min, Double max);

    List<Workshop> findByTitleContainingIgnoreCase(String keyword);

    List<Workshop> findByStartDateAfter(LocalDate date);

    // Danh sach chu de cho o chon
    @Query("SELECT DISTINCT w.topic FROM Workshop w ORDER BY w.topic")
    List<String> findAllTopics();

    // ===== Bai 2 va 4: @Query (JPQL) ket hop sap xep, phan trang =====
    // Dieu kien nao de trong (null) thi duoc bo qua; keyword rong thi khop moi tieu de
    @Query("""
            SELECT w FROM Workshop w
            WHERE w.title LIKE CONCAT('%', :keyword, '%')
              AND (:topic IS NULL OR w.topic = :topic)
              AND (:minFee IS NULL OR w.fee >= :minFee)
              AND (:maxFee IS NULL OR w.fee <= :maxFee)
              AND (:active IS NULL OR w.active = :active)
            """)
    Page<Workshop> searchWorkshops(@Param("keyword") String keyword,
                                   @Param("topic") String topic,
                                   @Param("minFee") Double minFee,
                                   @Param("maxFee") Double maxFee,
                                   @Param("active") Boolean active,
                                   Pageable pageable);

    // ===== Bai 5: bao cao tong hop, tra ve projection =====
    // LEFT JOIN de workshop chua co luot dang ky van hien voi so 0
    @Query("""
            SELECT w.id AS id,
                   w.title AS title,
                   w.topic AS topic,
                   COUNT(r.id) AS totalRegistrations,
                   SUM(CASE WHEN r.paid = true THEN 1 ELSE 0 END) AS paidCount,
                   SUM(CASE WHEN r.paid = false THEN 1 ELSE 0 END) AS unpaidCount,
                   SUM(CASE WHEN r.paid = true THEN w.fee ELSE 0.0 END) AS revenue
            FROM Workshop w
            LEFT JOIN w.registrations r
            GROUP BY w.id, w.title, w.topic
            ORDER BY COUNT(r.id) DESC, w.id
            """)
    List<WorkshopReport> getWorkshopReport();

    // ===== Bai 6: native SQL - dung ten bang, ten cot trong SQL Server =====
    // Moi dong la mot mang: [0] Id, [1] Title, [2] TotalRegister
    @Query(value = """
            SELECT w.Id, w.Title, COUNT(r.Id) AS TotalRegister
            FROM Workshops w
            LEFT JOIN Registrations r ON w.Id = r.WorkshopId
            GROUP BY w.Id, w.Title
            ORDER BY TotalRegister DESC, w.Id
            """, nativeQuery = true)
    List<Object[]> getTopWorkshopNative();

    // ===== Bai 6: dung @NamedQuery "Workshop.findActiveWorkshops" khai bao trong entity =====
    List<Workshop> findActiveWorkshops();

    // ===== Chan trung: co workshop khac cung tieu de, chu de, ngay to chuc khong? =====
    // excludeId: ma workshop dang sua de bo qua chinh no; null khi them moi
    @Query("""
            SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END
            FROM Workshop w
            WHERE LOWER(w.title) = LOWER(:title)
              AND LOWER(w.topic) = LOWER(:topic)
              AND w.startDate = :startDate
              AND (:excludeId IS NULL OR w.id <> :excludeId)
            """)
    boolean existsDuplicate(@Param("title") String title,
                            @Param("topic") String topic,
                            @Param("startDate") LocalDate startDate,
                            @Param("excludeId") Integer excludeId);
}
