package com.vt.cms.base.response;

import com.vt.cms.base.request.PageInfo;
import lombok.Data;

@Data
public class PagingResponse<T> {
  private PageInfo pageInfo;
  private T data;
}
