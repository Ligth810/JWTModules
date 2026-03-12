package com.example.common.upload;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UploadProgressHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从URI路径中提取uploadId
        String uri = session.getUri().getPath();
        String uploadId = extractUploadIdFromUri(uri);
        
        if (uploadId != null) {
            sessions.put(uploadId, session);
            System.out.println("WebSocket连接建立，Upload-ID: " + uploadId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 清理会话
        sessions.values().remove(session);
        System.out.println("WebSocket连接关闭");
    }

    public static void sendProgress(String uploadId, int percent) {
        WebSocketSession session = sessions.get(uploadId);
        if (session != null && session.isOpen()) {
            try {
                String message = "{\"uploadId\":\"" + uploadId + "\",\"progress\":" + percent + "}";
                session.sendMessage(new TextMessage(message));
                System.out.println("上传进度: " + uploadId + " -> " + percent + "%");
            } catch (IOException e) {
                System.err.println("上传进度获取失败: " + e.getMessage());
                sessions.remove(uploadId);
            }
        }
    }

    private String extractUploadIdFromUri(String uri) {
        // 从 /ws/progress/{uploadId} 中提取uploadId
        String[] parts = uri.split("/");
        if (parts.length >= 4) {
            return parts[3];
        }
        return null;
    }
}