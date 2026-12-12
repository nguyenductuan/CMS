package com.vt.cms.Log.domain.repository;

import com.vt.cms.Log.domain.entity.Actionlog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderActionLogRepository {

  void saveorder(Actionlog orderActionLog);
}
