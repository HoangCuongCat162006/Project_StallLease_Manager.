package com.stalllease.manager.stall.service;

import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.area.repository.AreaRepository;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.publicsite.repository.PublicLeaseInquiryRepository;
import com.stalllease.manager.stall.dto.StallMatchRequest;
import com.stalllease.manager.stall.dto.StallRecommendationResponse;
import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.stall.dto.StallUpsertRequest;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import com.stalllease.manager.stall.repository.StallRepository;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StallService {

    private final StallRepository stallRepository;
    private final AreaRepository areaRepository;
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final LeaseContractRepository leaseContractRepository;
    private final PublicLeaseInquiryRepository publicLeaseInquiryRepository;

    public StallService(
            StallRepository stallRepository,
            AreaRepository areaRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            LeaseContractRepository leaseContractRepository,
            PublicLeaseInquiryRepository publicLeaseInquiryRepository
    ) {
        this.stallRepository = stallRepository;
        this.areaRepository = areaRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.leaseContractRepository = leaseContractRepository;
        this.publicLeaseInquiryRepository = publicLeaseInquiryRepository;
    }

    @Transactional(readOnly = true)
    public List<StallResponse> findPublicStalls(Long areaId, StallStatus status, StallType type, String search) {
        return findStalls(areaId, status, type, search);
    }

    @Transactional(readOnly = true)
    public List<StallResponse> findAdminStalls(Long areaId, StallStatus status, StallType type, String search) {
        return findStalls(areaId, status, type, search);
    }

    @Transactional(readOnly = true)
    public StallResponse findById(Long id) {
        return toResponse(findStall(id));
    }

    @Transactional(readOnly = true)
    public List<StallRecommendationResponse> recommend(StallMatchRequest request) {
        return stallRepository.findAll().stream()
                .map(stall -> score(stall, request))
                .filter(recommendation -> recommendation.matchScore() > 0)
                .sorted(Comparator.comparing(StallRecommendationResponse::matchScore).reversed()
                        .thenComparing(recommendation -> recommendation.stall().monthlyPrice()))
                .limit(6)
                .toList();
    }

    @Transactional
    public StallResponse updateStatus(Long id, StallStatus status) {
        Stall stall = findStall(id);
        stall.setStatus(status);
        return toResponse(stall);
    }

    @Transactional
    public StallResponse create(StallUpsertRequest request) {
        String code = normalizeCode(request.code());
        if (stallRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mã gian hàng đã tồn tại");
        }
        Area area = findArea(request.areaId());
        Stall stall = stallRepository.save(new Stall(
                area,
                code,
                request.name().trim(),
                request.type(),
                request.sizeM2(),
                request.monthlyPrice(),
                request.depositAmount(),
                request.status(),
                blankToNull(request.description()),
                blankToNull(request.imageUrl()),
                request.gridRow(),
                request.gridCol()
        ));
        return toResponse(stall);
    }

    @Transactional
    public StallResponse update(Long id, StallUpsertRequest request) {
        Stall stall = findStall(id);
        String code = normalizeCode(request.code());
        if (stallRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mã gian hàng đã tồn tại");
        }
        stall.setArea(findArea(request.areaId()));
        stall.setCode(code);
        stall.setName(request.name().trim());
        stall.setType(request.type());
        stall.setSizeM2(request.sizeM2());
        stall.setMonthlyPrice(request.monthlyPrice());
        stall.setDepositAmount(request.depositAmount());
        stall.setStatus(request.status());
        stall.setDescription(blankToNull(request.description()));
        stall.setImageUrl(blankToNull(request.imageUrl()));
        stall.setGridRow(request.gridRow());
        stall.setGridCol(request.gridCol());
        return toResponse(stall);
    }

    @Transactional
    public void delete(Long id) {
        Stall stall = findStall(id);
        if (leaseApplicationRepository.existsByStall(stall)
                || leaseContractRepository.existsByStall(stall)
                || publicLeaseInquiryRepository.existsByStall(stall)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không thể xóa gian hàng đã phát sinh yêu cầu tư vấn, đơn thuê hoặc hợp đồng"
            );
        }
        stallRepository.delete(stall);
    }

    private List<StallResponse> findStalls(Long areaId, StallStatus status, StallType type, String search) {
        return stallRepository.findAll(buildSpec(areaId, status, type, search)).stream()
                .sorted(stallOrder())
                .map(this::toResponse)
                .toList();
    }

    private Stall findStall(Long id) {
        return stallRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy gian hàng"));
    }

    private Area findArea(Long id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khu vực"));
    }

    private String normalizeCode(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Specification<Stall> buildSpec(Long areaId, StallStatus status, StallType type, String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (areaId != null) {
                predicates.add(cb.equal(root.get("area").get("id"), areaId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (search != null && !search.isBlank()) {
                String keyword = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("code")), keyword),
                        cb.like(cb.lower(root.get("name")), keyword),
                        cb.like(cb.lower(root.get("description")), keyword)
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private StallResponse toResponse(Stall stall) {
        return new StallResponse(
                stall.getId(),
                stall.getArea().getId(),
                stall.getArea().getCode(),
                stall.getArea().getName(),
                stall.getCode(),
                stall.getName(),
                stall.getType().name(),
                stall.getSizeM2(),
                stall.getMonthlyPrice(),
                stall.getDepositAmount(),
                stall.getStatus().name(),
                stall.getDescription(),
                stall.getImageUrl(),
                stall.getGridRow(),
                stall.getGridCol()
        );
    }

    private Comparator<Stall> stallOrder() {
        return Comparator
                .comparing((Stall stall) -> stall.getArea().getDisplayOrder())
                .thenComparing(Stall::getGridRow)
                .thenComparing(Stall::getGridCol);
    }

    private StallRecommendationResponse score(Stall stall, StallMatchRequest request) {
        List<String> reasons = new ArrayList<>();
        List<String> cautions = new ArrayList<>();
        int score = 38;

        score += scoreStatus(stall, request.includeReserved(), reasons, cautions);
        score += scoreType(stall, request.businessLine(), reasons, cautions);
        score += scoreBudget(stall, request.maxMonthlyBudget(), reasons, cautions);
        score += scoreSize(stall, request.minSizeM2(), reasons, cautions);
        score += scoreArea(stall, request.preferredAreaCode(), request.highTrafficPriority(), reasons);

        int boundedScore = Math.max(0, Math.min(100, score));
        return new StallRecommendationResponse(
                boundedScore,
                fitLabel(boundedScore),
                reasons,
                cautions,
                toResponse(stall)
        );
    }

    private int scoreStatus(Stall stall, boolean includeReserved, List<String> reasons, List<String> cautions) {
        return switch (stall.getStatus()) {
            case AVAILABLE -> {
                reasons.add("Có thể tư vấn thuê ngay");
                yield 25;
            }
            case RESERVED -> {
                if (includeReserved) {
                    reasons.add("Đang giữ chỗ nhưng vẫn đáng theo dõi");
                    cautions.add("Cần xác nhận lại thời hạn giữ chỗ trước khi chào thuê");
                    yield 8;
                }
                cautions.add("Đang có khách giữ chỗ");
                yield -30;
            }
            case OCCUPIED -> {
                cautions.add("Đang có khách thuê, chưa phù hợp để chốt ngay");
                yield -45;
            }
            case MAINTENANCE -> {
                cautions.add("Đang bảo trì");
                yield -60;
            }
        };
    }

    private int scoreType(Stall stall, String businessLine, List<String> reasons, List<String> cautions) {
        StallType desiredType = mapBusinessLine(businessLine);
        if (desiredType == null) {
            reasons.add("Có thông số thuê rõ ràng để so sánh");
            return 4;
        }

        if (stall.getType() == desiredType) {
            reasons.add("Loại gian phù hợp ngành hàng " + businessLine.trim());
            return 20;
        }

        if (desiredType == StallType.RETAIL && stall.getType() == StallType.SOUVENIR) {
            reasons.add("Không gian trưng bày vẫn phù hợp bán lẻ nhẹ");
            return 10;
        }

        cautions.add("Loại gian chưa khớp hoàn toàn với ngành hàng");
        return -8;
    }

    private int scoreBudget(
            Stall stall,
            BigDecimal maxMonthlyBudget,
            List<String> reasons,
            List<String> cautions
    ) {
        if (maxMonthlyBudget == null || maxMonthlyBudget.signum() <= 0) {
            return 0;
        }

        if (stall.getMonthlyPrice().compareTo(maxMonthlyBudget) <= 0) {
            reasons.add("Giá thuê nằm trong ngân sách");
            return 20;
        }

        BigDecimal stretchBudget = maxMonthlyBudget.multiply(BigDecimal.valueOf(1.15));
        if (stall.getMonthlyPrice().compareTo(stretchBudget) <= 0) {
            cautions.add("Giá thuê cao hơn ngân sách nhưng vẫn trong biên thương lượng 15%");
            return 6;
        }

        BigDecimal overPercent = stall.getMonthlyPrice()
                .subtract(maxMonthlyBudget)
                .multiply(BigDecimal.valueOf(100))
                .divide(maxMonthlyBudget, 0, RoundingMode.HALF_UP);
        cautions.add("Giá thuê vượt ngân sách khoảng " + overPercent + "%");
        return -18;
    }

    private int scoreSize(Stall stall, BigDecimal minSizeM2, List<String> reasons, List<String> cautions) {
        if (minSizeM2 == null || minSizeM2.signum() <= 0) {
            return 0;
        }

        if (stall.getSizeM2().compareTo(minSizeM2) >= 0) {
            reasons.add("Diện tích đáp ứng nhu cầu tối thiểu");
            return 10;
        }

        cautions.add("Diện tích nhỏ hơn nhu cầu mong muốn");
        return -10;
    }

    private int scoreArea(
            Stall stall,
            String preferredAreaCode,
            boolean highTrafficPriority,
            List<String> reasons
    ) {
        int score = 0;
        if (preferredAreaCode != null
                && !preferredAreaCode.isBlank()
                && stall.getArea().getCode().equalsIgnoreCase(preferredAreaCode.trim())) {
            reasons.add("Nằm đúng khu vực ưu tiên");
            score += 12;
        }

        if (highTrafficPriority && List.of("A", "B").contains(stall.getArea().getCode())) {
            reasons.add("Khu vực có lợi thế lưu lượng khách cao");
            score += 10;
        }

        return score;
    }

    private StallType mapBusinessLine(String businessLine) {
        if (businessLine == null) {
            return null;
        }

        String normalized = businessLine.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("ăn")
                || normalized.contains("ẩm")
                || normalized.contains("food")
                || normalized.contains("coffee")
                || normalized.contains("cafe")
                || normalized.contains("đồ uống")) {
            return StallType.FOOD_COURT;
        }
        if (normalized.contains("dịch vụ")
                || normalized.contains("service")
                || normalized.contains("kiosk")
                || normalized.contains("tiện ích")) {
            return StallType.KIOSK;
        }
        if (normalized.contains("lưu niệm")
                || normalized.contains("quà")
                || normalized.contains("souvenir")) {
            return StallType.SOUVENIR;
        }
        if (normalized.contains("bán")
                || normalized.contains("retail")
                || normalized.contains("thời trang")
                || normalized.contains("mỹ phẩm")) {
            return StallType.RETAIL;
        }
        return null;
    }

    private String fitLabel(int score) {
        if (score >= 85) {
            return "Rất phù hợp";
        }
        if (score >= 70) {
            return "Phù hợp";
        }
        if (score >= 55) {
            return "Có thể cân nhắc";
        }
        return "Cần xem thêm";
    }
}
