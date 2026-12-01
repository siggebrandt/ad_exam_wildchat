# Wild Chat

A small JavaFX chat where the user can switch between UDP multicast and WebSocket (socket.io) while the app is running.

## Built With

![Java](https://img.shields.io/badge/Java-25-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-25-1B6EF3?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Socket.io](https://img.shields.io/badge/Socket.io-010E1A?style=for-the-badge&logo=socketdotio&logoColor=white)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=for-the-badge&logo=intellijidea&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white)

## About

Individual course assignment for [Architecture and Design Patterns (2IS226)](https://www.uu.se/utbildning/kurs?query=2IS226) at Uppsala University. The assignment focuses on _Principles & Design Patterns 4 (A)_: making the JavaFX prototype functional by letting the user switch chat protocol at runtime and removing the direct coupling between the view and the network code. The solution uses Strategy for the protocol switch and Observer for delivering incoming messages and errors to the view. The report also explains how the work relates to the SOLID principles.

## Run

Start the app with Maven:

```bash
mvn javafx:run
```

### On macOS

The app uses UDP multicast, which is not always enabled by default on macOS. See [Enabling multicast on macOS](https://blog.xnsio.com/2009/11/08/enabling-multicast-on-your-macos-unix/) for background. The usual fix is to add the multicast address to the wireless interface:

```bash
sudo route -nv add -net 228.28.28.28 -interface en0
```

### Test the chat

Run two instances, the app does not echo your own messages.

## Diagrams

```mermaid
classDiagram
    direction LR

    class ChatCommunicator {
        <<interface>>
        +sendChatMessage(String sender, String message)
        +startListening()
        +stopListening()
        +addObserver(ChatObserver observer)
        +removeObserver(ChatObserver observer)
    }

    class ChatObserver {
        <<interface>>
        +onMessageReceived(String message)
        +onError(Exception e)
    }

    class UDPChatCommunicator {
        -List~ChatObserver~ observers
        -notifyMessage(String message)
        -notifyError(Exception e)
    }

    class WebSocketCommunicator {
        -List~ChatObserver~ observers
        -notifyMessage(String message)
        -notifyError(Exception e)
    }

    class MainWindowController {
        -ChatCommunicator communicator
        +onMessageReceived(String message)
        +onError(Exception e)
    }

    ChatCommunicator <|.. UDPChatCommunicator : implements
    ChatCommunicator <|.. WebSocketCommunicator : implements
    UDPChatCommunicator o-- ChatObserver : holds / notifies
    WebSocketCommunicator o-- ChatObserver : holds / notifies
    MainWindowController ..|> ChatObserver : implements
    MainWindowController --> ChatCommunicator : uses via interface
```

_Figure 1: Strategy — the controller holds a `ChatCommunicator` and can swap the active implementation at runtime. Observer — each communicator holds a list of `ChatObserver`s and notifies them; the controller is the observer._

```mermaid
sequenceDiagram
    participant N as Network
    participant K as UDPChatCommunicator
    participant C as MainWindowController
    participant UI as JavaFX thread

    N->>K: DatagramPacket
    K->>C: onMessageReceived(message)
    C->>UI: Platform.runLater(...)
    UI->>UI: txtAreaChat.setText(...)
```

_Figure 2: An incoming message reaches the observer from the network thread and is passed to the JavaFX thread before the UI is updated._
