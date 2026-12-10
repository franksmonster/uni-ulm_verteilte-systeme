
package uulm.in.vs.ex4;

import io.grpc.Server;

import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private final static ConcurrentHashMap<String, String> users =
            new ConcurrentHashMap<>();

    public static class ChatService extends ChatGrpc.ChatImplBase {

        @Override
        public void login(LoginRequest request,
                          StreamObserver<LoginResponse> responseObserver) {

            // Username aus der Anfrage lesen
            String username = request.getUsername();

            // Zufällige Session-ID erzeugen
            String sessionID = UUID.randomUUID().toString();

            // Benutzer nur hinzufügen, wenn er noch nicht existiert
            String existingSession = users.putIfAbsent(username, sessionID);

            LoginResponse.Builder response = LoginResponse.newBuilder();

            if (existingSession == null) {

                // Login erfolgreich
                response.setStatus(StatusCode.OK);
                response.setSessionID(sessionID);

            } else {

                // Username bereits vergeben
                response.setStatus(StatusCode.FAILED);
            }

            // Antwort zurücksenden
            responseObserver.onNext(response.build());
            responseObserver.onCompleted();
        }

        @Override
        public void logout(LogoutRequest request,
                           StreamObserver<LogoutResponse> responseObserver) {

            // Username und Session-ID auslesen
            String username = request.getUsername();
            String sessionID = request.getSessionID();

            LogoutResponse.Builder response = LogoutResponse.newBuilder();

            // Benutzer nur bei korrekter Session-ID entfernen
            boolean removed = users.remove(username, sessionID);

            if (removed) {

                // Logout erfolgreich
                response.setStatus(StatusCode.OK);

            } else {

                // Username oder Session-ID falsch
                response.setStatus(StatusCode.FAILED);
            }

            // Antwort zurücksenden
            responseObserver.onNext(response.build());
            responseObserver.onCompleted();
        }
    }

    public static void main(String[] args) {
        try {

            // Create and start the server
            Server server = ServerBuilder.forPort(5555)
                    .addService(new ChatService())
                    .build()
                    .start();

            // Add a hook to shut the server down if the program is terminated
            Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));

            // Wait for the server to terminate
            server.awaitTermination();

        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
