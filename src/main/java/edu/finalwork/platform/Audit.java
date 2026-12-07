package edu.finalwork.platform;

public class Audit extends Good {
    private String approved;       // 是否通过审核
    private String Reason = "无";   // 不通过的理由（如果不通过）
    private String auditor = "无";  // 审核员

    public void setApproved(String approved) {
        this.approved = approved;
    }

    public String getApproved() {
        return approved;
    }

    public String getReason() {
        return Reason;
    }

    public void setReason(String reason) {
        this.Reason = reason;
    }

    public String getAuditor() {
        return auditor;
    }

    public void setAuditor(String auditor) {
        this.auditor = auditor;
    }

}
