package com.coltla.messagelist;

import java.util.List;

import org.springframework.data.annotation.Transient;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.CassandraType.Name;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

@Table(value = "messages_by_user_folder")
public class MessageListItem {

  @PrimaryKey
  private MessageListItemKey key;

  @CassandraType(type = Name.LIST, typeArguments = Name.TEXT)
  private List<String> to;

  @CassandraType(type = Name.TEXT)
  private String subject;

  @CassandraType(type = Name.TEXT)
  private String body;

  @CassandraType(type = Name.BOOLEAN)
  private boolean isUnread;

  @Transient
  private String timeAgo;

  public MessageListItemKey getKey() {
    return key;
  }

  public void setKey(MessageListItemKey key) {
    this.key = key;
  }

  public List<String> getTo() {
    return to;
  }

  public void setTo(List<String> to) {
    this.to = to;
  }

  public String getSubject() {
    return subject;
  }

  public void setSubject(String subject) {
    this.subject = subject;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public boolean isUnread() {
    return isUnread;
  }

  public void setUnread(boolean isUnread) {
    this.isUnread = isUnread;
  }

  public String getTimeAgo() {
    return timeAgo;
  }

  public void setTimeAgo(String agoTime) {
    this.timeAgo = agoTime;
  }
}
