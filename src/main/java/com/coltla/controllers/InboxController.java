package com.coltla.controllers;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.ocpsoft.prettytime.PrettyTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;

import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.FolderService;
import com.coltla.messagelist.MessageListItem;
import com.coltla.messagelist.MessageListItemRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;

@Controller
public class InboxController {

  @Autowired
  private FolderRepository folderRepository;

  @Autowired
  private FolderService folderService;

  @Autowired
  private MessageListItemRepository messageListItemRepository;

  @GetMapping(value = "/")
  public String homePage(
      @AuthenticationPrincipal OAuth2User principal,
      Model model) {

    if (principal == null || !StringUtils.hasText(principal.getAttribute("name"))) {
      return "index";
    }

    // Fetch folders
    String gitHubId = principal.getAttribute("login");
    List<Folder> defaultFolders = folderService.getDefaultFolders(gitHubId);
    model.addAttribute("defaultFolders", defaultFolders);

    List<Folder> userFolders = folderRepository.findAllById(gitHubId);
    model.addAttribute("userFolders", userFolders);

    PrettyTime prettyTime = new PrettyTime();

    // Fetch messages
    String folderLabel = "Inbox";
    List<MessageListItem> messages = messageListItemRepository.findAllByKey_IdAndKey_Label(gitHubId, folderLabel);
    messages.stream().forEach(message -> {
      UUID timeUuid = message.getKey().getTimeUuid();
      Date messageDateTimeSince = new Date(Uuids.unixTimestamp(timeUuid));
      message.setTimeAgo(prettyTime.format(messageDateTimeSince));
    });
    model.addAttribute("messages", messages);

    return "inbox-page";
  }
}
