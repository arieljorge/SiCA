package com.github.arieljorge.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClientApplication {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1234;

    public static void main(String[] args) {
        try (
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                Scanner scanner = new Scanner(System.in);
        ) {
            System.out.println("Conectado ao servidor.");

            while (true) {
                System.out.println("\nEscolha uma opção:");
                System.out.println("1 - Upload de arquivo");
                System.out.println("2 - Listar arquivos");
                System.out.println("3 - Download de arquivo");
                System.out.println("4 - Sair");

                int option = scanner.nextInt();
                scanner.nextLine();

                if (option == 1) {
                    System.out.print("Digite o caminho do arquivo: ");
                    String filePath = scanner.nextLine();
                    System.out.println(filePath);
                    sendFile(filePath, out);
                    System.out.println(in.readUTF());

                } else if (option == 2) {
                    out.writeUTF("LIST");
                    int count = in.readInt();
                    if (count == 0) {
                        System.out.println("Nenhum arquivo disponível.");
                    } else {
                        System.out.println("Arquivos no servidor:");
                        for (int i = 0; i < count; i++) {
                            System.out.println("- " + in.readUTF());
                        }
                    }

                } else if (option == 3) {
                    System.out.print("Digite o nome do arquivo para baixar: ");
                    String filename = scanner.nextLine();
                    out.writeUTF("DOWNLOAD");
                    out.writeUTF(filename);
                    receiveFile(filename, in);

                } else if (option == 4) {
                    out.writeUTF("EXIT");
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void sendFile(String filePath, DataOutputStream out) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Arquivo não encontrado.");
            return;
        }

        out.writeUTF("UPLOAD");
        out.writeUTF(file.getName());
        out.writeLong(file.length());

        FileInputStream fis = new FileInputStream(file);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) > 0) {
            out.write(buffer, 0, bytesRead);
        }

        fis.close();
        System.out.println("Arquivo enviado: " + file.getName());
    }

    private static void receiveFile(String filename, DataInputStream in) throws IOException {
        long fileSize = in.readLong();
        if (fileSize == -1) {
            System.out.println("Arquivo não existe no servidor.");
            return;
        }

        FileOutputStream fos = new FileOutputStream("baixados_" + filename);
        byte[] buffer = new byte[4096];
        int bytesRead;
        long totalRead = 0;

        while (totalRead < fileSize && (bytesRead = in.read(buffer)) > 0) {
            fos.write(buffer, 0, bytesRead);
            totalRead += bytesRead;
        }

        fos.close();
        System.out.println("Arquivo " + filename + " baixado com sucesso!");
    }
}
