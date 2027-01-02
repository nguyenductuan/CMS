package com.vt.cms.Log.domain.repository;

import com.vt.cms.Log.application.dto.ressponse.ActionLogResponse;
import com.vt.cms.Log.domain.entity.Actionlog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderActionLogRepository {

  List<ActionLogResponse> listactionlog(Integer orderId);

  void saveorder(Actionlog orderActionLog);
}
