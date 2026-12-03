package com.vt.cms.service;

import com.vt.cms.campain.application.service.CampainService;
import com.vt.cms.campain.domain.repository.CampainRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Tự động kết thúc các chiến dịch ACTIVE đã đến end_time.
 * Mỗi chiến dịch được xử lý qua CampainService.finishCampain để tái sử dụng
 * cùng luồng hủy đơn, hoàn kho và ghi lịch sử như thao tác kết thúc thủ công.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CampaignExpiryJob {
    private static final Integer SYSTEM_USER_ID = 0;

    private final CampainRepository campainRepository;
    private final CampainService campainService;

    @Scheduled(fixedDelayString = "${jobs.campaign-expiry.fixed-delay-ms:60000}")
    public void finishExpiredCampaigns() {
        var expiredCampaignIds = campainRepository.findExpiredActiveCampaignIds(LocalDateTime.now());
        if (expiredCampaignIds == null || expiredCampaignIds.isEmpty()) {
            return;
        }

        for (Integer campaignId : expiredCampaignIds) {
            try {
                campainService.finishCampain(campaignId, SYSTEM_USER_ID);
                log.info("Expired campaign finished. campaignId={}", campaignId);
            } catch (Exception ex) {
                // Một chiến dịch lỗi không ngăn các chiến dịch còn lại được xử lý.
                log.error("Could not finish expired campaign. campaignId={}", campaignId, ex);
            }
        }
    }
}
