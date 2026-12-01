package com.vt.cms.campain.application.service.Impl;

import com.vt.cms.campain.application.dto.response.CampaignProductResponse;
import com.vt.cms.campain.application.dto.response.CampainResponse;
import com.vt.cms.campain.application.service.CampaignQueryService;
import com.vt.cms.campain.application.service.mapper.CampaignEntityMapper;
import com.vt.cms.campain.domain.repository.CampainProductRepository;
import com.vt.cms.campain.domain.repository.CampainRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CampaignQueryServiceImpl implements CampaignQueryService {
  final CampainRepository campainRepository;
  final CampainProductRepository campainProductRepository;

  public CampaignQueryServiceImpl(
      CampainRepository campainRepository, CampainProductRepository campainProductRepository) {
    this.campainRepository = campainRepository;
    this.campainProductRepository = campainProductRepository;
  }

  @Override
  public List<CampainResponse> getCampaignInfoById(Set<Integer> campainids) {
    return campainRepository.findAllCampainByIds(campainids).stream()
        .map(CampaignEntityMapper::toCampainInfo)
        .toList();
  }

  @Override
  public List<CampaignProductResponse> findCampaignProductByCampaignIdIn(Set<Integer> campainids) {
    return campainProductRepository.findCampaignProductByCampaignIdIn(campainids).stream()
        .map(CampaignEntityMapper::toCampainProductInfo)
        .toList();
  }

  @Override
  public boolean isCampaignExpried(LocalDateTime endtime) {
    return endtime.isBefore(LocalDateTime.now());
  }

  public int decreaseStock(Integer campaignProductId, Integer quantity) {
    return campainProductRepository.decreaseStock(campaignProductId, quantity);
  }

  public int decreaseTotalStock(Integer campaignId, Integer quantity) {
    return campainRepository.decreaseTotalStock(campaignId, quantity);
  }
}
