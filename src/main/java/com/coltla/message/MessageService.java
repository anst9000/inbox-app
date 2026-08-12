package com.coltla.message;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.coltla.folders.UnreadMessagesStatsRepository;
import com.coltla.messagelist.MessageListItem;
import com.coltla.messagelist.MessageListItemKey;
import com.coltla.messagelist.MessageListItemRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;

@Service
public class MessageService {

  @Autowired
  private MessageRepository messageRepository;

  @Autowired
  private MessageListItemRepository messageListItemRepository;

  @Autowired
  private UnreadMessagesStatsRepository unreadMessagesStatsRepository;

  public void sendMessage(String from, List<String> to, String subject, String body) {
    Message message = new Message();
    message.setFrom(from);
    message.setTo(to);
    message.setSubject(subject);
    message.setBody(body);
    message.setId(Uuids.timeBased());
    messageRepository.save(message);

    to.forEach(toId -> {
      createMessageListItem(to, subject, body, message.getId(), toId, "Inbox", true);
      unreadMessagesStatsRepository.incrementUnreadCount(toId, "Inbox");
    });

    createMessageListItem(to, subject, body, message.getId(), from, "Sent", false);
  }

  private void createMessageListItem(List<String> to, String subject, String body, UUID messageId, String itemOwner,
      String folder, boolean isUnread) {
    MessageListItemKey key = new MessageListItemKey();
    key.setId(itemOwner);
    key.setLabel(folder);
    key.setTimeUuid(messageId);

    MessageListItem item = new MessageListItem();
    item.setKey(key);
    item.setTo(to);
    item.setSubject(subject);
    item.setBody(body);
    item.setUnread(isUnread);

    messageListItemRepository.save(item);
  }
}
