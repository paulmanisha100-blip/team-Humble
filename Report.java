package src;

public class Report {
    private int id;
    private String reporterAddress;
    private String description;
    private boolean isVerified;
    private String imageAnalysis;
    private String verifierAddress;

    public Report(int id, String reporterAddress, String description, boolean isVerified, String imageAnalysis, String verifierAddress) {
        this.id = id;
        this.reporterAddress = reporterAddress;
        this.description = description;
        this.isVerified = isVerified;
        this.imageAnalysis = imageAnalysis;
        this.verifierAddress = verifierAddress;
    }

    public int getId() {
        return id;
    }

    public String getReporterAddress() {
        return reporterAddress;
    }

    public String getDescription() {
        return description;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public String getImageAnalysis() {
        return imageAnalysis;
    }
    
    public String getVerifierAddress() {
        return verifierAddress;
    }

    public void setVerifierAddress(String verifierAddress) {
        this.verifierAddress = verifierAddress;
    }

    public String toJson() {
        return String.format(
            "{\"id\": %d, \"reporterAddress\": \"%s\", \"description\": \"%s\", \"isVerified\": %b, \"imageAnalysis\": \"%s\", \"verifierAddress\": \"%s\"}",
            id, escapeJson(reporterAddress), escapeJson(description), isVerified, escapeJson(imageAnalysis), escapeJson(verifierAddress)
        );
    }

    private String escapeJson(String input) {
        if (input == null) return "null";
        return input.replace("\"", "\\\"");
    }
}
