package br.com.lessa.sprout;

import org.springaicommunity.agent.tools.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

@SpringBootApplication
public class SproutApplication {

	public static void main(String[] args) {
		SpringApplication.run(SproutApplication.class, args);
	}

	@Bean
	CommandLineRunner demo(ChatClient.Builder builder) {

		return args -> {
			ChatClient chatClient = builder
					.defaultSystem("""
							You are helpful coding assistant. You have access to tools for reading files, searching code, running shell commands,
							and editing files. Use them to help the user with their codebase
							
							Current directory: %s
							""".formatted(System.getProperty("user.dir")) //cwd
					)
					.defaultToolCallbacks(
							SkillsTool.builder().addSkillsDirectories(List.of("./claude/skills"))
							.build()
					)
					.defaultTools(
							FileSystemTools.builder().build(),
							GrepTool.builder().build(),
							GlobTool.builder().build(),
							ShellTools.builder().build()
					)
					.defaultAdvisors(
							ToolCallAdvisor.builder().conversationHistoryEnabled(false).build(),
							MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().maxMessages(50).build()).build()
					)
					.build();

			var scanner = new Scanner(System.in);
			System.out.println("\uD83E\uDD16 Sprout Coding Agent at your service. Ask me anything about your codebase!");

			while(true) {
				System.out.print("\n>");
				String input = scanner.nextLine();
				if("exit".equalsIgnoreCase(input.trim())) break;

				try {
					String response = chatClient.prompt(input)
							.toolContext(Map.of("workingDir", System.getProperty("user.dir")))
							.call()
							.content();
					System.out.println("\n" + response);
				} catch (Exception e) {
					System.err.println("\nError: " + e.getMessage());
				}
			}
		};
	}
}
