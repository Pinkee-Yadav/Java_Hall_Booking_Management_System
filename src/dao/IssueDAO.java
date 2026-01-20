
// File: src/dao/IssueDAO.java
package dao;

import models.Issue;
import utils.FileManager;
import java.util.*;
import java.util.stream.Collectors;

public class IssueDAO {

    // Create a new issue
    public static boolean createIssue(Issue issue) {
        try {
            FileManager.appendLine(FileManager.ISSUES_FILE, issue.toFileString());
            return true;
        } catch (Exception e) {
            System.err.println("Error creating issue: " + e.getMessage());
            return false;
        }
    }

    // Get all issues
    public static List<Issue> getAllIssues() {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.ISSUES_FILE);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                issues.add(Issue.fromFileString(line));
            }
        }
        return issues;
    }

    // Get issue by ID
    public static Issue getIssueById(String issueId) {
        List<String> lines = FileManager.readAllLines(FileManager.ISSUES_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|", -1);
            if (parts.length >= 9 && parts[0].equals(issueId)) {
                return Issue.fromFileString(line);
            }
        }
        return null;
    }

    // Get issues by customer
    public static List<Issue> getIssuesByCustomer(String customerId) {
        return getAllIssues().stream()
                .filter(i -> i.getCustomerId().equals(customerId))
                .sorted(Comparator.comparing(Issue::getReportedDate).reversed())
                .collect(Collectors.toList());
    }

    // Get issues by status
    public static List<Issue> getIssuesByStatus(String status) {
        return getAllIssues().stream()
                .filter(i -> i.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    // Update issue
    public static boolean updateIssue(Issue issue) {
        List<String> lines = FileManager.readAllLines(FileManager.ISSUES_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split("\\|", -1);
            if (parts.length >= 9 && parts[0].equals(issue.getIssueId())) {
                updatedLines.add(issue.toFileString());
            } else {
                updatedLines.add(line);
            }
        }

        FileManager.writeAllLines(FileManager.ISSUES_FILE, updatedLines);
        return true;
    }
}