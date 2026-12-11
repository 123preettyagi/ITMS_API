package ITMS_API.service;

import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ITMS_API.dto.DashboardDtos.CreatedResponse;
import ITMS_API.dto.DashboardDtos.DistrictRequest;
import ITMS_API.dto.DashboardDtos.TalukRequest;
import ITMS_API.dto.DashboardDtos.TempleRequest;
import ITMS_API.dto.DashboardDtos.TransactionRequest;
import ITMS_API.entity.District;
import ITMS_API.entity.Taluk;
import ITMS_API.entity.Temple;
import ITMS_API.entity.TempleTransaction;
import ITMS_API.repositories.DistrictRepository;
import ITMS_API.repositories.TalukRepository;
import ITMS_API.repositories.TempleRepository;
import ITMS_API.repositories.TransactionRepository;
import jakarta.transaction.Transactional;

@Service
public class MasterService {

    private final DistrictRepository districtRepo;
    private final TalukRepository talukRepo;
    private final TempleRepository templeRepo;
    private final TransactionRepository txnRepo;

    public MasterService(
            DistrictRepository districtRepo,
            TalukRepository talukRepo,
            TempleRepository templeRepo,
            TransactionRepository txnRepo) {

        this.districtRepo = districtRepo;
        this.talukRepo = talukRepo;
        this.templeRepo = templeRepo;
        this.txnRepo = txnRepo;
    }

    @Transactional
    public CreatedResponse createDistrict(DistrictRequest req) {

        if (districtRepo.existsByNameIgnoreCase(req.name().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "District already exists: " + req.name()
            );
        }

        District saved = districtRepo.save(
                new District(req.name().trim())
        );

        return new CreatedResponse(saved.getId(), "District created");
    }

    @Transactional
    public CreatedResponse createTaluk(TalukRequest req) {

        District district = findDistrict(req.districtId());

        Taluk taluk = new Taluk();
        taluk.setName(req.name().trim());
        taluk.setDistrict(district);

        return new CreatedResponse(
                talukRepo.save(taluk).getId(),
                "Taluk created"
        );
    }

    @Transactional
    public CreatedResponse createTemple(TempleRequest req) {

        Temple temple = new Temple();
        temple.setName(req.name().trim());
        temple.setDistrict(findDistrict(req.districtId()));

        if (req.talukId() != null) {

            Taluk taluk = talukRepo.findById(req.talukId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Taluk not found: " + req.talukId()
                    ));

            if (!taluk.getDistrict().getId().equals(req.districtId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Taluk does not belong to the given district"
                );
            }

            temple.setTaluk(taluk);
        }

        return new CreatedResponse(
                templeRepo.save(temple).getId(),
                "Temple created"
        );
    }

    @Transactional
    public CreatedResponse createTransaction(TransactionRequest req) {

        TempleTransaction txn = new TempleTransaction();

        txn.setType(req.type());
        txn.setAmount(req.amount());
        txn.setTxnDate(req.txnDate());

        if (req.templeId() != null) {

            txn.setTemple(
                    templeRepo.findById(req.templeId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Temple not found: " + req.templeId()
                            ))
            );
        }

        return new CreatedResponse(
                txnRepo.save(txn).getId(),
                "Transaction created"
        );
    }

    private District findDistrict(Long id) {

        return districtRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "District not found: " + id
                ));
    }
}