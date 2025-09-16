package org.example;

import org.example.net.ServerApp;

public final class ServerMain {
    public static void main(String[] args) throws Exception {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : 5555;

        ServerApp server = new ServerApp();
        server.startTcpConnect(port);
        System.out.println("Server started on port " + port);
    }
}