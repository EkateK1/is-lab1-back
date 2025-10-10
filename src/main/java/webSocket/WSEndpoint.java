package webSocket;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;

@ServerEndpoint("/ws")
public class WSEndpoint {
    @OnOpen
    public void onOpen(Session session) {
        System.out.println("WS open: " + session.getId());
    }

    @OnMessage
    public void onMessage(String msg, Session session) throws Exception {
        // эхо всем подключённым
        for (Session s : session.getOpenSessions()) {
            if (s.isOpen()) s.getBasicRemote().sendText(msg);
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        System.out.println("WS close: " + session.getId() + " -> " + reason);
    }

    @OnError
    public void onError(Session session, Throwable t) {
        t.printStackTrace();
    }
}
