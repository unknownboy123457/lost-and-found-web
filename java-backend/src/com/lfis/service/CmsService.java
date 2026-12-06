package com.lfis.service;

import com.lfis.exception.ValidationException;
import com.lfis.model.*;
import com.lfis.storage.DataStorage;

import java.util.ArrayList;

/**
 * Handles CMS sections, partners, testimonials, FAQs, and revisions.
 */
public class CmsService {
    private final DataStorage storage;

    public CmsService(DataStorage storage) {
        this.storage = storage;
    }

    public ArrayList<CmsSection> getSections(boolean includeInactive) {
        ArrayList<CmsSection> out = new ArrayList<>();
        for (CmsSection s : storage.getCmsSections()) {
            if (includeInactive || s.getIsActive() == 1) out.add(s);
        }
        return out;
    }

    public CmsSection saveSection(int id, String key, String title, String subtitle, String content,
                                  String imagePath, String extraData, int isActive, int displayOrder) throws ValidationException {
        if (key == null || key.trim().isEmpty()) {
            throw new ValidationException("section_key is required.");
        }
        CmsSection s = new CmsSection();
        s.setId(id);
        s.setSectionKey(key.trim());
        s.setTitle(title != null ? title : "");
        s.setSubtitle(subtitle != null ? subtitle : "");
        s.setContent(content != null ? content : "");
        s.setImagePath(imagePath != null ? imagePath : "");
        s.setExtraData(extraData != null ? extraData : "");
        s.setIsActive(isActive);
        s.setDisplayOrder(displayOrder);
        return storage.saveCmsSection(s);
    }

    public ArrayList<CmsPartner> getPartners(boolean includeInactive) {
        ArrayList<CmsPartner> out = new ArrayList<>();
        for (CmsPartner p : storage.getCmsPartners()) {
            if (includeInactive || p.getIsActive() == 1) out.add(p);
        }
        return out;
    }

    public CmsPartner savePartner(int id, String name, String logoPath, String websiteUrl, int order, int isActive) throws ValidationException {
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Partner name is required.");
        CmsPartner p = new CmsPartner();
        p.setId(id);
        p.setName(name.trim());
        p.setLogoPath(logoPath != null ? logoPath : "");
        p.setWebsiteUrl(websiteUrl != null ? websiteUrl : "");
        p.setDisplayOrder(order);
        p.setIsActive(isActive);
        return storage.saveCmsPartner(p);
    }

    public ArrayList<CmsTestimonial> getTestimonials(boolean includeInactive) {
        ArrayList<CmsTestimonial> out = new ArrayList<>();
        for (CmsTestimonial t : storage.getCmsTestimonials()) {
            if (includeInactive || t.getIsActive() == 1) out.add(t);
        }
        return out;
    }

    public CmsTestimonial saveTestimonial(int id, String authorName, String authorRole, String avatarPath,
                                          int rating, String headline, String reviewText, int order, int isActive) throws ValidationException {
        if (authorName == null || authorName.trim().isEmpty()) throw new ValidationException("Author name is required.");
        CmsTestimonial t = new CmsTestimonial();
        t.setId(id);
        t.setAuthorName(authorName.trim());
        t.setAuthorRole(authorRole != null ? authorRole : "");
        t.setAvatarPath(avatarPath != null ? avatarPath : "");
        t.setRating(rating > 0 ? rating : 5);
        t.setHeadline(headline != null ? headline : "");
        t.setReviewText(reviewText != null ? reviewText : "");
        t.setDisplayOrder(order);
        t.setIsActive(isActive);
        return storage.saveCmsTestimonial(t);
    }

    public ArrayList<CmsFaq> getFaqs(boolean includeInactive) {
        ArrayList<CmsFaq> out = new ArrayList<>();
        for (CmsFaq f : storage.getCmsFaqs()) {
            if (includeInactive || f.getIsActive() == 1) out.add(f);
        }
        return out;
    }

    public CmsFaq saveFaq(int id, String question, String answer, String category, int order, int isActive) throws ValidationException {
        if (question == null || question.trim().isEmpty()) throw new ValidationException("FAQ question is required.");
        CmsFaq f = new CmsFaq();
        f.setId(id);
        f.setQuestion(question.trim());
        f.setAnswer(answer != null ? answer : "");
        f.setCategory(category != null ? category : "General");
        f.setDisplayOrder(order);
        f.setIsActive(isActive);
        return storage.saveCmsFaq(f);
    }

    public ArrayList<CmsRevision> getRevisions() {
        return storage.getCmsRevisions();
    }

    public CmsRevision saveRevision(String name, String snapshotData, int createdBy) throws ValidationException {
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Revision name is required.");
        CmsRevision r = new CmsRevision();
        r.setRevisionName(name.trim());
        r.setSnapshotData(snapshotData != null ? snapshotData : "{}");
        r.setCreatedBy(createdBy);
        return storage.saveCmsRevision(r);
    }
}
