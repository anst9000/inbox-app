package com.coltla.message;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

  public void sendMessage(String from, List<String> to, String subject, String body) {
    Message message = new Message();
    message.setFrom(from);
    message.setTo(to);
    message.setSubject(subject);
    message.setBody(body);
    message.setId(Uuids.timeBased());
    messageRepository.save(message);

    to.forEach(toId -> {
      createMessageListItem(to, subject, message, toId, "Inbox");
    });

    createMessageListItem(to, subject, message, from, "Sent");
  }

  private void createMessageListItem(List<String> to, String subject, Message message, String itemOwner,
      String folder) {
    MessageListItemKey key = new MessageListItemKey();
    key.setId(itemOwner);
    key.setLabel(folder);
    key.setTimeUuid(message.getId());

    MessageListItem item = new MessageListItem();
    item.setKey(key);
    item.setTo(to);
    item.setSubject(subject);
    item.setUnread(true);

    messageListItemRepository.save(item);
  }
}
