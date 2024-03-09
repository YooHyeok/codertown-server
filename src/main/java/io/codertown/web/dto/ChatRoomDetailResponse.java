package io.codertown.web.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
public class ChatRoomDetailResponse {
    private List<ChatMessageDto> chatMessageDtoList;
    private ProjectDto project;
    private Long cokkiriNo;
    private ProjectPartDto projectPart;
    private Boolean isConfirm;

}