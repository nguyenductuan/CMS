package com.vt.cms.campain.application.service;

import com.vt.cms.campain.application.dto.response.CampaignProductResponse;
import com.vt.cms.campain.application.dto.response.CampainResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface CampaignQueryService {
  List<CampainResponse> getCampaignInfoById(Set<Integer> campaignIds);

  List<CampaignProductResponse> findCampaignProductByCampaignIdIn(Set<Integer> campaignIds);

  boolean isCampaignExpried(LocalDateTime endtime);

  int decreaseStock(Integer campaignProductId, Integer quantity);

  int decreaseTotalStock(Integer campaignId, Integer quantity);
}
