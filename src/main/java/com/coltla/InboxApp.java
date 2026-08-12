package com.coltla;

import java.nio.file.Path;
import java.util.Arrays;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cassandra.CqlSessionBuilderCustomizer;
import org.springframework.context.annotation.Bean;

import com.coltla.config.AstraProperties;
import com.coltla.folders.Folder;
import com.coltla.folders.FolderRepository;
import com.coltla.folders.UnreadMessagesStatsRepository;
import com.coltla.message.Message;
import com.coltla.message.MessageRepository;
import com.coltla.messagelist.MessageListItem;
import com.coltla.messagelist.MessageListItemKey;
import com.coltla.messagelist.MessageListItemRepository;
import com.datastax.oss.driver.api.core.uuid.Uuids;

@SpringBootApplication
public class InboxApp {

	@Autowired
	private FolderRepository folderRepository;

	@Autowired
	private MessageListItemRepository messageListItemRepository;

	@Autowired
	private MessageRepository messageRepository;

	@Autowired
	private UnreadMessagesStatsRepository unreadMessagesStatsRepository;

	public static void main(String[] args) {
		SpringApplication.run(InboxApp.class, args);
	}

	@Bean
	public CqlSessionBuilderCustomizer sessionBuilderCustomizer(AstraProperties astraProperties) {
		Path bundle = astraProperties.getSecureConnectBundle().toPath();
		return builder -> builder.withCloudSecureConnectBundle(bundle);
	}

	@PostConstruct
	public void init() {
		folderRepository.save(new Folder("anst9000", "Personal", "yellow"));

		unreadMessagesStatsRepository.incrementUnreadCount("anst9000", "Inbox");
		unreadMessagesStatsRepository.incrementUnreadCount("anst9000", "Inbox");
		unreadMessagesStatsRepository.incrementUnreadCount("anst9000", "Inbox");
		unreadMessagesStatsRepository.incrementUnreadCount("anst9000", "Inbox");

		for (int i = 1; i < 11; i++) {
			MessageListItemKey key = new MessageListItemKey();
			key.setId("anst9000");
			key.setLabel("Inbox");
			key.setTimeUuid(Uuids.timeBased());

			MessageListItem item = new MessageListItem();
			item.setKey(key);
			item.setTo(Arrays.asList("anst9000", "qwerty", "zxcvbn"));
			item.setSubject("Subject " + i);
			item.setUnread(true);

			messageListItemRepository.save(item);

			Message message = new Message();
			message.setId(key.getTimeUuid());
			message.setTo(item.getTo());
			message.setFrom("anst9000");
			message.setSubject(item.getSubject());
			message.setBody("This is the body of message " + i);
			messageRepository.save(message);
		}
	}
}