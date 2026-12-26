package com.carwash.api.dto.request.closeddate;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ClosedDateRequest {
    @jakarta.validation.constraints.FutureOrPresent
    @NotNull(message = "Tarih boş olamaz")
    private LocalDate closedDate;

    @jakarta.validation.constraints.NotBlank(message = "Sebep boş olamaz")
    private String reason;
}
