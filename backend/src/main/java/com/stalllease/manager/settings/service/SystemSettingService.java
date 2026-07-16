package com.stalllease.manager.settings.service;

import com.stalllease.manager.settings.dto.SystemSettingResponse;
import com.stalllease.manager.settings.dto.SystemSettingUpdateRequest;
import com.stalllease.manager.settings.entity.SystemSetting;
import com.stalllease.manager.settings.repository.SystemSettingRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SystemSettingService {

    private static final Map<String, SettingDefinition> DEFINITIONS = definitions();

    private final SystemSettingRepository settingRepository;

    public SystemSettingService(SystemSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    @Transactional
    public List<SystemSettingResponse> findAll() {
        ensureDefaults();
        return DEFINITIONS.keySet().stream()
                .map(key -> settingRepository.findBySettingKey(key).orElseThrow())
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SystemSettingResponse update(String key, SystemSettingUpdateRequest request) {
        SettingDefinition definition = DEFINITIONS.get(key);
        if (definition == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khóa cấu hình");
        }
        validateValue(key, request.value());
        SystemSetting setting = settingRepository.findBySettingKey(key)
                .orElseGet(() -> settingRepository.save(new SystemSetting(
                        key,
                        definition.defaultValue(),
                        definition.description()
                )));
        setting.setSettingValue(request.value().trim());
        return toResponse(setting);
    }

    @Transactional(readOnly = true)
    public int getIntValue(String key, int fallback, int min, int max) {
        String value = settingRepository.findBySettingKey(key)
                .map(SystemSetting::getSettingValue)
                .orElse(String.valueOf(fallback));
        try {
            int parsed = Integer.parseInt(value);
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private void ensureDefaults() {
        DEFINITIONS.forEach((key, definition) -> settingRepository.findBySettingKey(key).orElseGet(() ->
                settingRepository.save(new SystemSetting(
                        key,
                        definition.defaultValue(),
                        definition.description()
                ))
        ));
    }

    private void validateValue(String key, String value) {
        if (List.of("deposit_hold_days", "contract_expiry_warning_days").contains(key)) {
            try {
                int number = Integer.parseInt(value.trim());
                if (number < 1 || number > 365) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá trị phải là số từ 1 đến 365");
            }
        }
    }

    private SystemSettingResponse toResponse(SystemSetting setting) {
        return new SystemSettingResponse(
                setting.getSettingKey(),
                setting.getSettingValue(),
                setting.getDescription()
        );
    }

    private static Map<String, SettingDefinition> definitions() {
        Map<String, SettingDefinition> values = new LinkedHashMap<>();
        values.put("organization_name", new SettingDefinition("StallLease Center", "Tên đơn vị vận hành hiển thị trên hệ thống"));
        values.put("support_email", new SettingDefinition("support@stalllease.local", "Email tiếp nhận yêu cầu hỗ trợ"));
        values.put("support_phone", new SettingDefinition("0901 000 000", "Số điện thoại hỗ trợ khách thuê"));
        values.put("deposit_hold_days", new SettingDefinition("7", "Số ngày khách thuê được giữ chỗ để đặt cọc"));
        values.put("contract_expiry_warning_days", new SettingDefinition("30", "Số ngày cảnh báo trước khi hợp đồng hết hạn"));
        return values;
    }

    private record SettingDefinition(String defaultValue, String description) {
    }
}
