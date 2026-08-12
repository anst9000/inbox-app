package com.coltla.folders;

import java.util.List;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UnreadMessagesStatsRepository extends CassandraRepository<UnreadMessagesStats, String> {

  List<UnreadMessagesStats> findAllById(String id);

  @Query("update unread_email_stats set unreadcount = unreadcount + 1 where user_id = ?0 and label = ?1")
  public void incrementUnreadCount(String id, String label);

  @Query("update unread_email_stats set unreadcount = unreadcount - 1 where user_id = ?0 and label = ?1")
  public void decrementUnreadCount(String id, String label);
}
