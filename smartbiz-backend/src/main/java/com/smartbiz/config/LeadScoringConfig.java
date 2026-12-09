package com.smartbiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "smartbiz.lead-scoring")
public class LeadScoringConfig {
    private int maxEngagement = 40;
    private int maxBudget = 35;
    private int maxInterest = 25;

    public int getMaxEngagement() { return maxEngagement; }
    public void setMaxEngagement(int maxEngagement) { this.maxEngagement = maxEngagement; }

    public int getMaxBudget() { return maxBudget; }
    public void setMaxBudget(int maxBudget) { this.maxBudget = maxBudget; }

    public int getMaxInterest() { return maxInterest; }
    public void setMaxInterest(int maxInterest) { this.maxInterest = maxInterest; }
}
