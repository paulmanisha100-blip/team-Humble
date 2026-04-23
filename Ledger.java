package src;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Ledger {
    private List<Report> reports;
    private int currentId;
    private Map<String, Integer> balances;
    private static final int INITIAL_BALANCE = 100;
    private static final int SUBMIT_FEE = 1;

    public Ledger() {
        this.reports = new ArrayList<>();
        this.currentId = 1;
        this.balances = new HashMap<>();
    }

    public synchronized Report submitReport(String reporterAddress, String description, String imageAnalysis) throws Exception {
        int currentBalance = getBalance(reporterAddress);
        if (currentBalance < SUBMIT_FEE) {
            throw new Exception("Insufficient balance to submit report.");
        }
        
        // Deduct fee
        balances.put(reporterAddress, currentBalance - SUBMIT_FEE);
        
        Report report = new Report(currentId++, reporterAddress, description, false, imageAnalysis, null);
        reports.add(report);
        return report;
    }

    public synchronized String verifyReport(int reportId, String verifierAddress) {
        for (Report report : reports) {
            if (report.getId() == reportId) {
                if (report.isVerified()) {
                    return "Already verified";
                }
                if (report.getReporterAddress().equals(verifierAddress)) {
                    return "Cannot verify your own report";
                }
                
                report.setVerified(true);
                report.setVerifierAddress(verifierAddress);
                
                // Add balance reward to the original reporter
                String reporter = report.getReporterAddress();
                balances.put(reporter, getBalance(reporter) + 20);
                
                // Add balance reward to the verifier
                balances.put(verifierAddress, getBalance(verifierAddress) + 20);
                
                return "Success";
            }
        }
        return "Report not found";
    }

    public synchronized int getBalance(String address) {
        return balances.getOrDefault(address, INITIAL_BALANCE);
    }

    public synchronized List<Report> getAllReports() {
        return new ArrayList<>(reports);
    }

    public synchronized String getAllReportsJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < reports.size(); i++) {
            sb.append(reports.get(i).toJson());
            if (i < reports.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
