package io.codertown.web.dto;

import io.codertown.support.PageInfo;
import lombok.*;

import java.util.List;

@Data
@Builder
public class CoggleListDto {
    private PageInfo pageInfo;
    private List<CoggleDto> coggleList;

    private Long articleCount;
}
