
package com.smartbudget.controller;

import com.smartbudget.dashboard.DashboardPeriod;
import com.smartbudget.dashboard.DashboardService;
import com.smartbudget.dto.dashboard.DashboardResponse;
import com.smartbudget.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardResponse> getDashboardSummary(
            @RequestParam(defaultValue = "MONTH") DashboardPeriod period,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        DashboardResponse response =
                dashboardService.getDashboard(
                        currentUser.getId(),
                        period
                );

        return ResponseEntity.ok(response);
    }
}
