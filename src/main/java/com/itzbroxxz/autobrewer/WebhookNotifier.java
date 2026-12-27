package com.itzbroxxz.autobrewer;

import com.google.gson.JsonObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Lightweight async notifier for Discord Webhooks and Telegram Bot alerts.
 * Runs off the main game thread so FPS is never affected.
 */
public class WebhookNotifier {
	private final HttpClient http = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(6))
			.build();

	public void sendAlert(AutoBrewerConfig cfg, String title, String details) {
		if (cfg == null) return;
		String message = "**[BaseCore AI]** " + title + "\n" + details;

		if (cfg.discordWebhookUrl != null && !cfg.discordWebhookUrl.isBlank()) {
			sendDiscordAsync(cfg.discordWebhookUrl.trim(), message);
		}
		if (cfg.telegramBotToken != null && !cfg.telegramBotToken.isBlank()
				&& cfg.telegramChatId != null && !cfg.telegramChatId.isBlank()) {
			sendTelegramAsync(cfg.telegramBotToken.trim(), cfg.telegramChatId.trim(),
					"[BaseCore AI] " + title + "\n" + details);
		}
	}

	private void sendDiscordAsync(String url, String content) {
		try {
			JsonObject payload = new JsonObject();
			payload.addProperty("content", content);
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.timeout(Duration.ofSeconds(8))
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
					.build();
			http.sendAsync(req, HttpResponse.BodyHandlers.discarding());
		} catch (Exception ignored) {
		}
	}

	private void sendTelegramAsync(String token, String chatId, String text) {
		try {
			String encodedChat = URLEncoder.encode(chatId, StandardCharsets.UTF_8);
			String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);
			String url = "https://api.telegram.org/bot" + token + "/sendMessage?chat_id="
					+ encodedChat + "&text=" + encodedText;
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.timeout(Duration.ofSeconds(8))
					.GET()
					.build();
			http.sendAsync(req, HttpResponse.BodyHandlers.discarding());
		} catch (Exception ignored) {
		}
	}

	public boolean isConfigured(AutoBrewerConfig cfg) {
		if (cfg == null) return false;
		boolean hasDiscord = cfg.discordWebhookUrl != null && !cfg.discordWebhookUrl.isBlank();
		boolean hasTelegram = cfg.telegramBotToken != null && !cfg.telegramBotToken.isBlank()
				&& cfg.telegramChatId != null && !cfg.telegramChatId.isBlank();
		return hasDiscord || hasTelegram;
	}
}
