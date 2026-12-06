package com.lfis.server;

import com.lfis.exception.AuthenticationException;
import com.lfis.exception.LfisException;
import com.lfis.model.*;
import com.lfis.service.*;

import java.io.*;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Multithreaded HTTP request handler extending Thread (Module 3).
 */
public class ClientHandler extends Thread {
    private final Socket socket;
    private final String webRoot;
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;
    private final AdminService adminService;

    public ClientHandler(Socket socket, String webRoot, AuthService authService,
                         ItemService itemService, ClaimService claimService, AdminService adminService) {
        this.socket = socket;
        this.webRoot = webRoot;
        this.authService = authService;
        this.itemService = itemService;
        this.claimService = claimService;
        this.adminService = adminService;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            OutputStream out = socket.getOutputStream();

            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                socket.close();
                return;
            }

            String[] parts = requestLine.split(" ");
            String method = parts.length > 0 ? parts[0] : "GET";
            String fullUrl = parts.length > 1 ? parts[1] : "/";

            int contentLength = 0;
            String authHeader = null;
            String line;
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                String lower = line.toLowerCase();
                if (lower.startsWith("content-length:")) {
                    contentLength = Integer.parseInt(line.substring(15).trim());
                } else if (lower.startsWith("authorization:")) {
                    authHeader = line.substring(14).trim();
                }
            }

            String body = "";
            if (contentLength > 0) {
                char[] buf = new char[contentLength];
                int read = 0;
                while (read < contentLength) {
                    int r = in.read(buf, read, contentLength - read);
                    if (r == -1) break;
                    read += r;
                }
                body = new String(buf, 0, read);
            }

            if ("OPTIONS".equalsIgnoreCase(method)) {
                sendJson(out, 204, "");
                socket.close();
                return;
            }

            String path = fullUrl;
            String query = "";
            int qIdx = fullUrl.indexOf('?');
            if (qIdx >= 0) {
                path = fullUrl.substring(0, qIdx);
                query = fullUrl.substring(qIdx + 1);
            }

            if (path.startsWith("/api/")) {
                handleApi(out, method, path, parseQuery(query), body, authHeader);
            } else {
                serveStaticFile(out, path);
            }
            socket.close();
        } catch (Exception e) {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void handleApi(OutputStream out, String method, String path, Map<String, String> query, String body, String authHeader) throws IOException {
        try {
            Map<String, String> data = JsonHelper.parseFlatJson(body);

            if ("/api/auth/login".equals(path) && "POST".equalsIgnoreCase(method)) {
                User u = authService.login(data.get("username"), data.get("password"));
                String token = authService.createSession(u);
                sendJson(out, 200, "{\"status\":\"success\",\"token\":\"" + token + "\",\"user\":" + JsonHelper.userToJson(u) + "}");
                return;
            }
            if ("/api/auth/register".equals(path) && "POST".equalsIgnoreCase(method)) {
                User u = authService.register(data.get("firstname"), data.get("lastname"),
                        data.get("username"), data.get("password"), data.get("mobile"));
                String token = authService.createSession(u);
                sendJson(out, 200, "{\"status\":\"success\",\"token\":\"" + token + "\",\"user\":" + JsonHelper.userToJson(u) + "}");
                return;
            }
            if ("/api/auth/logout".equals(path) && "POST".equalsIgnoreCase(method)) {
                authService.requireAuthenticatedUser(authHeader);
                String token = AuthService.extractBearerToken(authHeader);
                authService.logout(token);
                sendJson(out, 200, "{\"status\":\"success\",\"msg\":\"Logged out successfully.\"}");
                return;
            }
            if ("/api/items".equals(path) && "GET".equalsIgnoreCase(method)) {
                int cid = parseInt(query.get("cid"), 0);
                boolean onlyPub = !"false".equalsIgnoreCase(query.get("published"));
                ArrayList<Item> list = itemService.searchItems(query.get("search"), cid, query.get("location"), query.get("type"), onlyPub);
                ArrayList<String> jsonList = new ArrayList<>();
                for (Item i : list) jsonList.add(JsonHelper.itemToJson(i));
                sendJson(out, 200, "{\"status\":\"success\",\"items\":" + JsonHelper.listToJson(jsonList) + "}");
                return;
            }
            if ("/api/items".equals(path) && "POST".equalsIgnoreCase(method)) {
                Item item = itemService.reportItem(data.get("itemType"), parseInt(data.get("category_id"), 1),
                        data.get("fullname"), data.get("title"), data.get("description"),
                        data.get("contact"), data.get("location"), data.get("image_path"));
                sendJson(out, 200, "{\"status\":\"success\",\"item\":" + JsonHelper.itemToJson(item) + "}");
                return;
            }
            if ("/api/items/view".equals(path) && "GET".equalsIgnoreCase(method)) {
                Item item = itemService.getItemById(parseInt(query.get("id"), 0));
                sendJson(out, 200, "{\"status\":\"success\",\"item\":" + JsonHelper.itemToJson(item) + "}");
                return;
            }
            if ("/api/items/status".equals(path) && "POST".equalsIgnoreCase(method)) {
                Item item = itemService.updateStatus(parseInt(data.get("id"), 0), parseInt(data.get("status"), 1));
                sendJson(out, 200, "{\"status\":\"success\",\"item\":" + JsonHelper.itemToJson(item) + "}");
                return;
            }
            if ("/api/items/delete".equals(path) && "POST".equalsIgnoreCase(method)) {
                User currentUser = authService.requireAuthenticatedUser(authHeader);
                int itemId = parseInt(data.get("id"), 0);
                Item target = itemService.getItemById(itemId);
                boolean isOwner = (target.getFullname() != null && target.getFullname().equalsIgnoreCase(currentUser.getFullName()))
                        || (target.getContact() != null && currentUser.getMobile() != null && !currentUser.getMobile().isEmpty()
                        && target.getContact().equals(currentUser.getMobile()));
                if (!currentUser.isAdmin() && !isOwner) {
                    throw new AuthenticationException("You are not authorized to delete this item.");
                }
                itemService.deleteItem(itemId);
                sendJson(out, 200, "{\"status\":\"success\"}");
                return;
            }
            if ("/api/categories".equals(path) && "GET".equalsIgnoreCase(method)) {
                boolean onlyActive = "true".equalsIgnoreCase(query.get("active"));
                ArrayList<String> jsonList = new ArrayList<>();
                for (Category c : adminService.getCategories(onlyActive)) jsonList.add(JsonHelper.categoryToJson(c));
                sendJson(out, 200, "{\"status\":\"success\",\"categories\":" + JsonHelper.listToJson(jsonList) + "}");
                return;
            }
            if ("/api/categories".equals(path) && "POST".equalsIgnoreCase(method)) {
                authService.requireAdmin(authHeader);
                Category c = adminService.saveCategory(parseInt(data.get("id"), 0), data.get("name"),
                        data.get("description"), parseInt(data.get("status"), 1));
                sendJson(out, 200, "{\"status\":\"success\",\"category\":" + JsonHelper.categoryToJson(c) + "}");
                return;
            }
            if ("/api/claims".equals(path) && "GET".equalsIgnoreCase(method)) {
                ArrayList<String> jsonList = new ArrayList<>();
                for (Claim c : claimService.getAllClaims()) jsonList.add(JsonHelper.claimToJson(c));
                sendJson(out, 200, "{\"status\":\"success\",\"claims\":" + JsonHelper.listToJson(jsonList) + "}");
                return;
            }
            if ("/api/claims".equals(path) && "POST".equalsIgnoreCase(method)) {
                Claim c = claimService.submitClaim(parseInt(data.get("item_id"), 0), parseInt(data.get("claimant_id"), 0),
                        data.get("claimant_name"), data.get("claimant_mobile"), data.get("proof_description"));
                sendJson(out, 200, "{\"status\":\"success\",\"claim\":" + JsonHelper.claimToJson(c) + "}");
                return;
            }
            if ("/api/claims/status".equals(path) && "POST".equalsIgnoreCase(method)) {
                authService.requireAdmin(authHeader);
                Claim c = claimService.updateClaimStatus(parseInt(data.get("id"), 0), data.get("status"), data.get("admin_notes"));
                sendJson(out, 200, "{\"status\":\"success\",\"claim\":" + JsonHelper.claimToJson(c) + "}");
                return;
            }
            if ("/api/inquiries".equals(path) && "POST".equalsIgnoreCase(method)) {
                Inquiry inq = adminService.submitInquiry(data.get("fullname"), data.get("contact"), data.get("email"), data.get("message"));
                sendJson(out, 200, "{\"status\":\"success\",\"inquiry\":" + JsonHelper.inquiryToJson(inq) + "}");
                return;
            }
            if ("/api/admin/stats".equals(path) && "GET".equalsIgnoreCase(method)) {
                authService.requireAdmin(authHeader);
                sendJson(out, 200, "{\"status\":\"success\",\"stats\":" + JsonHelper.statsToJson(adminService.getDashboardStats()) + "}");
                return;
            }
            if ("/api/admin/users".equals(path) && "GET".equalsIgnoreCase(method)) {
                authService.requireAdmin(authHeader);
                ArrayList<String> jsonList = new ArrayList<>();
                for (User u : adminService.getAllUsers()) jsonList.add(JsonHelper.userToJson(u));
                sendJson(out, 200, "{\"status\":\"success\",\"users\":" + JsonHelper.listToJson(jsonList) + "}");
                return;
            }

            sendJson(out, 404, "{\"status\":\"failed\",\"msg\":\"API endpoint not found\"}");
        } catch (AuthenticationException authEx) {
            sendJson(out, 401, "{\"status\":\"failed\",\"msg\":\"" + JsonHelper.escape(authEx.getMessage()) + "\"}");
        } catch (LfisException ex) {
            sendJson(out, 400, "{\"status\":\"failed\",\"msg\":\"" + JsonHelper.escape(ex.getMessage()) + "\"}");
        }
    }

    private void serveStaticFile(OutputStream out, String path) throws IOException {
        if ("/".equals(path) || path.isEmpty()) path = "/index.html";
        String cleanPath = URLDecoder.decode(path, "UTF-8").replace("..", "");
        File file = new File(webRoot, cleanPath);
        if (file.isDirectory()) file = new File(file, "index.html");
        if (!file.exists() || !file.isFile()) {
            byte[] notFound = "<h1>404 Not Found</h1>".getBytes("UTF-8");
            writeResponse(out, 404, "text/html; charset=utf-8", notFound);
            return;
        }
        byte[] content = Files.readAllBytes(file.toPath());
        writeResponse(out, 200, getMimeType(file.getName()), content);
    }

    private void sendJson(OutputStream out, int code, String json) throws IOException {
        writeResponse(out, code, "application/json; charset=utf-8", json.getBytes("UTF-8"));
    }

    private void writeResponse(OutputStream out, int code, String contentType, byte[] body) throws IOException {
        String statusText = code == 200 ? "OK" : (code == 204 ? "No Content" : (code == 400 ? "Bad Request" : "Not Found"));
        String headers = "HTTP/1.1 " + code + " " + statusText + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: Content-Type, Authorization\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(headers.getBytes("UTF-8"));
        out.write(body);
        out.flush();
    }

    private String getMimeType(String name) {
        String lower = name.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".ico")) return "image/x-icon";
        if (lower.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    private Map<String, String> parseQuery(String query) throws UnsupportedEncodingException {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                map.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"),
                        URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
            }
        }
        return map;
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
