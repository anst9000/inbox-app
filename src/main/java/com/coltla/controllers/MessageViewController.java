package com.coltla.controllers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.FolderService;
import com.coltla.folders.UnreadMessagesStatsRepository;
import com.coltla.message.Message;
import com.coltla.message.MessageRepository;
import com.coltla.messagelist.MessageListItem;
import com.coltla.messagelist.MessageListItemKey;
import com.coltla.messagelist.MessageListItemRepository;

@Controller
public class MessageViewController {

  private final MessageListItemRepository messageListItemRepository;

  @Autowired
  private FolderRepository folderRepository;

  @Autowired
  private FolderService folderService;

  @Autowired
  private MessageRepository messageRepository;

  @Autowired
  private UnreadMessagesStatsRepository unreadMessagesStatsRepository;

  MessageViewController(MessageListItemRepository messageListItemRepository) {
    this.messageListItemRepository = messageListItemRepository;
  }

  @GetMapping(value = "/messages/{id}")
  public String emailView(
      @RequestParam String folder,
      @PathVariable UUID id,
      @AuthenticationPrincipal OAuth2User principal,
      Model model) {

    if (principal == null || !StringUtils.hasText(principal.getAttribute("name"))) {
      return "index";
    }

    String userName = principal.getAttribute("name");
    model.addAttribute("userName", userName);

    // Fetch folders
    String gitHubId = principal.getAttribute("login");
    List<Folder> defaultFolders = folderService.getDefaultFolders(gitHubId);
    model.addAttribute("defaultFolders", defaultFolders);

    List<Folder> userFolders = folderRepository.findAllById(gitHubId);
    model.addAttribute("userFolders", userFolders);

    Optional<Message> optionalMessage = messageRepository.findById(id);
    if (!optionalMessage.isPresent()) {
      return "inbox-page";
    }

    Message message = optionalMessage.get();
    String toAddresses = String.join(", ", message.getTo());

    // Check if user is allowed to see the email
    if (!gitHubId.equals(message.getFrom()) && !message.getTo().contains(gitHubId)) {
      return "redirect:/";
    }

    model.addAttribute("message", message);
    model.addAttribute("toAddresses", toAddresses);

    MessageListItemKey key = new MessageListItemKey();
    key.setId(gitHubId);
    key.setLabel(folder);
    key.setTimeUuid(message.getId());

    Optional<MessageListItem> optionalMessageListItem = messageListItemRepository.findById(key);
    if (optionalMessageListItem.isPresent()) {
      MessageListItem messageListItem = optionalMessageListItem.get();

      if (messageListItem.isUnread()) {
        messageListItem.setUnread(false);
        messageListItemRepository.save(messageListItem);

        unreadMessagesStatsRepository.decrementUnreadCount(gitHubId, folder);
      }
    }

    model.addAttribute("unreadMessages", folderService.mapCountToLabels(gitHubId));

    return "message-page";
  }
}
