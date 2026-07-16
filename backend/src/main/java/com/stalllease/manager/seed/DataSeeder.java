package com.stalllease.manager.seed;

import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.area.repository.AreaRepository;
import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import com.stalllease.manager.stall.repository.StallRepository;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantType;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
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
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final LeaseContractRepository leaseContractRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean demoBusinessDataEnabled;

    public DataSeeder(
            AreaRepository areaRepository,
            StallRepository stallRepository,
            UserRepository userRepository,
            TenantProfileRepository tenantProfileRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            LeaseContractRepository leaseContractRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.demo-business-data.enabled:false}") boolean demoBusinessDataEnabled
    ) {
        this.areaRepository = areaRepository;
        this.stallRepository = stallRepository;
        this.userRepository = userRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.leaseContractRepository = leaseContractRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoBusinessDataEnabled = demoBusinessDataEnabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDemoUsersAndTenantProfile();
        seedCatalog();
        if (demoBusinessDataEnabled) {
            seedDemoBusinessData();
        }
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

    private void seedDemoBusinessData() {
        AppUser staff = userRepository.findByEmailIgnoreCase("staff@gmail.com").orElseThrow();
        List<TenantProfile> tenants = seedDemoTenants();
        List<String> stallCodes = List.of(
                "A-02", "A-05", "A-09", "B-02", "B-05",
                "B-09", "C-02", "C-05", "C-09", "C-03"
        );

        for (int index = 0; index < stallCodes.size(); index++) {
            String contractNumber = "HD-DEMO-" + String.format("%03d", index + 1);
            if (leaseContractRepository.existsByContractNumber(contractNumber)) {
                continue;
            }

            Stall stall = stallRepository.findByCodeIgnoreCase(stallCodes.get(index)).orElseThrow();
            if (leaseContractRepository.existsByStall(stall)) {
                continue;
            }
            TenantProfile tenant = tenants.get(index % tenants.size());
            ContractStatus status = demoContractStatus(index);
            LocalDate startDate = LocalDate.now().minusMonths(12L - index);
            LocalDate endDate = switch (status) {
                case EXPIRED -> LocalDate.now().minusDays(35);
                case TERMINATED -> LocalDate.now().plusMonths(4);
                default -> LocalDate.now().plusMonths(index + 1L);
            };

            LeaseApplication application = new LeaseApplication(
                    tenant,
                    stall,
                    startDate,
                    endDate,
                    tenant.getBusinessLine(),
                    "Hồ sơ thuê mẫu phục vụ trình diễn hệ thống"
            );
            application.setStatus(LeaseApplicationStatus.DEPOSIT_PAID);
            application.setReviewNote("Hồ sơ demo đã được xác minh và hoàn tất đặt cọc");
            application.setReviewedBy(staff);
            application.setReviewedAt(startDate.atTime(9, 0));
            leaseApplicationRepository.save(application);

            PaymentTransaction deposit = new PaymentTransaction(
                    application,
                    PaymentType.DEPOSIT,
                    stall.getDepositAmount(),
                    startDate.minusDays(7).atTime(23, 59),
                    "Tiền cọc giữ chỗ của dữ liệu demo"
            );
            deposit.setStatus(PaymentStatus.PAID);
            deposit.setPaymentMethod(index % 2 == 0 ? PaymentMethod.VNPAY : PaymentMethod.CASH);
            deposit.setPaidAt(startDate.minusDays(9).atTime(10, 30));
            deposit.setTransactionCode("DEPOSIT-DEMO-" + String.format("%03d", index + 1));
            paymentTransactionRepository.save(deposit);

            LeaseContract contract = new LeaseContract(
                    application,
                    tenant,
                    stall,
                    contractNumber,
                    status,
                    startDate,
                    endDate,
                    stall.getDepositAmount(),
                    stall.getMonthlyPrice(),
                    "Hợp đồng mẫu: thanh toán tiền thuê trước ngày 05 hằng tháng và tuân thủ nội quy vận hành.",
                    staff,
                    startDate.atTime(8, 30)
            );
            if (status == ContractStatus.TERMINATED) {
                contract.setTerminatedAt(LocalDateTime.now().minusDays(12));
                contract.setTerminationReason("Hai bên thống nhất kết thúc sớm hợp đồng demo");
                contract.setTerminatedBy(staff);
            }
            leaseContractRepository.save(contract);
            stall.setStatus(status == ContractStatus.ACTIVE ? StallStatus.OCCUPIED : StallStatus.AVAILABLE);
            seedInvoices(application, contract, index);
        }
    }

    private List<TenantProfile> seedDemoTenants() {
        List<DemoTenant> definitions = List.of(
                new DemoTenant("Khách thuê mẫu", "user@gmail.com", "0901000003", "Công ty TNHH Mộc Nhiên", "Mộc Nhiên Coffee & Gifts", "0312345678", "Cà phê, đồ uống và quà lưu niệm", TenantType.BUSINESS),
                new DemoTenant("Nguyễn Minh Anh", "tenant01@stalllease.demo", "0902000001", "Minh Anh Bakery", "Minh Anh Bakery", "0312000001", "Bánh ngọt và đồ uống", TenantType.BUSINESS),
                new DemoTenant("Trần Quốc Bảo", "tenant02@stalllease.demo", "0902000002", "Bảo Việt Souvenir", "Bảo Việt Souvenir", "0312000002", "Quà lưu niệm", TenantType.BUSINESS),
                new DemoTenant("Lê Thu Hà", "tenant03@stalllease.demo", "0902000003", "Thu Hà Handmade", "Thu Hà Handmade", "0312000003", "Sản phẩm thủ công", TenantType.INDIVIDUAL),
                new DemoTenant("Phạm Gia Huy", "tenant04@stalllease.demo", "0902000004", "Huy Mobile Service", "Huy Mobile Service", "0312000004", "Dịch vụ tiện ích", TenantType.BUSINESS),
                new DemoTenant("Võ Ngọc Lan", "tenant05@stalllease.demo", "0902000005", "Lan Organic", "Lan Organic", "0312000005", "Thực phẩm hữu cơ", TenantType.BUSINESS),
                new DemoTenant("Đặng Hoàng Nam", "tenant06@stalllease.demo", "0902000006", "Nam Travel Store", "Nam Travel Store", "0312000006", "Phụ kiện du lịch", TenantType.BUSINESS),
                new DemoTenant("Bùi Khánh Linh", "tenant07@stalllease.demo", "0902000007", "Linh Art Corner", "Linh Art Corner", "0312000007", "Tranh và đồ trang trí", TenantType.INDIVIDUAL)
        );

        List<TenantProfile> profiles = new ArrayList<>();
        for (int index = 0; index < definitions.size(); index++) {
            DemoTenant definition = definitions.get(index);
            AppUser user = seedUser(definition.fullName(), definition.email(), definition.phone(), UserRole.USER);
            TenantProfile profile = tenantProfileRepository.findByUser(user).orElseGet(() ->
                    tenantProfileRepository.save(new TenantProfile(user))
            );
            profile.setTenantType(definition.tenantType());
            profile.setDisplayName(definition.displayName());
            profile.setPhone(definition.phone());
            profile.setAddress((20 + index) + " Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh");
            profile.setBusinessName(definition.businessName());
            profile.setTaxCode(definition.taxCode());
            profile.setBusinessLine(definition.businessLine());
            profile.setNotes("Hồ sơ khách thuê mẫu số " + (index + 1));
            profile.setVerificationStatus(TenantVerificationStatus.VERIFIED);
            profiles.add(profile);
        }
        return profiles;
    }

    private void seedInvoices(LeaseApplication application, LeaseContract contract, int contractIndex) {
        YearMonth currentPeriod = YearMonth.now();
        for (int monthOffset = 2; monthOffset >= 0; monthOffset--) {
            YearMonth period = currentPeriod.minusMonths(monthOffset);
            if (paymentTransactionRepository.existsByLeaseContractAndTypeAndBillingPeriod(
                    contract,
                    PaymentType.MONTHLY_RENT,
                    period.toString()
            )) {
                continue;
            }

            LocalDateTime dueAt = period.atDay(Math.min(5, period.lengthOfMonth())).atTime(23, 59);
            PaymentTransaction invoice = new PaymentTransaction(
                    application,
                    contract,
                    PaymentType.MONTHLY_RENT,
                    contract.getMonthlyRent(),
                    period.toString(),
                    dueAt,
                    "Hóa đơn tiền thuê demo kỳ " + period
            );
            PaymentStatus status = demoInvoiceStatus(contract, contractIndex, monthOffset);
            invoice.setStatus(status);
            if (status == PaymentStatus.PAID) {
                invoice.setPaidAt(dueAt.minusDays(2));
                invoice.setPaymentMethod((contractIndex + monthOffset) % 2 == 0 ? PaymentMethod.VNPAY : PaymentMethod.CASH);
                invoice.setTransactionCode("RENT-DEMO-" + String.format("%03d", contractIndex + 1) + "-" + period);
            } else if (status == PaymentStatus.CANCELLED) {
                invoice.setCancelledAt(LocalDateTime.now().minusDays(10));
                invoice.setCancellationReason("Hợp đồng demo không còn hiệu lực");
            }
            paymentTransactionRepository.save(invoice);
        }
    }

    private ContractStatus demoContractStatus(int index) {
        if (index == 8) {
            return ContractStatus.EXPIRED;
        }
        if (index == 9) {
            return ContractStatus.TERMINATED;
        }
        return ContractStatus.ACTIVE;
    }

    private PaymentStatus demoInvoiceStatus(LeaseContract contract, int contractIndex, int monthOffset) {
        if (contract.getStatus() == ContractStatus.TERMINATED && monthOffset == 0) {
            return PaymentStatus.CANCELLED;
        }
        if (monthOffset == 2) {
            return PaymentStatus.PAID;
        }
        if (monthOffset == 1) {
            return contractIndex % 3 == 0 ? PaymentStatus.OVERDUE : PaymentStatus.PAID;
        }
        return contract.getStatus() == ContractStatus.ACTIVE && contractIndex % 2 == 0
                ? PaymentStatus.PAID
                : PaymentStatus.UNPAID;
    }

    private record DemoTenant(
            String fullName,
            String email,
            String phone,
            String displayName,
            String businessName,
            String taxCode,
            String businessLine,
            TenantType tenantType
    ) {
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
