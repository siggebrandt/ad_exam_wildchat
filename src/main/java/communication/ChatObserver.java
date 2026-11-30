package communication;

/**
 * Observer interface for receiving incoming chat messages and error
 * notifications from a ChatCommunicator.
 *
 * @author Sigge
 */
public interface ChatObserver {

    void onMessageReceived(String message);

    void onError(Exception e);
}
