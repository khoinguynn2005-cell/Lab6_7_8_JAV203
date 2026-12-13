package com.poly.lab6.service;

import com.poly.lab6.dto.RegistrationFilter;
import com.poly.lab6.entity.Registration;

import java.util.List;
import java.util.Optional;

public interface RegistrationService {

    List<Registration> findAll();

    Optional<Registration> findById(Integer id);

    // Loc ket hop nhieu dieu kien
    List<Registration> search(RegistrationFilter filter);

    // Tim theo mot tieu chi bang DSL; by = email, paid, workshop, date hoac name
    List<Registration> searchByDsl(String by, RegistrationFilter filter);

    void create(Registration registration);

    void update(Registration registration);

    void deleteById(Integer id);
}
