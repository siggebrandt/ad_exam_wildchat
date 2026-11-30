package communication;

/**
 * Subject Interface for chat communicators (Strategy pattern) that handle
 * sending and receiving messages and notify registered observers.
 *
 * @author Sigge
 */
public interface ChatCommunicator {

    void sendChatMessage(String sender, String message);

    void startListening();

    void stopListening();

    void addObserver(ChatObserver observer);

    void removeObserver(ChatObserver observer);
}
