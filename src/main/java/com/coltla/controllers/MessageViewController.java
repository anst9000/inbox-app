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

import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.FolderService;
import com.coltla.message.Message;
import com.coltla.message.MessageRepository;

@Controller
public class MessageViewController {

  @Autowired
  private FolderRepository folderRepository;

  @Autowired
  private FolderService folderService;

  @Autowired
  private MessageRepository messageRepository;

  @GetMapping(value = "/messages/{id}")
  public String emailView(
      @PathVariable UUID id,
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

    Optional<Message> optionalMessage = messageRepository.findById(id);

    if (!optionalMessage.isPresent()) {
      return "inbox-page";
    }

    Message message = optionalMessage.get();
    String toAddresses = String.join(", ", message.getTo());

    model.addAttribute("message", message);
    model.addAttribute("toAddresses", toAddresses);

    return "message-page";
  }
}
