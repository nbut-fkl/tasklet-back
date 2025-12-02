package com.fkl.tasklet.auth.interfaces.controller;

import com.fkl.tasklet.auth.application.service.DashboardService;
import com.fkl.tasklet.common.response.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fkl
 * @since 2025/11/30 0:59
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    @Resource
    private DashboardService dashboardService;

    @PostMapping("/statistics")
    @Operation(summary = "统计信息")
    public ResponseResult statistics() {
        return dashboardService.statistics();
    }
}
