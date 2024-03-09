package io.codertown.web.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PartDto {
    private Long partNo;
    private String partNmae;
}
