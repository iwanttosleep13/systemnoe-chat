import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.print("имя: ");
        String name = sc.nextLine();

        try (Socket socket = new Socket("localhost", 5001);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // отдельный поток читает сообщения с сервера
            Thread reader = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) System.out.println(message);
                } catch (IOException e) {
                    System.out.println("соединение закрыто");
                }
            });
            reader.setDaemon(true);
            reader.start();
            System.out.println("пиши сообщение, exit — выход");
            while (sc.hasNextLine()) {
                String message = sc.nextLine();
                if (message.equals("exit")) break;
                out.println(name + ": " + message);
            }
        }
    }
}
