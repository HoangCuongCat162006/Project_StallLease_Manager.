package com.stalllease.manager.seed;

import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.area.repository.AreaRepository;
import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import com.stalllease.manager.stall.repository.StallRepository;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantType;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AreaRepository areaRepository;
    private final StallRepository stallRepository;
    private final UserRepository userRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            AreaRepository areaRepository,
            StallRepository stallRepository,
            UserRepository userRepository,
            TenantProfileRepository tenantProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.areaRepository = areaRepository;
        this.stallRepository = stallRepository;
        this.userRepository = userRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDemoUsersAndTenantProfile();
        seedCatalog();
    }

    private void seedDemoUsersAndTenantProfile() {
        seedUser("Quản trị viên", "admin@gmail.com", "0901000001", UserRole.ADMIN);
        seedUser("Nhân viên vận hành", "staff@gmail.com", "0901000002", UserRole.STAFF);
        AppUser tenantUser = seedUser("Khách thuê mẫu", "user@gmail.com", "0901000003", UserRole.USER);

        tenantProfileRepository.findByUser(tenantUser).orElseGet(() -> {
            TenantProfile profile = new TenantProfile(tenantUser);
            profile.setTenantType(TenantType.BUSINESS);
            profile.setDisplayName("Công ty TNHH Mộc Nhiên");
            profile.setPhone("0901000003");
            profile.setAddress("12 Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh");
            profile.setBusinessName("Mộc Nhiên Coffee & Gifts");
            profile.setTaxCode("0312345678");
            profile.setBusinessLine("Cà phê, đồ uống và quà lưu niệm");
            profile.setNotes("Khách thuê mẫu dùng để demo hồ sơ, upload giấy tờ và luồng xét duyệt.");
            profile.setVerificationStatus(TenantVerificationStatus.PENDING_REVIEW);
            return tenantProfileRepository.save(profile);
        });
    }

    private AppUser seedUser(String fullName, String email, String phone, UserRole role) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            AppUser user = new AppUser(
                    fullName,
                    email,
                    phone,
                    passwordEncoder.encode("123456"),
                    role
            );
            user.setEmailVerified(true);
            return userRepository.save(user);
        });
    }

    private void seedCatalog() {
        if (areaRepository.count() > 0 || stallRepository.count() > 0) {
            return;
        }

        Area foodCourt = areaRepository.save(new Area(
                "A",
                "Khu A Food Court",
                "Cụm ẩm thực trong nhà với lưu lượng khách cao, phù hợp các thương hiệu F&B.",
                "Tầng 1 - Cánh Đông",
                1
        ));
        Area serviceKiosk = areaRepository.save(new Area(
                "B",
                "Khu B Kiosk Dịch vụ",
                "Dãy kiosk nhỏ gần lối vào, phù hợp dịch vụ tiện ích và đồ uống nhanh.",
                "Tầng 1 - Lối vào chính",
                2
        ));
        Area souvenir = areaRepository.save(new Area(
                "C",
                "Khu C Lưu niệm",
                "Khu bán hàng lưu niệm và sản phẩm địa phương, gần tuyến tham quan cuối.",
                "Tầng 2 - Gallery",
                3
        ));

        List<Stall> stalls = new ArrayList<>();
        addAreaStalls(stalls, foodCourt, "A", StallType.FOOD_COURT, 10);
        addAreaStalls(stalls, serviceKiosk, "B", StallType.KIOSK, 10);
        addAreaStalls(stalls, souvenir, "C", StallType.SOUVENIR, 10);

        stallRepository.saveAll(stalls);
    }

    private void addAreaStalls(List<Stall> stalls, Area area, String prefix, StallType type, int count) {
        for (int index = 1; index <= count; index++) {
            String code = prefix + "-" + String.format("%02d", index);
            BigDecimal size = BigDecimal.valueOf(switch (type) {
                case FOOD_COURT -> 18 + index;
                case KIOSK -> 8 + (index % 4);
                case SOUVENIR -> 12 + (index % 5);
                case RETAIL -> 14 + index;
            });
            BigDecimal monthlyPrice = BigDecimal.valueOf(switch (type) {
                case FOOD_COURT -> 18_000_000L + index * 750_000L;
                case KIOSK -> 9_000_000L + index * 450_000L;
                case SOUVENIR -> 12_000_000L + index * 550_000L;
                case RETAIL -> 14_000_000L + index * 650_000L;
            });
            BigDecimal deposit = monthlyPrice.multiply(BigDecimal.valueOf(2));
            StallStatus status = pickStatus(index);

            stalls.add(new Stall(
                    area,
                    code,
                    displayName(type, index),
                    type,
                    size,
                    monthlyPrice,
                    deposit,
                    status,
                    description(type, status),
                    imageFor(type),
                    ((index - 1) / 5) + 1,
                    ((index - 1) % 5) + 1
            ));
        }
    }

    private StallStatus pickStatus(int index) {
        if (index == 4) {
            return StallStatus.MAINTENANCE;
        }
        if (index == 3 || index == 8) {
            return StallStatus.RESERVED;
        }
        if (index == 2 || index == 5 || index == 9) {
            return StallStatus.OCCUPIED;
        }
        return StallStatus.AVAILABLE;
    }

    private String displayName(StallType type, int index) {
        return switch (type) {
            case FOOD_COURT -> "Gian ẩm thực cao cấp " + index;
            case KIOSK -> "Kiosk dịch vụ " + index;
            case SOUVENIR -> "Gian lưu niệm " + index;
            case RETAIL -> "Gian bán lẻ " + index;
        };
    }

    private String description(StallType type, StallStatus status) {
        String base = switch (type) {
            case FOOD_COURT -> "Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng.";
            case KIOSK -> "Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao.";
            case SOUVENIR -> "Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương.";
            case RETAIL -> "Mặt bằng bán lẻ linh hoạt cho thương hiệu nhỏ.";
        };
        return base + " Trạng thái hiện tại: " + statusLabel(status) + ".";
    }

    private String statusLabel(StallStatus status) {
        return switch (status) {
            case AVAILABLE -> "Sẵn sàng";
            case RESERVED -> "Đang giữ chỗ";
            case OCCUPIED -> "Đang thuê";
            case MAINTENANCE -> "Bảo trì";
        };
    }

    private String imageFor(StallType type) {
        return switch (type) {
            case FOOD_COURT -> "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80";
            case KIOSK -> "https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80";
            case SOUVENIR -> "https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80";
            case RETAIL -> "https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=1200&q=80";
        };
    }
}
