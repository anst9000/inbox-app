package com.coltla.controllers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.FolderService;
import com.coltla.message.MessageService;

@Controller
public class ComposeController {

  @Autowired
  private FolderRepository folderRepository;

  @Autowired
  private FolderService folderService;

  @Autowired
  private MessageService messageService;

  @GetMapping(value = "/compose")
  public String getComposePage(
      @RequestParam(required = false) String to,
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

    model.addAttribute("unreadMessages", folderService.mapCountToLabels(gitHubId));

    List<String> uniqueToIds = getUniqueToIds(to);
    model.addAttribute("toIds", String.join(", ", uniqueToIds));

    return "compose-page";
  }

  @PostMapping("/sendMessage")
  public ModelAndView sendMessage(
      @RequestBody MultiValueMap<String, String> formData,
      @AuthenticationPrincipal OAuth2User principal) {
    if (principal == null || !StringUtils.hasText(principal.getAttribute("name"))) {
      return new ModelAndView("redirect:/");
    }
    String from = principal.getAttribute("login");
    List<String> toIds = getUniqueToIds(formData.getFirst("messageTo"));
    String subject = formData.getFirst("messageSubject");
    String body = formData.getFirst("messageBody");

    messageService.sendMessage(from, toIds, subject, body);

    return new ModelAndView("redirect:/");
  }

  private List<String> getUniqueToIds(String to) {
    if (!StringUtils.hasText(to)) {
      return new ArrayList<String>();
    }

    String[] splitIds = to.split(",");
    List<String> uniqueToIds = Arrays.asList(splitIds)
        .stream()
        .map(id -> StringUtils.trimWhitespace(id))
        .filter(id -> StringUtils.hasText(id))
        .distinct()
        .collect(Collectors.toList());
    return uniqueToIds;
  }
}
