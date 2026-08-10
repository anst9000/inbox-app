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

@Controller
public class InboxController {

  @Autowired
  private FolderRepository folderRepository;

  @GetMapping(value = "/")
  public String homePage(
      @AuthenticationPrincipal OAuth2User principal,
      Model model) {
    System.out.println("--> In InboxController");

    if (principal == null || !StringUtils.hasText(principal.getAttribute("name"))) {
      System.out.println("--> In InboxController NOT logged in");
      return "index";
    }

    String gitHubId = principal.getAttribute("login");
    System.out.println("--> In InboxController logged in");
    System.out.println("--> GitHub-user: " + gitHubId);
    List<Folder> userFolders = folderRepository.findAllById(gitHubId);
    model.addAttribute("userFolders", userFolders);

    return "inbox-page";
  }
}
