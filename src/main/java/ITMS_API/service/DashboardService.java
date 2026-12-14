package ITMS_API.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ITMS_API.dto.DashboardDtos.CardDto;
import ITMS_API.dto.DashboardDtos.DistrictChartResponse;
import ITMS_API.dto.DashboardDtos.DistrictShare;
import ITMS_API.dto.DashboardDtos.HeaderStatsResponse;
import ITMS_API.dto.DashboardDtos.HighlightItem;
import ITMS_API.dto.DashboardDtos.HighlightsResponse;
import ITMS_API.dto.DashboardDtos.SummaryResponse;
import ITMS_API.dto.DashboardDtos.TalukChartResponse;
import ITMS_API.dto.DashboardDtos.TalukCount;
import ITMS_API.entity.TransactionType;
import ITMS_API.repositories.DistrictRepository;
import ITMS_API.repositories.NameCount;
import ITMS_API.repositories.TalukRepository;
import ITMS_API.repositories.TempleRepository;
import ITMS_API.repositories.TransactionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Handles all READ operations: data is read from the database and shaped for the dashboard. */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final BigDecimal ONE_CRORE = new BigDecimal("10000000");
    private static final String CHENNAI = "Chennai";

    private final DistrictRepository districtRepo;
    private final TalukRepository talukRepo;
    private final TempleRepository templeRepo;
    private final TransactionRepository txnRepo;

    public DashboardService(DistrictRepository districtRepo, TalukRepository talukRepo,
                            TempleRepository templeRepo, TransactionRepository txnRepo) {
        this.districtRepo = districtRepo;
        this.talukRepo = talukRepo;
        this.templeRepo = templeRepo;
        this.txnRepo = txnRepo;
    }

    /** Top banner chips: districts count, Chennai taluks count, top taluk. */
    public HeaderStatsResponse headerStats() {
        List<NameCount> taluks = talukRepo.findTalukCountsByDistrict(CHENNAI);
        String top = taluks.isEmpty() ? "-" : taluks.get(0).getName();
        long topCount = taluks.isEmpty() ? 0 : taluks.get(0).getCnt();
        return new HeaderStatsResponse(districtRepo.count(), taluks.size(), top, topCount);
    }

    /** The six coloured cards. */
    public SummaryResponse summary() {
        List<CardDto> cards = new ArrayList<>();
        for (TransactionType type : TransactionType.values()) {
            BigDecimal amount = txnRepo.sumByType(type);
            cards.add(new CardDto(type.name(), type.getLabel(), amount,
                    amount.divide(ONE_CRORE, 2, RoundingMode.HALF_UP)));
        }
        return new SummaryResponse(templeRepo.count(), cards);
    }

    /** The three white highlight strips. */
    public HighlightsResponse highlights() {
        List<NameCount> districts = districtRepo.findDistrictTempleCounts();
        List<NameCount> taluks = talukRepo.findTalukCountsByDistrict(CHENNAI);
        long total = districts.stream().mapToLong(NameCount::getCnt).sum();

        HighlightItem highest = new HighlightItem("-", "0%");
        if (!districts.isEmpty()) {
            NameCount d = districts.get(0);
            highest = new HighlightItem(d.getName(), percent(d.getCnt(), total) + "%");
        }
        HighlightItem busiest = new HighlightItem("-", "0 temples");
        HighlightItem smallest = new HighlightItem("-", "0 temples");
        if (!taluks.isEmpty()) {
            NameCount first = taluks.get(0);
            NameCount last = taluks.get(taluks.size() - 1);
            busiest = new HighlightItem(first.getName(), first.getCnt() + " temples");
            smallest = new HighlightItem(last.getName(), last.getCnt() + " temples");
        }
        return new HighlightsResponse(highest, busiest, smallest);
    }

    /** Donut chart + district chips. Optional search text filters the chips/list. */
    public DistrictChartResponse districts(String search) {
        List<NameCount> all = districtRepo.findDistrictTempleCounts();
        long total = all.stream().mapToLong(NameCount::getCnt).sum();
        String q = search == null ? "" : search.trim().toLowerCase();

        List<DistrictShare> list = all.stream()
                .filter(d -> q.isEmpty() || d.getName().toLowerCase().contains(q))
                .map(d -> new DistrictShare(d.getName(), d.getCnt(), percent(d.getCnt(), total)))
                .collect(Collectors.toList());
        return new DistrictChartResponse(total, all.size(), list);
    }

    /** "Top 5 Districts by Share" panel. */
    public List<DistrictShare> topDistricts(int limit) {
        List<NameCount> all = districtRepo.findDistrictTempleCounts();
        long total = all.stream().mapToLong(NameCount::getCnt).sum();
        return all.stream()
                .limit(Math.max(limit, 1))
                .map(d -> new DistrictShare(d.getName(), d.getCnt(), percent(d.getCnt(), total)))
                .collect(Collectors.toList());
    }

    /** Bar chart: taluk wise temples in Chennai. */
    public TalukChartResponse chennaiTaluks() {
        List<NameCount> taluks = talukRepo.findTalukCountsByDistrict(CHENNAI);
        long total = taluks.stream().mapToLong(NameCount::getCnt).sum();
        List<TalukCount> list = taluks.stream()
                .map(t -> new TalukCount(t.getName(), t.getCnt()))
                .collect(Collectors.toList());
        String top = taluks.isEmpty() ? "-" : taluks.get(0).getName();
        long topCount = taluks.isEmpty() ? 0 : taluks.get(0).getCnt();
        return new TalukChartResponse(CHENNAI, total, top, topCount, list);
    }

    private double percent(long part, long total) {
        if (total == 0) return 0.0;
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
    
    
    @Transactional(readOnly = true)
    public List<TalukCount> taluks(String district) {
        String d = (district == null || district.isBlank()) ? null : district.trim();
        return talukRepo.findTalukCounts(d).stream()
                .map(r -> new TalukCount(
                        r.getName(),
                        r.getCnt() == null ? 0L : r.getCnt()))
                .toList();
    }
    
}
