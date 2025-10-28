package com.nurturesmartspending;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EcoDashboardActivity extends AppCompatActivity {
    private TextView tvEcoScore, tvEcoLevel, tvTotalEcoPoints, tvEcoPercentage, tvCarbonSaved;
    private ProgressBar progressEcoScore;
    private DatabaseHelper db;
    
    private Map<Integer, TextView> challengeProgressViews;
    private Map<Integer, Button> challengeButtons;
    private Map<Integer, TextView> challengeTextViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eco_dashboard);

        db = new DatabaseHelper(this);
        
        // Initialize challenges for this user if not already done
        db.initializeDefaultChallengesForUser();

        tvEcoScore = findViewById(R.id.tvEcoScore);
        tvEcoLevel = findViewById(R.id.tvEcoLevel);
        tvTotalEcoPoints = findViewById(R.id.tvTotalEcoPoints);
        tvEcoPercentage = findViewById(R.id.tvEcoPercentage);
        tvCarbonSaved = findViewById(R.id.tvCarbonSaved);
        progressEcoScore = findViewById(R.id.progressEcoScore);

        // Initialize challenge views
        challengeProgressViews = new HashMap<>();
        challengeButtons = new HashMap<>();
        challengeTextViews = new HashMap<>();

        // Add all challenge UI elements
        challengeProgressViews.put(1, findViewById(R.id.tvChallengeProgress1));
        challengeProgressViews.put(2, findViewById(R.id.tvChallengeProgress2));
        challengeProgressViews.put(3, findViewById(R.id.tvChallengeProgress3));
        challengeProgressViews.put(4, findViewById(R.id.tvChallengeProgress4));
        challengeProgressViews.put(5, findViewById(R.id.tvChallengeProgress5));
        challengeProgressViews.put(6, findViewById(R.id.tvChallengeProgress6));
        challengeProgressViews.put(7, findViewById(R.id.tvChallengeProgress7));
        challengeProgressViews.put(8, findViewById(R.id.tvChallengeProgress8));

        challengeButtons.put(1, findViewById(R.id.btnCompleteChallenge1));
        challengeButtons.put(2, findViewById(R.id.btnCompleteChallenge2));
        challengeButtons.put(3, findViewById(R.id.btnCompleteChallenge3));
        challengeButtons.put(4, findViewById(R.id.btnCompleteChallenge4));
        challengeButtons.put(5, findViewById(R.id.btnCompleteChallenge5));
        challengeButtons.put(6, findViewById(R.id.btnCompleteChallenge6));
        challengeButtons.put(7, findViewById(R.id.btnCompleteChallenge7));
        challengeButtons.put(8, findViewById(R.id.btnCompleteChallenge8));

        challengeTextViews.put(1, findViewById(R.id.tvChallenge1));
        challengeTextViews.put(2, findViewById(R.id.tvChallenge2));
        challengeTextViews.put(3, findViewById(R.id.tvChallenge3));
        challengeTextViews.put(4, findViewById(R.id.tvChallenge4));
        challengeTextViews.put(5, findViewById(R.id.tvChallenge5));
        challengeTextViews.put(6, findViewById(R.id.tvChallenge6));
        challengeTextViews.put(7, findViewById(R.id.tvChallenge7));
        challengeTextViews.put(8, findViewById(R.id.tvChallenge8));

        // Set up challenge completion buttons
        for (int i = 1; i <= 8; i++) {
            int challengeId = i;
            Button btn = challengeButtons.get(challengeId);
            if (btn != null) {
                btn.setOnClickListener(v -> completeChallenge(challengeId));
            }
        }

        updateEcoDashboard();
    }

    private void updateEcoDashboard() {
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        
        // Get eco statistics
        int totalEcoPoints = db.getEcoPointsByMonth(currentMonth);
        int ecoFriendlyCount = db.getEcoFriendlyCountByMonth(currentMonth);
        int totalExpenseCount = db.getTotalExpenseCountByMonth(currentMonth);
        double carbonSaved = db.getCarbonFootprintReduction(currentMonth);
        
        // Calculate eco percentage
        int ecoPercentage = (totalExpenseCount > 0) ? (ecoFriendlyCount * 100 / totalExpenseCount) : 0;
        
        // Update UI
        tvTotalEcoPoints.setText(String.valueOf(totalEcoPoints));
        tvEcoPercentage.setText(ecoPercentage + "%");
        tvCarbonSaved.setText(String.format(Locale.getDefault(), "%.1f kg CO₂", carbonSaved));
        
        // Calculate and display eco score
        int ecoScore = calculateEcoScore(totalEcoPoints);
        tvEcoScore.setText(String.valueOf(ecoScore));
        
        // Set eco level based on score
        String ecoLevel = getEcoLevel(ecoScore);
        tvEcoLevel.setText(ecoLevel);
        
        // Set progress bar with improved progression
        updateProgressBar(ecoScore);
        
        // Update challenges from database
        updateChallengesDisplay();
    }

    private void updateChallengesDisplay() {
        List<Challenge> challenges = db.getAllChallenges();
        
        // Only update the first 8 challenges that have UI elements
        int maxChallenges = Math.min(8, challenges.size());
        
        for (int i = 0; i < maxChallenges; i++) {
            Challenge challenge = challenges.get(i);
            int challengeId = challenge.getChallengeId();
            String progressText = challenge.getCurrent() + "/" + challenge.getTarget();
            
            TextView progressView = challengeProgressViews.get(challengeId);
            Button button = challengeButtons.get(challengeId);
            TextView nameView = challengeTextViews.get(challengeId);
            
            if (progressView != null) {
                progressView.setText(progressText);
            }
            
            if (nameView != null) {
                nameView.setText(challenge.getName());
            }
            
            if (button != null) {
                button.setEnabled(!challenge.isCompleted());
                if (challenge.isCompleted()) {
                    button.setText("✅ Completed");
                    button.setEnabled(false);
                    button.setAlpha(0.6f);
                } else {
                    button.setText("✅ Mark Complete");
                    button.setAlpha(1.0f);
                }
            }
        }
    }

    private void completeChallenge(int challengeId) {
        Challenge challenge = db.getChallenge(challengeId);
        if (challenge == null) return;
        
        if (challenge.isCompleted()) {
            Toast.makeText(this, "This challenge is already completed!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Confirm completion
        new AlertDialog.Builder(this)
            .setTitle("Complete Challenge")
            .setMessage("Mark this challenge as complete and earn " + challenge.getRewardPoints() + " eco points?")
            .setPositiveButton("Complete", (dialog, which) -> {
                // Mark as completed
                db.completeChallenge(challengeId);
                
                // Award eco points
                int rewardPoints = challenge.getRewardPoints();
                db.addEcoPointsFromChallenge(rewardPoints);
                
                Toast.makeText(this, "Challenge completed! You earned " + rewardPoints + " eco points!", Toast.LENGTH_LONG).show();
                
                // Update the display
                updateEcoDashboard();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private int calculateEcoScore(int totalEcoPoints) {
        // Total eco points equal the eco score
        return totalEcoPoints;
    }

    private String getEcoLevel(int score) {
        if (score >= 1000) {
            return "Eco Master 🌟";
        } else if (score >= 600) {
            return "Planet Protector 🌍";
        } else if (score >= 400) {
            return "Eco Warrior 🛡️";
        } else if (score >= 301) {
            return "Eco Hero 🌳";
        } else if (score >= 200) {
            return "Green Champion 🏆";
        } else if (score >= 101) {
            return "Conscious Consumer 🌿";
        } else {
            return "Beginner 🌱";
        }
    }
    
    private int getNextLevelThreshold(int score) {
        if (score < 101) return 101;
        else if (score < 200) return 200;
        else if (score < 301) return 301;
        else if (score < 400) return 400;
        else if (score < 600) return 600;
        else if (score < 1000) return 1000;
        else return 1000; // Max level
    }
    
    private double getProgressPercentage(int score) {
        int nextThreshold = getNextLevelThreshold(score);
        int previousThreshold = getPreviousLevelThreshold(score);
        int range = nextThreshold - previousThreshold;
        int currentProgress = score - previousThreshold;
        
        return (currentProgress * 100.0) / range;
    }
    
    private int getPreviousLevelThreshold(int score) {
        if (score >= 1000) return 600;
        else if (score >= 600) return 400;
        else if (score >= 400) return 301;
        else if (score >= 301) return 200;
        else if (score >= 200) return 101;
        else return 0;
    }
    
    private void updateProgressBar(int ecoScore) {
        double progress = getProgressPercentage(ecoScore);
        progressEcoScore.setMax(100);
        progressEcoScore.setProgress((int) progress);
    }
    
    private int getLevelThreshold(int score) {
        if (score >= 2000) return 500; // Eco Master: 2000-2500+
        if (score >= 1000) return 200; // Planet Hero: 1000-1200
        if (score >= 600) return 150;  // Planet Protector: 600-750
        if (score >= 301) return 100;  // Eco Hero: 301-400
        if (score >= 151) return 50;   // Eco Warrior: 151-200
        if (score >= 101) return 50;   // Conscious Consumer: 101-150
        if (score >= 51) return 50;    // Green Sprout: 51-100
        return 50; // Beginner: 0-50
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateEcoDashboard();
    }
}
