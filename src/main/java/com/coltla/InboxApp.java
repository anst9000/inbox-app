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
import com.coltla.message.MessageService;

@SpringBootApplication
public class InboxApp {

	@Autowired
	private FolderRepository folderRepository;

	@Autowired
	private MessageService messageService;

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
		folderRepository.save(new Folder("anst9000", "Work", "green"));
		folderRepository.save(new Folder("anst9000", "Home", "yellow"));
		folderRepository.save(new Folder("anst9000", "Personal", "blue"));

		for (int i = 1; i < 4; i++) {
			messageService.sendMessage("anst9000", Arrays.asList("anst9000", "qwerty", "zxcvbn"), "Message " + i,
					"Body asödfjasdfkl ölkqwe rlöqjwerljasdlök flaksd öfkleöjrwje rlkwej r");
		}

		messageService.sendMessage("abc", Arrays.asList("qwerty", "zxcvbn"), "Message ",
				"Body asödfjasdfkl ölkqwe rlöqjwerljasdlök flaksd öfkleöjrwje rlkwej r");
	}
}