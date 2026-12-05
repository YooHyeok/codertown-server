package io.codertown.web.service;

import io.codertown.support.PageInfo;
import io.codertown.web.dto.ChatMessageDto;
import io.codertown.web.dto.UserDto;
import io.codertown.web.entity.chat.ChatMessage;
import io.codertown.web.entity.chat.ChatRoom;
import io.codertown.web.entity.chat.ChatRoomUser;
import io.codertown.web.entity.user.User;
import io.codertown.web.payload.ChatMessageSaveResult;
import io.codertown.web.payload.request.ChatMessageRequest;
import io.codertown.web.repository.ChatMessageRepository;
import io.codertown.web.repository.ChatRoomRepository;
import io.codertown.web.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatMessageService {

    private final ChatRoomRepository chatRoomSRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = false)
    public ChatMessageSaveResult createChatMessage(ChatMessageRequest request) {
        ChatRoom findChatRoom = chatRoomSRepository.findById(request.getRoomId()).orElseThrow();
        User sender = (User) userRepository.findByEmail(request.getSenderId());

        /* 채팅방회원 중 상대방 (메시지 받는 사람) */
        ChatRoomUser friendChatRoomUser = findChatRoom.getChatRoomUserList()
                .stream().filter(chatRoomUser -> !chatRoomUser.getChatRoomUser().getEmail().equals(request.getSenderId()))
                .findAny().orElseThrow();

        if(!request.getIsConnectedFriend()) {
            /* 채팅방회원에서 상대방의 신규 메시지 카운트 증가 */
            friendChatRoomUser.incrementNewMsgCount();

            /* 상대방의 신규 메시지 토탈 카운트 증가 */
            User friendUser = friendChatRoomUser.getChatRoomUser();
            friendUser.incrementNewMsgTotalCount();
        }
        /* 메시지 생성 */
        ChatMessage chatMessage = ChatMessage.builder()
                .chatRoom(findChatRoom)
                .message(request.getMessage())
                .sender(sender)
                .chatSendDate(LocalDateTime.now())
                .isReaded(request.getIsConnectedFriend())
                .build();
        /* 메시지 저장 */
        ChatRoom chatRoom = findChatRoom.updateChatRoom(chatMessage);

        UserDto findSenderDto = chatRoom.getChatRoomUserList()
                .stream()
                .filter(chatRoomUser -> chatRoomUser.getChatRoomUser().getEmail().equals(request.getSenderId()))
                .map(chatRoomUser -> UserDto.userEntityToDto(chatRoomUser.getChatRoomUser())).findFirst().orElseThrow();
        return ChatMessageSaveResult.builder()
                .sender(findSenderDto)
                .message(chatMessage.getMessage())
                .chatSendDate(chatMessage.getChatSendDate())
                .receiverId(friendChatRoomUser.getChatRoomUser().getEmail())
                .isReaded(chatMessage.getIsReaded())
                .build();
    }

    /**
     * 채팅 메시지 목록 조회 <br/>
     * 최신 메시지부터 페이징 조회 후, 화면 출력 순서(오래된 메시지 → 최신 메시지)로 뒤집어 반환한다.
     * @param roomId
     * @param page
     * @param size
     * @return
     */
    public List<ChatMessageDto> findChatMessageList(String roomId, Integer page, Integer size) {

        ChatRoom chatRoom = chatRoomSRepository.findById(roomId).orElseThrow();
        page = page == null ? 1 : page;
        PageInfo pageInfo = PageInfo.builder().build().createPageRequest(page, size, "chatSendDate", "DESC");
        Page<ChatMessage> chatMessagePage = chatMessageRepository.findByChatRoom(chatRoom, pageInfo.getPageRequest());
        List<ChatMessageDto> chatMessageDtoList = chatMessagePage.getContent().stream().map(chatMessage ->
                ChatMessageDto.builder()
                        .sender(UserDto.userEntityToDto(chatMessage.getSender()))
                        .message(chatMessage.getMessage())
                        .chatSendDate(chatMessage.getChatSendDate())
                        .isReaded(chatMessage.getIsReaded())
                        .build())
                .collect(Collectors.toList());
        Collections.reverse(chatMessageDtoList); // 최신순 → 오래된순

        return chatMessageDtoList;
    }

}
