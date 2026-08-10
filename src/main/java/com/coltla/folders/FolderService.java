package com.coltla.folders;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class FolderService {

  public List<Folder> getDefaultFolders(String userId) {
    return Arrays.asList(
        new Folder(userId, "Inbox", "blue"),
        new Folder(userId, "Sent", "green"),
        new Folder(userId, "Important", "red"));
  }
}
