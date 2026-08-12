package com.coltla.folders;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FolderService {

  @Autowired
  private UnreadMessagesStatsRepository unreadMessagesStatsRepository;

  public List<Folder> getDefaultFolders(String userId) {
    return Arrays.asList(
        new Folder(userId, "Inbox", "blue"),
        new Folder(userId, "Sent", "green"),
        new Folder(userId, "Important", "red"));
  }

  public Map<String, Integer> mapCountToLabels(String userId) {
    List<UnreadMessagesStats> stats = unreadMessagesStatsRepository.findAllById(userId);
    return stats.stream()
        .collect(Collectors.toMap(
            stat -> stat.getLabel(),
            stat -> Integer.valueOf(stat.getUnreadCount())));
  }
}
