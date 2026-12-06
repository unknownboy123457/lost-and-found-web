package com.lfis.server;

import com.lfis.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Core Java JSON serializer and parser using StringBuilder and Maps.
 */
public class JsonHelper {
    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String userToJson(User u) {
        if (u == null) return "null";
        return "{"
                + "\"id\":" + u.getId() + ","
                + "\"firstname\":\"" + escape(u.getFirstname()) + "\","
                + "\"lastname\":\"" + escape(u.getLastname()) + "\","
                + "\"username\":\"" + escape(u.getUsername()) + "\","
                + "\"mobile\":\"" + escape(u.getMobile()) + "\","
                + "\"type\":" + u.getType() + ","
                + "\"avatar\":\"" + escape(u.getAvatar()) + "\","
                + "\"fullname\":\"" + escape(u.getFullName()) + "\""
                + "}";
    }

    public static String categoryToJson(Category c) {
        return "{"
                + "\"id\":" + c.getId() + ","
                + "\"name\":\"" + escape(c.getName()) + "\","
                + "\"description\":\"" + escape(c.getDescription()) + "\","
                + "\"status\":" + c.getStatus()
                + "}";
    }

    public static String itemToJson(Item i) {
        return "{"
                + "\"id\":" + i.getId() + ","
                + "\"itemType\":\"" + escape(i.getItemType()) + "\","
                + "\"category_id\":" + i.getCategoryId() + ","
                + "\"fullname\":\"" + escape(i.getFullname()) + "\","
                + "\"title\":\"" + escape(i.getTitle()) + "\","
                + "\"description\":\"" + escape(i.getDescription()) + "\","
                + "\"contact\":\"" + escape(i.getContact()) + "\","
                + "\"location\":\"" + escape(i.getLocation()) + "\","
                + "\"image_path\":\"" + escape(i.getImagePath()) + "\","
                + "\"status\":" + i.getStatus() + ","
                + "\"created_at\":\"" + escape(i.getCreatedAt()) + "\""
                + "}";
    }

    public static String claimToJson(Claim c) {
        return "{"
                + "\"id\":" + c.getId() + ","
                + "\"item_id\":" + c.getItemId() + ","
                + "\"claimant_id\":" + c.getClaimantId() + ","
                + "\"claimant_name\":\"" + escape(c.getClaimantName()) + "\","
                + "\"claimant_mobile\":\"" + escape(c.getClaimantMobile()) + "\","
                + "\"proof_description\":\"" + escape(c.getProofDescription()) + "\","
                + "\"status\":\"" + escape(c.getStatus()) + "\","
                + "\"admin_notes\":\"" + escape(c.getAdminNotes()) + "\","
                + "\"created_at\":\"" + escape(c.getCreatedAt()) + "\""
                + "}";
    }

    public static String inquiryToJson(Inquiry inq) {
        return "{"
                + "\"id\":" + inq.getId() + ","
                + "\"fullname\":\"" + escape(inq.getFullname()) + "\","
                + "\"contact\":\"" + escape(inq.getContact()) + "\","
                + "\"email\":\"" + escape(inq.getEmail()) + "\","
                + "\"message\":\"" + escape(inq.getMessage()) + "\","
                + "\"status\":" + inq.getStatus() + ","
                + "\"created_at\":\"" + escape(inq.getCreatedAt()) + "\""
                + "}";
    }

    public static String statsToJson(Map<String, Integer> stats) {
        StringBuilder sb = new StringBuilder("{");
        int count = 0;
        for (Map.Entry<String, Integer> e : stats.entrySet()) {
            if (count++ > 0) sb.append(",");
            sb.append("\"").append(escape(e.getKey())).append("\":").append(e.getValue());
        }
        sb.append("}");
        return sb.toString();
    }

    public static String listToJson(List<String> jsonObjects) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < jsonObjects.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(jsonObjects.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Parses a flat JSON object string into a key-value Map.
     */
    public static Map<String, String> parseFlatJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        java.util.ArrayList<String> pairs = new java.util.ArrayList<>();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '"' && (i == 0 || trimmed.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (c == ',' && !inQuotes) {
                pairs.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) pairs.add(current.toString());

        for (String pair : pairs) {
            int colon = pair.indexOf(':');
            if (colon > 0) {
                String k = stripQuotes(pair.substring(0, colon).trim());
                String v = stripQuotes(pair.substring(colon + 1).trim());
                map.put(k, v);
            }
        }
        return map;
    }

    private static String stripQuotes(String s) {
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
    }
}
