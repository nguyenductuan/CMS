package com.vt.cms.campain.application.job;

import com.vt.cms.campain.application.service.CampainService;
import com.vt.cms.campain.domain.repository.CampainRepository;
import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.application.service.port.CampaignPort;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CampaignExpiryJob {
  private static final Integer SYSTEM_USER_ID = 0;
  //  private static final int LIMIT = 50;
  private final CampainRepository campainRepository;
  private final CampainService campainService;
  private final CampaignPort campaignPort;
  private final BuyerOrderService buyerOrderService;

  @Scheduled(cron = "0 0 10 * * *") // Job chạy lúc 10h sáng
  public void finishExpiredCampaigns() {
    var expiredCampaignIds = campainRepository.findExpiredActiveCampaignIds(LocalDateTime.now());
    if (expiredCampaignIds == null || expiredCampaignIds.isEmpty()) {
      return;
    }
    for (Integer campaignId : expiredCampaignIds) {
      try {
        campainService.finishCampain(campaignId, SYSTEM_USER_ID, "SYSTEM");
        log.info("Expired campaign finished. campaignId={}", campaignId);
      } catch (Exception ex) {
        // Một chiến dịch lỗi không ngăn các chiến dịch còn lại được xử lý.
        log.error("Could not finish expired campaign. campaignId={}", campaignId, ex);
      }
    }
  }
}
