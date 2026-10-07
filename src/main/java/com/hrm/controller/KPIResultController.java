package com.hrm.controller;

import com.hrm.service.KPIResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kpi-result")
public class KPIResultController {
    private final KPIResultService kpiResultService;

    @Autowired
    public KPIResultController(KPIResultService kpiResultService) {
        this.kpiResultService = kpiResultService;
    }

}
