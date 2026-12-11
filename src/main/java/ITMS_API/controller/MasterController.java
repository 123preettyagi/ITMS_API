package ITMS_API.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ITMS_API.dto.DashboardDtos.CreatedResponse;
import ITMS_API.dto.DashboardDtos.DistrictRequest;
import ITMS_API.dto.DashboardDtos.TalukRequest;
import ITMS_API.dto.DashboardDtos.TempleRequest;
import ITMS_API.dto.DashboardDtos.TransactionRequest;
import ITMS_API.service.MasterService;
import jakarta.validation.Valid;

/** POST APIs: send data to the database. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class MasterController {

    private final MasterService service;

    public MasterController(MasterService service) {
        this.service = service;
    }

    @PostMapping("/districts")
    public ResponseEntity<CreatedResponse> createDistrict(@Valid @RequestBody DistrictRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDistrict(req));
    }

    @PostMapping("/taluks")
    public ResponseEntity<CreatedResponse> createTaluk(@Valid @RequestBody TalukRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTaluk(req));
    }

    @PostMapping("/temples")
    public ResponseEntity<CreatedResponse> createTemple(@Valid @RequestBody TempleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTemple(req));
    }

    @PostMapping("/transactions")
    public ResponseEntity<CreatedResponse> createTransaction(@Valid @RequestBody TransactionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTransaction(req));
    }
}
