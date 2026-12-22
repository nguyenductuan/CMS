package com.vt.cms.base.enums;

public enum MessageCode {
  PRODUCT_NOT_UPDATE_STATUS("E001", "Sản phẩm không được cập nhật trạng thái"),
  UPDATE_PRODUCT_FAILED("E002", "Cập nhật sản phẩm thất bại"),
  PRODUCT_NOT_IN_APPROVAL("E003", "Trạng thái sản phẩm không được duyệt"),
  PRODUCT_APPROVE_FAILED("E004", "Duyệt sản phẩm thất bại"),
  PRODUCT_REJECT_FAILED("E005", "Từ chối sản phẩm thất bại"),
  PRODUCT_NOT_IN_REJECT("E006", "Trạng thái sản phẩm không được từ chối"),
  PRODUCT_MAX_LENGTH("Product_007", "Tên sản phẩm không được quá 255 ký tự"),
  PRODUCT_FORBIDDEN("PRODUCT_002", "Bạn không có quyền thao tác sản phẩm này"),
  // Phân trang
  PAGE_NO_MUST_BE_GREATER_THAN_OR_EQUAL_TO_0("E007", "pageNo phải >= 0"),
  PAGE_SIZE_MUST_BE_BETWEEN_1_AND_100("E008", "pageSize phải nằm trong khoảng 1..100"),
  PAGE_NOT_FOUND("E009", "Thông tin phân trang không đợc để trống"),
  PRODUCT_NOT_IN_CREATED("PRODUCT_01", "Trạng thái tạo sản phẩm không hợp lệ"),
  // Chiến dịch
  CAMPAIN_DELETE_FAILED("E010", "Xo chiến dịch không thành công"),
  TIME_INVALID("E11", "Thời gian không hợp lệ"),
  CAMPAIGN_INACTIVE("E12", "Chiến dịch bị xóa hoặc hết thời gian"),
  // Stock
  STOCK_INVALID("STOCK_001", "Số lượng tồn kho không hợp lệ"),
  STOCK_NOT_ENOUGH("STOCK_002", "Số lượng sản phẩm trong kho không đủ"),
  STOCK_INSUFFICIENT(" STOCK_003", "Số lượng tồn kho không đủ"),
  SKU_OUT_OF_STOCK("STOCK_004", "SKuID hết hàng"),
  TON_KHO_SKU_PHAI_0("STOCK_005", "Tồn kho SKU phải >= 0"),
  SKU_NOT_IN_CREATED("SKU_001", "Trạng thái SKU không hợp lệ"),
  SKU_INFO("SKU007", "Thông tin SKU >0"),
  MA_SKU_DA_TON_TAI("MA_SKU_DA_TON_TAI", "Mã SKU đã tồn tại trong hệ thống"),
  INSUFFICIENT_STOCK("E14", "Không đủ hàng"),
  ENTITY_NOT_FOUND("E15", "Khoong tìm thấy dữ liệu"),
  INVALID_TOTAL_AMOUNT("E16", "Số tiền không hợp lệ"),
  ORDER_ALREADY_CANCELLED("E17", "Đơn hàng đã bị hủy"),
  TOTAL_AMOUNT_MISMATCH("E18", "Tổng tiền không khớp với tổng tiền đơn hàng"),
  STATUS_PARTNER_INVALID("E19", "The status partner is not valid."),
  SHIPPING_NOT_FOUND("SHIPPING_NOT_FOUND", "Phương thức vận chuyển không tồn tại"),
  INVALID_SHIPPING_FEE("INVALID_SHIPPING_FEE", "Phí vận chuyển không hợp lệ"),
  INVALID_ORDER("INVALID_ORDER", "Thông tin đơn hàng không hợp lệ"),
  INVALID_PRICE("INVALID_PRICE", "Giá sản phẩm không hợp lệ"),
  PRODUCT_NOT_FOUND("PRODUCT_NOT_FOUND", "Sản phẩm không tồn tại"),
  CANNOT_CREATE_PRODUCT("CANNOT_CREATE_PRODUCT", "Không thể tạo sản phẩm"),
  SKU_NOT_FOUND("SKU_NOT_FOUND", "SKU không tồn tại"),
  SKU_NOT_ACTIVE("SKU_NOT_ACTIVE", "SKU không ở trạng thái ACTIVE"),
  PRICE_NOT_FOUND_SKU(
      "PRICE_NOT_FOUND_SKU",
      "Giá sản phẩm không tồn tạisản phẩm không tồn tạisản phẩm không tồn tại"),

  INVALID_QUANTITY("INVALID_QUANTITY", "Số lượng sản phẩm không hợp lệ"),
  CAMPAIN_STATUS_INVALID("CAMPAIN_STATUS_INVALID", "Trạng thái campain không hợp lệ"),
  PRODUCT_SKU_NOT_FOUND("PRODUCT_SKU_NOT_FOUND", "SKU sản phẩm không tồn tại"),
  MA_KHO_KHONG_DUOC_DE_TRONG("MA_KHO_KHONG_DUOC_DE_TRONG", "Mã kho không được để trống"),
  MA_VAN_DON_KHONG_DUOC_DE_TRONG(
      "MA_VAN_DON_KHONG_DUOC_DE_TRONG", "Mã vận đơn không được để trống"),
  MA_TRANG_THAI_VAN_CHUYEN_KHONG_DUOC_HO_TRO(
      "MA_TRANG_THAI_VAN_CHUYEN_KHONG_DUOC_HO_TRO", "Mã trạng thái vận chuyển không được hỗ trợ"),
  KHONG_XAC_DINH_DUOC_NGUOI_NHAN_HANG(
      "KHONG_XAC_DINH_DUOC_NGUOI_NHAN_HANG", "Không xác định được người nhận hàng"),
  ID_DON_HANG_KHONG_HOP_LE("ID_DON_HANG_KHONG_HOP_LE", "ID đơn hàng không hợp lệ"),
  TOI_DA_10_ANH("TOI_DA_10_ANH", "Tối đa 10 ảnh"),
  TOI_DA_3_VIDEO("TOI_DA_3_VIDEO", "Tối đa 3 video"),
  KHONG_TIM_THAY_DON_HANG_CUA_NGUOI_DUNG(
      "KHONG_TIM_THAY_DON_HANG_CUA_NGUOI_DUNG", "Không tìm thấy đơn hàng của người dùng"),
  KHONG_XAC_DINH_DUOC_TAI_KHOAN_NGUOI_MUA(
      "KHONG_XAC_DINH_DUOC_TAI_KHOAN_NGUOI_MUA", "Không xác định được tài khoản người mua"),
  MEDIA_KHONG_HOP_LE("MEDIA_KHONG_HOP_LE", "Media không hợp lệ"),
  KHONG_TIM_THAY_YEU_CAU_TRA_HANG_CUA_BUYER(
      "KHONG_TIM_THAY_YEU_CAU_TRA_HANG_CUA_BUYER", "Không tìm thấy yêu cầu trả hàng của Buyer"),
  KHONG_TIM_THAY_YEU_CAU_TRA_HANG(
      "KHONG_TIM_THAY_YEU_CAU_TRA_HANG", "Không tìm thấy yêu cầu trả hàng"),
  PHUONG_THUC_PHAI_LA_RETURN_AND_REFUND_HOAC_REFUN(
      "PHUONG_THUC_PHAI_LA_RETURN_AND_REFUND_HOAC_REFUN",
      "Phương thức phải là RETURN_AND_REFUND hoặc REFUND_IMMEDIATELY"),
  TEN_DANG_NHAP_HOAC_MAT_KHAU_KHONG_CHINH_XAC(
      "TEN_DANG_NHAP_HOAC_MAT_KHAU_KHONG_CHINH_XAC", "Tên đăng nhập hoặc mật khẩu không chính xác"),
  TOI_DA_10_ANH_CHO_MOI_DANH_GIA(
      "TOI_DA_10_ANH_CHO_MOI_DANH_GIA", "Tối đa 10 ảnh cho mỗi đánh giá"),
  TOI_DA_3_VIDEO_CHO_MOI_DANH_GIA(
      "TOI_DA_3_VIDEO_CHO_MOI_DANH_GIA", "Tối đa 3 video cho mỗi đánh giá"),
  CHI_CHU_DON_HANG_DA_GIAO_DA_NHAN_MOI_DUOC_DANH_G(
      "CHI_CHU_DON_HANG_DA_GIAO_DA_NHAN_MOI_DUOC_DANH_G",
      "Chỉ chủ đơn hàng đã giao/đã nhận mới được đánh giá đúng SKU của đơn"),
  DANH_SACH_MEDIA_KHONG_HOP_LE("DANH_SACH_MEDIA_KHONG_HOP_LE", "Danh sách media không hợp lệ"),
  TEN_DANG_NHAP_DA_TON_TAI("TEN_DANG_NHAP_DA_TON_TAI", "Tên đăng nhập đã tồn tại"),
  CAN_TRUYEN_CA_FROMDATE_VA_TODATE(
      "CAN_TRUYEN_CA_FROMDATE_VA_TODATE", "Cần truyền cả fromDate và toDate"),
  TODATE_PHAI_LON_HON_HOAC_BANG_FROMDATE(
      "TODATE_PHAI_LON_HON_HOAC_BANG_FROMDATE", "toDate phải lớn hơn hoặc bằng fromDate"),
  CAMPAIGN_ID_VA_TRANG_THAI_LA_BAT_BUOC(
      "CAMPAIGN_ID_VA_TRANG_THAI_LA_BAT_BUOC", "Campaign ID và trạng thái là bắt buộc"),
  CAMPAIGN_ID_KHONG_HOP_LE("CAMPAIGN_ID_KHONG_HOP_LE", "Campaign ID không hợp lệ"),
  YEU_CAU_XOA_GIO_HANG_KHONG_DUOC_DE_TRONG(
      "YEU_CAU_XOA_GIO_HANG_KHONG_DUOC_DE_TRONG", "Yêu cầu xóa giỏ hàng không được để trống"),
  DANH_SACH_PRODUCT_ID_KHONG_DUOC_DE_TRONG(
      "DANH_SACH_PRODUCT_ID_KHONG_DUOC_DE_TRONG", "Danh sách product ID không được để trống"),
  TAT_CA_PRODUCT_ID_PHAI_LON_HON_0(
      "TAT_CA_PRODUCT_ID_PHAI_LON_HON_0", "Tất cả product ID phải lớn hơn 0"),
  SAN_PHAM_KHONG_TON_TAI("SAN_PHAM_KHONG_TON_TAI", "Sản phẩm không tồn tại"),
  SKU_KHONG_TON_TAI_HOAC_KHONG_THUOC_SAN_PHAM_DA_C(
      "SKU_KHONG_TON_TAI_HOAC_KHONG_THUOC_SAN_PHAM_DA_C",
      "SKU không tồn tại hoặc không thuộc sản phẩm đã chọn"),
  SO_LUONG_YEU_CAU_VUOT_QUA_TON_KHO_SKU(
      "SO_LUONG_YEU_CAU_VUOT_QUA_TON_KHO_SKU", "Số lượng yêu cầu vượt quá tồn kho SKU"),
  SO_LUONG_SAN_PHAM_VUOT_GIOI_HAN_CHO_PHEP(
      "SO_LUONG_SAN_PHAM_VUOT_GIOI_HAN_CHO_PHEP", "Số lượng sản phẩm vượt giới hạn cho phép"),
  TONG_SO_LUONG_SKU_TRONG_GIO_VUOT_QUA_TON_KHO(
      "TONG_SO_LUONG_SKU_TRONG_GIO_VUOT_QUA_TON_KHO",
      "Tổng số lượng SKU trong giỏ vượt quá tồn kho"),
  YEU_CAU_KHONG_DUOC_DE_TRONG("YEU_CAU_KHONG_DUOC_DE_TRONG", "Yêu cầu không được để trống"),
  PRODUCT_ID_PHAI_LON_HON_0("PRODUCT_ID_PHAI_LON_HON_0", "Product ID phải lớn hơn 0"),
  SKU_ID_PHAI_LON_HON_0("SKU_ID_PHAI_LON_HON_0", "SKU ID phải lớn hơn 0"),
  SO_LUONG_SAN_PHAM_PHAI_LON_HON_0(
      "SO_LUONG_SAN_PHAM_PHAI_LON_HON_0", "Số lượng sản phẩm phải lớn hơn 0"),
  USER_ID_PHAI_LON_HON_0("USER_ID_PHAI_LON_HON_0", "User ID phải lớn hơn 0"),
  YEU_CAU_THANH_TOAN_KHONG_HOP_LE(
      "YEU_CAU_THANH_TOAN_KHONG_HOP_LE", "Yêu cầu thanh toán không hợp lệ"),
  KHONG_TIM_THAY_GIAO_DICH_THANH_TOAN(
      "KHONG_TIM_THAY_GIAO_DICH_THANH_TOAN", "Không tìm thấy giao dịch thanh toán"),
  KHONG_TIM_THAY_DON_HANG("KHONG_TIM_THAY_DON_HANG", "Không tìm thấy đơn hàng"),
  SO_TIEN_THANH_TOAN_KHONG_HOP_LE(
      "SO_TIEN_THANH_TOAN_KHONG_HOP_LE", "Số tiền thanh toán không hợp lệ"),
  SO_TIEN_CALLBACK_KHONG_KHOP_TONG_TIEN_DON_HANG(
      "SO_TIEN_CALLBACK_KHONG_KHOP_TONG_TIEN_DON_HANG",
      "Số tiền callback không khớp tổng tiền đơn hàng"),
  THONG_TIN_TAO_THANH_TOAN_KHONG_HOP_LE(
      "THONG_TIN_TAO_THANH_TOAN_KHONG_HOP_LE", "Thông tin tạo thanh toán không hợp lệ"),
  SO_TIEN_THANH_TOAN_KHONG_KHOP_TONG_TIEN_DON_HANG(
      "SO_TIEN_THANH_TOAN_KHONG_KHOP_TONG_TIEN_DON_HANG",
      "Số tiền thanh toán không khớp tổng tiền đơn hàng"),
  ID_SAN_PHAM_KHONG_HOP_LE("ID_SAN_PHAM_KHONG_HOP_LE", "ID sản phẩm không hợp lệ"),
  THONG_TIN_PHAN_TRANG_KHONG_DUOC_DE_TRONG(
      "THONG_TIN_PHAN_TRANG_KHONG_DUOC_DE_TRONG", "Thông tin phân trang không được để trống"),
  PAGENO_PHAI_0("PAGENO_PHAI_0", "pageNo phải >= 0"),
  PAGESIZE_PHAI_NAM_TRONG_KHOANG_1_100(
      "PAGESIZE_PHAI_NAM_TRONG_KHOANG_1_100", "pageSize phải nằm trong khoảng 1..100"),
  MA_KHO_KHONG_HOP_LE("MA_KHO_KHONG_HOP_LE", "Mã kho không hợp lệ"),
  KHONG_TIM_THAY_KHO("KHONG_TIM_THAY_KHO", "Không tìm thấy kho"),
  TEN_KHO_KHONG_DUOC_DE_TRONG("TEN_KHO_KHONG_DUOC_DE_TRONG", "Tên kho không được để trống"),
  SKU_VA_SO_LUONG_DIEU_CHINH_PHAI_HOP_LE_SO_LUONG_(
      "SKU_VA_SO_LUONG_DIEU_CHINH_PHAI_HOP_LE_SO_LUONG_",
      "SKU và số lượng điều chỉnh phải hợp lệ, số lượng không được bằng 0"),
  KHONG_TIM_THAY_SKU_HOAC_SKU_DA_BI_XOA(
      "KHONG_TIM_THAY_SKU_HOAC_SKU_DA_BI_XOA", "Không tìm thấy SKU hoặc SKU đã bị xóa"),
  LY_DO_DIEU_CHINH_KHONG_DUOC_VUOT_QUA_255_KY_TU(
      "LY_DO_DIEU_CHINH_KHONG_DUOC_VUOT_QUA_255_KY_TU",
      "Lý do điều chỉnh không được vượt quá 255 ký tự"),
  LIMIT_PHAI_NAM_TRONG_KHOANG_1_DEN_200(
      "LIMIT_PHAI_NAM_TRONG_KHOANG_1_DEN_200", "limit phải nằm trong khoảng 1 đến 200"),
  SKU_KHONG_HOP_LE("SKU_KHONG_HOP_LE", "SKU không hợp lệ"),
  ORDER_NOT_FOUND("ORDER_NOT_FOUND", "Không tìm thấy đơn hàng:"),
  INVALID_EXPORT_TAB("INVALID_EXPORT_TAB", "Tên tab không được hỗ trợ:"),
  CAMPAIGN_NOT_FOUND("CAMPAIGN_NOT_FOUND", "Không tìm thấy chiến dịch:"),
  REQUEST_IS_REQUIRED("REQUEST_IS_REQUIRED", "Request is required"),
  TEN_CHIEN_DICH_KHONG_DUOC_DE_TRONG(
      "TEN_CHIEN_DICH_KHONG_DUOC_DE_TRONG", "Tên chiến dịch không được để trống"),
  TONG_TON_KHO_CHIEN_DICH_PHAI_0(
      "TONG_TON_KHO_CHIEN_DICH_PHAI_0", "Tổng tồn kho chiến dịch phải >= 0"),
  START_TIME_AND_END_TIME_ARE_REQUIRED(
      "START_TIME_AND_END_TIME_ARE_REQUIRED", "Start time and end time are required"),
  START_TIME_MUST_BE_BEFORE_OR_EQUAL_TO_END_TIME(
      "START_TIME_MUST_BE_BEFORE_OR_EQUAL_TO_END_TIME",
      "Start time must be before or equal to end time"),
  CAMPAIGN_MUST_CONTAIN_AT_LEAST_ONE_PRODUCT(
      "CAMPAIGN_MUST_CONTAIN_AT_LEAST_ONE_PRODUCT", "Campaign must contain at least one product"),
  PRODUCT_ID_MUST_BE_VALID("PRODUCT_ID_MUST_BE_VALID", "Product ID must be valid"),
  EACH_CAMPAIGN_PRODUCT_MUST_CONTAIN_AT_LEAST_ONE_(
      "EACH_CAMPAIGN_PRODUCT_MUST_CONTAIN_AT_LEAST_ONE_",
      "Each campaign product must contain at least one SKU"),
  SKU_ID_IS_REQUIRED("SKU_ID_IS_REQUIRED", "SKU ID is required"),
  DUPLICATE_SKU_ID("DUPLICATE_SKU_ID", "Duplicate SKU ID: "),
  DISCOUNT_IS_REQUIRED("DISCOUNT_IS_REQUIRED", "Discount is required"),
  DISCOUNT_MUST_BE_AN_INTEGER("DISCOUNT_MUST_BE_AN_INTEGER", "Discount must be an integer"),
  DISCOUNT_MUST_NOT_EXCEED_100("DISCOUNT_MUST_NOT_EXCEED_100", "Discount must not exceed 100%"),
  THONG_TIN_SAN_PHAM_KHONG_DUOC_DE_TRONG(
      "THONG_TIN_SAN_PHAM_KHONG_DUOC_DE_TRONG", "Thông tin sản phẩm không được để trống"),
  TEN_SAN_PHAM_KHONG_DUOC_DE_TRONG(
      "TEN_SAN_PHAM_KHONG_DUOC_DE_TRONG", "Tên sản phẩm không được để trống"),
  SAN_PHAM_PHAI_CO_IT_NHAT_MOT_SKU(
      "SAN_PHAM_PHAI_CO_IT_NHAT_MOT_SKU", "Sản phẩm phải có ít nhất một SKU"),
  THONG_TIN_SKU_KHONG_DUOC_DE_TRONG(
      "THONG_TIN_SKU_KHONG_DUOC_DE_TRONG", "Thông tin SKU không được để trống"),
  MA_SKU_BI_TRUNG_TRONG_REQUEST("MA_SKU_BI_TRUNG_TRONG_REQUEST", "Mã SKU bị trùng trong request: "),
  GIA_SKU_PHAI_LON_HON_0("GIA_SKU_PHAI_LON_HON_0", "Giá SKU phải lớn hơn 0: "),

  ANH_SKU_KHONG_DUOC_DE_TRONG("ANH_SKU_KHONG_DUOC_DE_TRONG", "Ảnh SKU không được để trống: "),
  THIEU("THIEU", "Thiếu "),
  DU_LIEU_SAN_PHAM_KHONG_THE_CHUYEN_DOI_SANG_JSON(
      "DU_LIEU_SAN_PHAM_KHONG_THE_CHUYEN_DOI_SANG_JSON",
      "Dữ liệu sản phẩm không thể chuyển đổi sang JSON"),
  CHI_DUOC_XOA_SAN_PHAM_DANG_CHO_DUYET("E020", "Chỉ được xóa sản phẩm đang chờ duyệt"),
  PRODUCT_UPDATE_IN_CAMPAIGN("ERR_021", "Sản phẩm đang trong chiến dịch"),
  KHONG_THE_XOA_SAN_PHAM_DANG_THAM_GIA_CAMPAGIN(
      "KHONG_THE_XOA_SAN_PHAM_DANG_THAM_GIA_CAMPAGIN",
      "Không thể xóa sản phẩm đang tham gia campagin");

  private final String code;
  private final String message;

  MessageCode(String code, String message) {
    this.code = code;
    this.message = message;
  }

  /** Phương thức get code cung cấp thông tin hoặc thao tác liên quan đến trạng thái nghiệp vụ. */
  public String getCode() {
    return code;
  }

  /**
   * Phương thức get message cung cấp thông tin hoặc thao tác liên quan đến trạng thái nghiệp vụ.
   */
  public String getMessage() {
    return message;
  }
}
