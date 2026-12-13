package com.poly.lab6.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@NamedQuery(
        name = "Workshop.findActiveWorkshops",
        query = "FROM Workshop w WHERE w.active = true"
)
@Entity
@Table(name = "Workshops")
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Title")
    private String title;

    @Column(name = "Topic")
    private String topic;

    @Column(name = "Fee")
    private Double fee;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "StartDate")
    private LocalDate startDate;

    @Column(name = "Capacity")
    private Integer capacity;

    @Column(name = "Active")
    private boolean active = true;

    // Mot workshop co nhieu luot dang ky. Loai khoi toString de tranh goi vong giua hai entity.
    @ToString.Exclude
    @OneToMany(mappedBy = "workshop")
    private List<Registration> registrations = new ArrayList<>();
}
