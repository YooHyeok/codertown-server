package io.codertown.web.controller;

import io.codertown.web.dto.ChatMessageDto;
import io.codertown.web.payload.ChatMessageSaveResult;
import io.codertown.web.payload.request.ChatMessageRequest;
import io.codertown.web.payload.request.ProjectJoinRequest;
import io.codertown.web.service.ChatMessageService;
import io.codertown.web.service.ChatRoomService;
import io.codertown.web.service.RecruitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class ChatMessageController {

    private final static String CHAT_EXCHANGE_URL = "/sub/room.";
    private final static String IS_CONFIRM_ROOM_URL = "/confirm/room.";
    private final static String IS_CONFIRM_USER_URL = "/user.";
    private final static String NEW_MESSAGE_TOTAL_COUNT_URL = "/new-message-total-count.";
    private final static String CHAT_ROOM_LIST_SEARCH_URL = "/chat-room-list-search.";


    private final SimpMessagingTemplate simpMessagingTemplate; //원하는 시점에 클라이언트 측에 메시지 전송을 할 수 있다.
    private final ChatMessageService chatMessageService;
    private final RecruitService recruitService;
    private final ChatRoomService chatRoomService;


    /* 요청 수락 Web Socket API */
    @MessageMapping("/chat.confirm")
    public void sendIsConfirm(ProjectJoinRequest request){
        String url = IS_CONFIRM_ROOM_URL + request.getChatRoomNo() + IS_CONFIRM_USER_URL + request.getRequesterEmail();
        recruitService.projectJoinConfirm(request);
        simpMessagingTemplate.convertAndSend(url, true); // 채팅방1번으로 연결 완료 data전송
    }

    /**
     * 채팅 메시지 전송 WebSocket API <br/>
     * 메시지 저장 후 채팅방에 메시지를 보내고, <br/>
     * 받는 사람에게 신규 메시지 토탈 카운트와 채팅방 목록 재조회 신호를 보낸다.
     * @param request
     */
    @MessageMapping("/chat.message")
    public void send(ChatMessageRequest request) {
        /* 메시지 저장 및 상대방 신규 메시지 카운트 증가 */
        ChatMessageSaveResult result = chatMessageService.createChatMessage(request);
        /* 저장한 메시지 반환 */
        simpMessagingTemplate.convertAndSend(CHAT_EXCHANGE_URL + request.getRoomId(), result);
        /* 받는 사람의 신규 메시지 토탈 카운트 반환 (채팅 버튼 배지) */
        Long newMsgTotalCount = chatRoomService.newMsgTotalCount(result.getReceiverId());
        simpMessagingTemplate.convertAndSend(NEW_MESSAGE_TOTAL_COUNT_URL + result.getReceiverId(), newMsgTotalCount);
        /* 받는 사람의 채팅방 목록 재조회 신호 (마지막 메시지, 방별 신규 메시지 카운트) */
        simpMessagingTemplate.convertAndSend(CHAT_ROOM_LIST_SEARCH_URL + result.getReceiverId(), request.getRoomId());
    }

    /**
     * 채팅 메시지 목록 조회 API <br/>
     * 최신 메시지부터 size개씩 조회한다. (page 1 = 가장 최근 메시지)
     * @param roomNo
     * @param page
     * @param size
     * @return 오래된 메시지 → 최신 메시지 순서의 목록
     */
    @PostMapping("/chat-message-list")
    public ResponseEntity<List<ChatMessageDto>> messageList(String roomNo,
                                                            @RequestParam(required = false) Integer page,
                                                            @RequestParam(required = false, defaultValue = "20") Integer size) {
        try {
            List<ChatMessageDto> chatMessageList = chatMessageService.findChatMessageList(roomNo, page, size);
            return ResponseEntity.ok(chatMessageList);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

}
