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
import org.springframework.web.bind.annotation.RequestParam;

import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.FolderService;
import com.coltla.folders.UnreadMessagesStatsRepository;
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

  @Autowired
  private UnreadMessagesStatsRepository unreadMessagesStatsRepository;

  @GetMapping(value = "/")
  public String homePage(
      @RequestParam(required = false) String folder,
      @AuthenticationPrincipal OAuth2User principal,
      Model model) {

    if (principal == null || !StringUtils.hasText(principal.getAttribute("login"))) {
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

    model.addAttribute("unreadMessages", folderService.mapCountToLabels(gitHubId));

    // Fetch messages
    if (!StringUtils.hasText(folder)) {
      folder = "Inbox";
    }

    PrettyTime prettyTime = new PrettyTime();
    List<MessageListItem> messages = messageListItemRepository.findAllByKey_IdAndKey_Label(gitHubId, folder);
    messages.stream().forEach(message -> {
      UUID timeUuid = message.getKey().getTimeUuid();
      Date messageDateTimeSince = new Date(Uuids.unixTimestamp(timeUuid));
      message.setTimeAgo(prettyTime.format(messageDateTimeSince));
    });

    model.addAttribute("messages", messages);
    model.addAttribute("folderName", folder);

    return "inbox-page";
  }
}
