package ITMS_API.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ITMS_API.dto.DashboardDtos.DistrictChartResponse;
import ITMS_API.dto.DashboardDtos.DistrictShare;
import ITMS_API.dto.DashboardDtos.HeaderStatsResponse;
import ITMS_API.dto.DashboardDtos.HighlightsResponse;
import ITMS_API.dto.DashboardDtos.SummaryResponse;
import ITMS_API.dto.DashboardDtos.TalukChartResponse;
import ITMS_API.dto.DashboardDtos.TalukCount;
import ITMS_API.service.DashboardService;

/** GET APIs: read data from the database and show it on the dashboard. */
@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/header-stats")
    public HeaderStatsResponse headerStats() {
        return service.headerStats();
    }

    @GetMapping("/summary")
    public SummaryResponse summary() {
        return service.summary();
    }

    @GetMapping("/highlights")
    public HighlightsResponse highlights() {
        return service.highlights();
    }

    @GetMapping("/districts")
    public DistrictChartResponse districts(@RequestParam(required = false) String search) {
        return service.districts(search);
    }

    @GetMapping("/districts/top")
    public List<DistrictShare> topDistricts(@RequestParam(defaultValue = "5") int limit) {
        return service.topDistricts(limit);
    }

    @GetMapping("/chennai-taluks")
    public TalukChartResponse chennaiTaluks() {
        return service.chennaiTaluks();
    }
    
 // NEW: all taluks, optional ?district=Chennai
    @GetMapping("/taluks")
    public List<TalukCount> taluks(@RequestParam(required = false) String district) 
    {
        return service.taluks(district);
    }
    
}
