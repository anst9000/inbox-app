package com.coltla.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:8080")
public class UserController {

  @RequestMapping("/user")
  public String user(@AuthenticationPrincipal OAuth2User principal) {
    if (principal == null) {
      return "No user authenticated";
    }

    System.out.println(principal);
    return principal.getAttribute("name");
  }
}