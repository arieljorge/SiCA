package com.github.arieljorge.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerApplication {

    private static final int PORT = 1234;
    private static final String FILES_DIR = "shared";

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)){
            File dir = new File(FILES_DIR);
            if (!dir.exists()) dir.mkdir();

            System.out.println("Server listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Accepted connection from " + clientSocket.getInetAddress());
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try (
                DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        ) {
            while (true) {
                String command = in.readUTF();

                if (command.equalsIgnoreCase("UPLOAD")) {
                    receiveFile(in);
                    out.writeUTF("Arquivo recebido com sucesso!");
                } else if (command.equalsIgnoreCase("LIST")) {
                    sendFileList(out);
                } else if (command.equalsIgnoreCase("DOWNLOAD")) {
                    String filename = in.readUTF();
                    sendFile(filename, out);
                } else if (command.equalsIgnoreCase("EXIT")) {
                    System.out.println("Cliente desconectado.");
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Conexão encerrada com o cliente.");
        }
    }

    private static void receiveFile(DataInputStream in) throws IOException {
        String filename = in.readUTF();
        long fileSize = in.readLong();

        FileOutputStream fos = new FileOutputStream(FILES_DIR + "/" + filename);
        byte[] buffer = new byte[4096];
        int bytesRead;
        long totalRead = 0;

        while (totalRead < fileSize && (bytesRead = in.read(buffer)) > 0) {
            fos.write(buffer, 0, bytesRead);
            totalRead += bytesRead;
        }

        fos.close();
        System.out.println("Arquivo " + filename + " recebido.");
    }

    private static void sendFileList(DataOutputStream out) throws IOException {
        File dir = new File(FILES_DIR);
        String[] files = dir.list();
        if (files == null || files.length == 0) {
            out.writeInt(0);
        } else {
            out.writeInt(files.length);
            for (String f : files) {
                out.writeUTF(f);
            }
        }
    }

    private static void sendFile(String filename, DataOutputStream out) throws IOException {
        File file = new File(FILES_DIR + "/" + filename);
        if (!file.exists()) {
            out.writeLong(-1);
            return;
        }

        FileInputStream fis = new FileInputStream(file);
        out.writeLong(file.length());

        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) > 0) {
            out.write(buffer, 0, bytesRead);
        }

        fis.close();
        System.out.println("Arquivo " + filename + " enviado ao cliente.");
    }
}
