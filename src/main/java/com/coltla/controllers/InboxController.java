package com.coltla.controllers;

import java.util.List;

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

@Controller
public class InboxController {

  @Autowired
  private FolderRepository folderRepository;

  @Autowired
  private FolderService folderService;

  @GetMapping(value = "/")
  public String homePage(
      @AuthenticationPrincipal OAuth2User principal,
      Model model) {

    if (principal == null || !StringUtils.hasText(principal.getAttribute("name"))) {
      return "index";
    }

    String gitHubId = principal.getAttribute("login");
    List<Folder> defaultFolders = folderService.getDefaultFolders(gitHubId);
    model.addAttribute("defaultFolders", defaultFolders);

    List<Folder> userFolders = folderRepository.findAllById(gitHubId);
    model.addAttribute("userFolders", userFolders);

    return "inbox-page";
  }
}
