package com.lfis.server;

import com.lfis.service.*;
import com.lfis.storage.DataStorage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Core Java HTTP Server using ServerSocket and Multithreading.
 */
public class JavaWebServer {
    private final int port;
    private final String webRoot;
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;
    private final AdminService adminService;
    private final OtpService otpService;
    private final DeliveryService deliveryService;
    private final NotificationService notificationService;
    private final SystemInfoService systemInfoService;
    private final AuditLogService auditLogService;
    private final CmsService cmsService;

    public JavaWebServer(int port, String webRoot, DataStorage storage) {
        this.port = port;
        this.webRoot = webRoot;
        this.authService = new AuthService(storage);
        this.itemService = new ItemService(storage);
        this.claimService = new ClaimService(storage, this.itemService);
        this.adminService = new AdminService(storage);
        this.otpService = new OtpService(storage);
        this.deliveryService = new DeliveryService(storage);
        this.notificationService = new NotificationService(storage);
        this.systemInfoService = new SystemInfoService(storage);
        this.auditLogService = new AuditLogService(storage);
        this.cmsService = new CmsService(storage);
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("LFIS Core Java Server running at http://localhost:" + port + "/");
        while (true) {
            Socket client = serverSocket.accept();
            ClientHandler handler = new ClientHandler(client, webRoot, authService, itemService, claimService,
                    adminService, otpService, deliveryService, notificationService, systemInfoService, auditLogService, cmsService);
            handler.start();
        }
    }
}
