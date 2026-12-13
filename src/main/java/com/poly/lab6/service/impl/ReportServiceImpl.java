package com.poly.lab6.service.impl;

import com.poly.lab6.dto.PaymentReport;
import com.poly.lab6.dto.WorkshopReport;
import com.poly.lab6.repository.RegistrationRepository;
import com.poly.lab6.repository.WorkshopRepository;
import com.poly.lab6.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    WorkshopRepository workshopRepository;

    @Autowired
    RegistrationRepository registrationRepository;

    @Override
    public List<WorkshopReport> getWorkshopReport() {
        return workshopRepository.getWorkshopReport();
    }

    @Override
    public List<Object[]> getTopWorkshops() {
        return workshopRepository.getTopWorkshopNative();
    }

    @Override
    public List<PaymentReport> getPaymentReport() {
        return registrationRepository.getPaymentReport();
    }
}
