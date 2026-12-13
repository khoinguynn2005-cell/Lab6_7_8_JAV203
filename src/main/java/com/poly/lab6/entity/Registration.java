package com.poly.lab6.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "StudentName")
    private String studentName;

    @Column(name = "Email")
    private String email;

    @Column(name = "Phone")
    private String phone;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "RegisterDate")
    private LocalDate registerDate;

    @Column(name = "Paid")
    private boolean paid;

    // Nhieu luot dang ky thuoc ve mot workshop, khoa ngoai la cot WorkshopId
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WorkshopId")
    private Workshop workshop;
}
