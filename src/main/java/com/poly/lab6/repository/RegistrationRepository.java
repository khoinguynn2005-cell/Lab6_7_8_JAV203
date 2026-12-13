package com.poly.lab6.repository;

import com.poly.lab6.dto.PaymentReport;
import com.poly.lab6.entity.Registration;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Integer> {

    // Lay luon workshop trong cung mot cau truy van de hien thi duoc ten workshop
    @Override
    @EntityGraph(attributePaths = "workshop")
    List<Registration> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "workshop")
    Optional<Registration> findById(Integer id);

    // Dung de chan viec xoa workshop da co nguoi dang ky
    boolean existsByWorkshopId(Integer workshopId);

    // ===== Bai 3: DSL =====

    @EntityGraph(attributePaths = "workshop")
    List<Registration> findByEmail(String email);

    @EntityGraph(attributePaths = "workshop")
    List<Registration> findByPaid(boolean paid);

    // Workshop_Id: di tu thuoc tinh workshop sang thuoc tinh id cua workshop
    @EntityGraph(attributePaths = "workshop")
    List<Registration> findByWorkshop_Id(Integer workshopId);

    @EntityGraph(attributePaths = "workshop")
    List<Registration> findByRegisterDate(LocalDate registerDate);

    @EntityGraph(attributePaths = "workshop")
    List<Registration> findByStudentNameContainingIgnoreCase(String keyword);

    // ===== Bai 3: @Query loc ket hop, dieu kien null thi bo qua =====
    @EntityGraph(attributePaths = "workshop")
    @Query("""
            SELECT r FROM Registration r
            WHERE r.studentName LIKE CONCAT('%', :studentName, '%')
              AND (:email IS NULL OR r.email = :email)
              AND (:paid IS NULL OR r.paid = :paid)
              AND (:workshopId IS NULL OR r.workshop.id = :workshopId)
              AND (:registerDate IS NULL OR r.registerDate = :registerDate)
            ORDER BY r.id
            """)
    List<Registration> search(@Param("studentName") String studentName,
                              @Param("email") String email,
                              @Param("paid") Boolean paid,
                              @Param("workshopId") Integer workshopId,
                              @Param("registerDate") LocalDate registerDate);

    // ===== Bao cao theo trang thai thanh toan =====
    @Query("""
            SELECT r.paid AS paid,
                   COUNT(r.id) AS totalRegistrations,
                   SUM(w.fee) AS amount
            FROM Registration r
            JOIN r.workshop w
            GROUP BY r.paid
            ORDER BY r.paid DESC
            """)
    List<PaymentReport> getPaymentReport();

    // ===== Chan trung: email nay da dang ky workshop nay chua? =====
    // excludeId: ma luot dang ky dang sua de bo qua chinh no; null khi them moi
    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
            FROM Registration r
            WHERE LOWER(r.email) = LOWER(:email)
              AND r.workshop.id = :workshopId
              AND (:excludeId IS NULL OR r.id <> :excludeId)
            """)
    boolean existsDuplicate(@Param("email") String email,
                            @Param("workshopId") Integer workshopId,
                            @Param("excludeId") Integer excludeId);
}
