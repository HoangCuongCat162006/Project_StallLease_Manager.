package com.stalllease.manager.area.service;

import com.stalllease.manager.area.dto.AreaResponse;
import com.stalllease.manager.area.dto.AreaUpsertRequest;
import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.area.repository.AreaRepository;
import com.stalllease.manager.stall.repository.StallRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AreaService {

    private final AreaRepository areaRepository;
    private final StallRepository stallRepository;

    public AreaService(AreaRepository areaRepository, StallRepository stallRepository) {
        this.areaRepository = areaRepository;
        this.stallRepository = stallRepository;
    }

    @Transactional(readOnly = true)
    public List<AreaResponse> findAll() {
        return areaRepository.findAll().stream()
                .sorted(Comparator.comparing(Area::getDisplayOrder).thenComparing(Area::getCode))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AreaResponse create(AreaUpsertRequest request) {
        String code = normalizeCode(request.code());
        if (areaRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mã khu đã tồn tại");
        }
        Area area = areaRepository.save(new Area(
                code,
                request.name().trim(),
                blankToNull(request.description()),
                blankToNull(request.floorLabel()),
                request.displayOrder()
        ));
        return toResponse(area);
    }

    @Transactional
    public AreaResponse update(Long id, AreaUpsertRequest request) {
        Area area = findArea(id);
        String code = normalizeCode(request.code());
        if (areaRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mã khu đã tồn tại");
        }
        area.setCode(code);
        area.setName(request.name().trim());
        area.setDescription(blankToNull(request.description()));
        area.setFloorLabel(blankToNull(request.floorLabel()));
        area.setDisplayOrder(request.displayOrder());
        return toResponse(area);
    }

    @Transactional
    public void delete(Long id) {
        Area area = findArea(id);
        if (stallRepository.existsByArea(area)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể xóa khu đang có gian hàng");
        }
        areaRepository.delete(area);
    }

    private AreaResponse toResponse(Area area) {
        return new AreaResponse(
                area.getId(),
                area.getCode(),
                area.getName(),
                area.getDescription(),
                area.getFloorLabel(),
                area.getDisplayOrder()
        );
    }

    private Area findArea(Long id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khu vực"));
    }

    private String normalizeCode(String value) {
        return value.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
