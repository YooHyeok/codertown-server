package io.codertown.web.dto;

import io.codertown.web.entity.project.PersonalStatusEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JoinedProjectResponseDto {
    private ProjectDto projectDto;
    private PartDto partDto;
    private PersonalStatusEnum personalStatus;
}
