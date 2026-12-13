package com.poly.lab6.service;

import com.poly.lab6.dto.PaymentReport;
import com.poly.lab6.dto.WorkshopReport;

import java.util.List;

public interface ReportService {

    List<WorkshopReport> getWorkshopReport();

    // Moi dong: [0] ma workshop, [1] tieu de, [2] so luot dang ky
    List<Object[]> getTopWorkshops();

    List<PaymentReport> getPaymentReport();
}
