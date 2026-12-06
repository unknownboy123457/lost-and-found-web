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

    public static String stringMapToJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder("{");
        int count = 0;
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (count++ > 0) sb.append(",");
            sb.append("\"").append(escape(e.getKey())).append("\":\"").append(escape(e.getValue())).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    public static String deliveryToJson(DeliverySchedule d) {
        return "{\"id\":" + d.getId() + ",\"claim_id\":" + d.getClaimId() + ",\"item_id\":" + d.getItemId()
                + ",\"user_id\":" + d.getUserId() + ",\"scheduled_date\":\"" + escape(d.getScheduledDate())
                + "\",\"time_slot\":\"" + escape(d.getTimeSlot()) + "\",\"venue\":\"" + escape(d.getVenue())
                + "\",\"status\":\"" + escape(d.getStatus()) + "\",\"notes\":\"" + escape(d.getNotes())
                + "\",\"created_at\":\"" + escape(d.getCreatedAt()) + "\"}";
    }

    public static String notificationToJson(Notification n) {
        return "{\"id\":" + n.getId() + ",\"user_id\":" + n.getUserId() + ",\"title\":\"" + escape(n.getTitle())
                + "\",\"message\":\"" + escape(n.getMessage()) + "\",\"type\":\"" + escape(n.getType())
                + "\",\"is_read\":" + n.isRead() + ",\"created_at\":\"" + escape(n.getCreatedAt()) + "\"}";
    }

    public static String auditLogToJson(AuditLog a) {
        return "{\"id\":" + a.getId() + ",\"admin_id\":" + a.getAdminId() + ",\"action\":\"" + escape(a.getAction())
                + "\",\"target_type\":\"" + escape(a.getTargetType()) + "\",\"target_id\":" + a.getTargetId()
                + ",\"details\":\"" + escape(a.getDetails()) + "\",\"created_at\":\"" + escape(a.getCreatedAt()) + "\"}";
    }

    public static String cmsSectionToJson(CmsSection s) {
        return "{\"id\":" + s.getId() + ",\"section_key\":\"" + escape(s.getSectionKey())
                + "\",\"title\":\"" + escape(s.getTitle()) + "\",\"subtitle\":\"" + escape(s.getSubtitle())
                + "\",\"content\":\"" + escape(s.getContent()) + "\",\"image_path\":\"" + escape(s.getImagePath())
                + "\",\"extra_data\":\"" + escape(s.getExtraData()) + "\",\"is_active\":" + s.getIsActive()
                + ",\"display_order\":" + s.getDisplayOrder() + "}";
    }

    public static String cmsPartnerToJson(CmsPartner p) {
        return "{\"id\":" + p.getId() + ",\"name\":\"" + escape(p.getName())
                + "\",\"logo_path\":\"" + escape(p.getLogoPath()) + "\",\"website_url\":\"" + escape(p.getWebsiteUrl())
                + "\",\"display_order\":" + p.getDisplayOrder() + ",\"is_active\":" + p.getIsActive() + "}";
    }

    public static String cmsTestimonialToJson(CmsTestimonial t) {
        return "{\"id\":" + t.getId() + ",\"author_name\":\"" + escape(t.getAuthorName())
                + "\",\"author_role\":\"" + escape(t.getAuthorRole()) + "\",\"avatar_path\":\"" + escape(t.getAvatarPath())
                + "\",\"rating\":" + t.getRating() + ",\"headline\":\"" + escape(t.getHeadline())
                + "\",\"review_text\":\"" + escape(t.getReviewText()) + "\",\"display_order\":" + t.getDisplayOrder()
                + ",\"is_active\":" + t.getIsActive() + "}";
    }

    public static String cmsFaqToJson(CmsFaq f) {
        return "{\"id\":" + f.getId() + ",\"question\":\"" + escape(f.getQuestion())
                + "\",\"answer\":\"" + escape(f.getAnswer()) + "\",\"category\":\"" + escape(f.getCategory())
                + "\",\"display_order\":" + f.getDisplayOrder() + ",\"is_active\":" + f.getIsActive() + "}";
    }

    public static String cmsRevisionToJson(CmsRevision r) {
        return "{\"id\":" + r.getId() + ",\"revision_name\":\"" + escape(r.getRevisionName())
                + "\",\"snapshot_data\":\"" + escape(r.getSnapshotData()) + "\",\"created_by\":" + r.getCreatedBy()
                + ",\"created_at\":\"" + escape(r.getCreatedAt()) + "\"}";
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
