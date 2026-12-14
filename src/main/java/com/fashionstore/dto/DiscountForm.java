package com.fashionstore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountForm {
    private Integer discountId;

    @NotBlank(message = "Tên giảm giá không được để trống")
    @Size(max = 100, message = "Tên giảm giá tối đa 100 ký tự")
    private String discountName;

    @NotBlank(message = "Vui lòng chọn loại giảm giá")
    private String discountType;

    @NotNull(message = "Vui lòng nhập giá trị giảm")
    @DecimalMin(value = "0.01", message = "Giá trị giảm phải lớn hơn 0")
    @Digits(integer = 16, fraction = 2, message = "Giá trị giảm không hợp lệ")
    private BigDecimal discountValue;

    @DecimalMin(value = "0.01", message = "Mức giảm tối đa phải lớn hơn 0")
    @Digits(integer = 16, fraction = 2, message = "Mức giảm tối đa không hợp lệ")
    private BigDecimal maxDiscountAmount;

    @NotNull(message = "Vui lòng chọn thời điểm bắt đầu")
    private LocalDateTime startDate;

    @NotNull(message = "Vui lòng chọn thời điểm kết thúc")
    private LocalDateTime endDate;

    private String status = "ACTIVE";
}
