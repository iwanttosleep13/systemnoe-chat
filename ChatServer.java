import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    static final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(5001)) {
            System.out.println("чат запущен на порту 5001");
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> talk(socket)).start();
            }
        }
    }

    static void talk(Socket socket) {
        PrintWriter writer = null;
        try (socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            writer = new PrintWriter(socket.getOutputStream(), true);
            clients.add(writer);
            String message;
            while ((message = reader.readLine()) != null) {
                // отправляем сообщение всем подключённым клиентам
                for (PrintWriter client : clients) client.println(message);
            }
        } catch (IOException e) {
            System.out.println("клиент отключился");
        } finally {
            if (writer != null) clients.remove(writer);
        }
    }
}
