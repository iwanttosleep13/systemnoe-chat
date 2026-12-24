import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class ChatServer {
    static ArrayList<PrintWriter> clients = new ArrayList<>();

    static synchronized void add(PrintWriter out) { clients.add(out); }
    static synchronized void remove(PrintWriter out) { clients.remove(out); }
    static synchronized void send(String message) {
        for (PrintWriter client : clients) client.println(message);
    }

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(5001);
        System.out.println("чат запущен");
        while (true) {
            Socket socket = server.accept();
            new Thread(() -> talk(socket)).start();
        }
    }

    static void talk(Socket socket) {
        PrintWriter out = null;
        try (socket) {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            add(out);
            String message;
            while ((message = in.readLine()) != null) send(message);
        } catch (IOException e) {
            System.out.println("клиент отключился");
        } finally {
            if (out != null) remove(out);
        }
    }
}
