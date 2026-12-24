import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.awt.BorderLayout;
import java.net.Socket;
import javax.swing.*;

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

class ChatClient {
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

class ClientWindow extends JFrame {
    JTextArea messages = new JTextArea();
    JTextField name = new JTextField("Гость");
    JTextField input = new JTextField();
    Socket socket;
    PrintWriter out;

    ClientWindow() {
        setTitle("чат");
        setSize(440, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        messages.setEditable(false);

        add(name, BorderLayout.NORTH);
        add(new JScrollPane(messages), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        JButton send = new JButton("отправить");
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        send.addActionListener(e -> sendMessage());
        input.addActionListener(e -> sendMessage());

        try {
            socket = new Socket("localhost", 5001);
            out = new PrintWriter(socket.getOutputStream(), true);
            new Thread(this::readMessages).start();
        } catch (IOException e) {
            messages.append("нет соединения с сервером\n");
        }
        setVisible(true);
    }

    void sendMessage() {
        if (out != null && !input.getText().isBlank()) {
            out.println(name.getText() + ": " + input.getText());
            input.setText("");
        }
    }

    void readMessages() {
        try (Socket connection = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                String message = line;
                SwingUtilities.invokeLater(() -> messages.append(message + "\n"));
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> messages.append("соединение закрыто\n"));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientWindow::new);
    }
}
