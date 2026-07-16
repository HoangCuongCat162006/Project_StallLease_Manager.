package com.stalllease.manager.publicsite.service;

import com.stalllease.manager.publicsite.dto.ChatbotMessageResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryRequest;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryStatusRequest;
import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import com.stalllease.manager.publicsite.entity.PublicLeaseInquiry;
import com.stalllease.manager.publicsite.repository.PublicLeaseInquiryRepository;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.repository.StallRepository;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicEngagementService {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final List<String> DEFAULT_SUGGESTIONS = List.of(
            "Thủ tục thuê gian hàng",
            "Giấy tờ cần chuẩn bị",
            "Tiền cọc và thanh toán",
            "Thời hạn hợp đồng"
    );

    private final PublicLeaseInquiryRepository inquiryRepository;
    private final StallRepository stallRepository;

    public PublicEngagementService(
            PublicLeaseInquiryRepository inquiryRepository,
            StallRepository stallRepository
    ) {
        this.inquiryRepository = inquiryRepository;
        this.stallRepository = stallRepository;
    }

    @Transactional
    public PublicLeaseInquiryResponse createInquiry(PublicLeaseInquiryRequest request) {
        Stall stall = request.stallId() == null
                ? null
                : stallRepository.findById(request.stallId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy gian hàng"));

        PublicLeaseInquiry inquiry = inquiryRepository.save(new PublicLeaseInquiry(
                stall,
                request.fullName().trim(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.phone().trim(),
                request.businessLine().trim(),
                request.desiredStartDate(),
                blankToNull(request.message())
        ));
        return toResponse(inquiry);
    }

    @Transactional(readOnly = true)
    public List<PublicLeaseInquiryResponse> findInquiries(PublicInquiryStatus status) {
        List<PublicLeaseInquiry> inquiries = status == null
                ? inquiryRepository.findAllByOrderByCreatedAtDesc()
                : inquiryRepository.findByStatusOrderByCreatedAtDesc(status);
        return inquiries.stream().map(this::toResponse).toList();
    }

    @Transactional
    public PublicLeaseInquiryResponse updateInquiry(Long id, PublicLeaseInquiryStatusRequest request) {
        PublicLeaseInquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy yêu cầu tư vấn"));
        inquiry.setStatus(request.status());
        inquiry.setStaffNote(blankToNull(request.staffNote()));
        return toResponse(inquiry);
    }

    public ChatbotMessageResponse answer(String message) {
        String normalized = normalize(message);
        String answer;

        if (containsAny(normalized, "giay to", "ho so", "cccd", "dang ky kinh doanh", "thu tuc")) {
            answer = "Khách thuê cá nhân cần CCCD; doanh nghiệp cần đăng ký kinh doanh, mã số thuế và giấy phép ngành hàng nếu thuộc lĩnh vực có điều kiện. Sau khi tạo tài khoản, bạn có thể tải các file PDF/JPG/PNG lên hồ sơ để Staff xét duyệt.";
        } else if (containsAny(normalized, "coc", "thanh toan", "vnpay", "hoa don")) {
            answer = "Sau khi hồ sơ thuê được duyệt, hệ thống tạo yêu cầu đặt cọc giữ chỗ. Bản demo hiện hỗ trợ thanh toán mock; VNPay sandbox là bước tích hợp tiếp theo. Hóa đơn thuê tháng được theo dõi theo trạng thái chưa trả, đã trả hoặc quá hạn.";
        } else if (containsAny(normalized, "hop dong", "thoi han", "gia han")) {
            answer = "Hợp đồng được Staff tạo sau khi đặt cọc thành công. Tenant có thể xem thời gian hiệu lực, phí thuê và tải hợp đồng; hệ thống cũng cảnh báo khi hợp đồng sắp hết hạn để xử lý gia hạn.";
        } else if (containsAny(normalized, "gia", "phi", "bao nhieu", "dien tich", "gian trong", "khu")) {
            answer = "Bạn có thể mở mục Gian hàng để lọc theo khu, loại, diện tích, ngân sách và trạng thái. Mỗi gian hiển thị giá thuê tháng, tiền cọc, diện tích và vị trí. Nếu cần tư vấn riêng, hãy gửi form đăng ký thuê để nhân viên liên hệ.";
        } else if (containsAny(normalized, "dang ky", "quy trinh", "bat dau", "thue gian")) {
            answer = "Quy trình gồm: chọn gian phù hợp → gửi yêu cầu tư vấn → đăng ký và xác thực email → hoàn thiện hồ sơ/giấy tờ → gửi đơn thuê → Staff duyệt → đặt cọc → tạo hợp đồng và hóa đơn.";
        } else {
            answer = "Mình có thể tư vấn nhanh về quy trình thuê, hồ sơ giấy tờ, giá/diện tích gian hàng, đặt cọc, thanh toán và hợp đồng. Bạn cũng có thể gửi form yêu cầu để Staff liên hệ trực tiếp.";
        }

        return new ChatbotMessageResponse(answer, DEFAULT_SUGGESTIONS);
    }

    private PublicLeaseInquiryResponse toResponse(PublicLeaseInquiry inquiry) {
        Stall stall = inquiry.getStall();
        return new PublicLeaseInquiryResponse(
                inquiry.getId(),
                stall == null ? null : stall.getId(),
                stall == null ? null : stall.getCode(),
                stall == null ? null : stall.getName(),
                inquiry.getFullName(),
                inquiry.getEmail(),
                inquiry.getPhone(),
                inquiry.getBusinessLine(),
                inquiry.getDesiredStartDate(),
                inquiry.getMessage(),
                inquiry.getStatus(),
                inquiry.getStaffNote(),
                inquiry.getCreatedAt()
        );
    }

    private String normalize(String value) {
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD);
        return DIACRITICS.matcher(decomposed)
                .replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }

    private boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
