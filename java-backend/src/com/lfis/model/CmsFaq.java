package com.lfis.model;

public class CmsFaq extends BaseEntity {
    private String question;
    private String answer;
    private String category;
    private int displayOrder;
    private int isActive;

    public CmsFaq() {
        super();
        this.category = "General";
        this.isActive = 1;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    @Override
    public String toRecord() {
        return id + "|" + safeStr(question) + "|" + safeStr(answer) + "|" + safeStr(category) + "|"
                + displayOrder + "|" + isActive + "|" + safeStr(createdAt);
    }

    public static CmsFaq fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        CmsFaq f = new CmsFaq();
        f.setId(Integer.parseInt(p[0]));
        f.setQuestion(p[1]);
        f.setAnswer(p[2]);
        f.setCategory(p[3]);
        f.setDisplayOrder(Integer.parseInt(p[4]));
        f.setIsActive(Integer.parseInt(p[5]));
        f.setCreatedAt(p[6]);
        return f;
    }
}
