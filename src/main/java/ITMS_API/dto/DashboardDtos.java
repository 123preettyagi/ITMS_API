package ITMS_API.dto;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

import ITMS_API.entity.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public final class DashboardDtos {

    private DashboardDtos() { }

    // ---------- Requests (data going INTO the database) ----------
    public record DistrictRequest(@NotBlank String name) { }

    public record TalukRequest(@NotBlank String name, @NotNull Long districtId) { }

    public record TempleRequest(@NotBlank String name, @NotNull Long districtId, Long talukId) { }

    public record TransactionRequest(@NotNull TransactionType type,
                                     @NotNull @Positive BigDecimal amount,
                                     Long templeId,
                                     LocalDate txnDate) { }

    public record CreatedResponse(Long id, String message) { }

    // ---------- Responses (data going OUT to the dashboard) ----------
    public record HeaderStatsResponse(long districts, long chennaiTaluks, String topTaluk, long topTalukTemples) { }

    public record CardDto(String key, String label, BigDecimal amount, BigDecimal amountInCrore) { }

    public record SummaryResponse(long totalTemples, List<CardDto> cards) { }

    public record HighlightItem(String name, String value) { }

    public record HighlightsResponse(HighlightItem highestDistrictShare,
                                     HighlightItem busiestChennaiTaluk,
                                     HighlightItem smallestChennaiTaluk) { }

    public record DistrictShare(String name, long temples, double sharePercent) { }

    public record DistrictChartResponse(long totalTemples, long totalDistricts, List<DistrictShare> districts) { }

    public record TalukCount(String name, long temples) { }

    public record TalukChartResponse(String district, long totalTemples, String topTaluk,
                                     long topTalukTemples, List<TalukCount> taluks) { }
}