package communication;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import io.socket.client.IO;
import io.socket.client.Socket;

/**
 * The communicator handles the network traffic between all chat clients.
 * Messages are sent and received via the WebSocket.
 *
 * @author Sigge
 */
public class WebSocketCommunicator implements ChatCommunicator {

    //the server might be sleeping if not used in a while, first call can take up to a minute to get through.
    private final String WEB_SOCKET_ADDRESS = "https://work-58y8.onrender.com/";
    private Socket IOSocket;
    private final List<ChatObserver> _observers = new ArrayList<>();

    public WebSocketCommunicator() {
    }

    /**
     * Send the chat message to all clients.
     *
     * @param sender Name of the sender.
     * @param message Text message to send.
     */
    public void sendChatMessage(String sender, String message) {

        try {
            this.IOSocket.emit("message", sender + ": " + message);
        } catch (Exception e) {
            notifyError(e);
        }
    }

    /**
     * Start to listen for messages from other clients.
     */
    @Override
    public void startListening() {
        try {
            this.listenForIncomingMessages();
        } catch (Exception e) {
            notifyError(e);
        }
    }

    @Override
    public void stopListening() {
        if (IOSocket != null) {
            IOSocket.disconnect();
            IOSocket.close();
        }
    }

    /**
     * Listen for messages from other clients.
     */
    private void listenForIncomingMessages() throws Exception {
        try {
            IOSocket = IO.socket(WEB_SOCKET_ADDRESS);

            IOSocket.on("message", (final Object... args) -> {
                notifyMessage(args[0].toString());
            });
            IOSocket.connect();

        } catch (URISyntaxException e) {
            throw e;
        }
    }

    @Override
    public void addObserver(ChatObserver observer) {
        if (observer != null && !_observers.contains(observer)) {
            _observers.add(observer);
        }
    }

    @Override
    public void removeObserver(ChatObserver observer) {
        _observers.remove(observer);
    }

    private void notifyMessage(String message) {
        for (ChatObserver observer : new ArrayList<>(_observers)) {
            observer.onMessageReceived(message);
        }
    }

    private void notifyError(Exception e) {
        for (ChatObserver observer : new ArrayList<>(_observers)) {
            observer.onError(e);
        }
    }

}
