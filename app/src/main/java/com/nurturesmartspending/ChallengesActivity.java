package com.nurturesmartspending;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChallengesActivity extends AppCompatActivity {
    private RecyclerView rvChallenges;
    private ChallengeAdapter challengeAdapter;
    private DatabaseHelper db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenges);
        
        db = new DatabaseHelper(this);
        
        // Initialize challenges for this user if not already done
        db.initializeDefaultChallengesForUser();
        
        // Back button
        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        // Setup RecyclerView
        rvChallenges = findViewById(R.id.rvChallenges);
        rvChallenges.setLayoutManager(new LinearLayoutManager(this));
        
        // Load challenges
        updateChallengesList();
    }
    
    private void updateChallengesList() {
        List<Challenge> challenges = db.getAllChallenges();
        
        // Debug: Show toast with count
        Toast.makeText(this, "Loading " + challenges.size() + " challenges...", Toast.LENGTH_SHORT).show();
        
        if (challenges.size() == 0) {
            Toast.makeText(this, "No challenges found. Please restart the app.", Toast.LENGTH_LONG).show();
        }
        
        challengeAdapter = new ChallengeAdapter(this, challenges, new ChallengeAdapter.OnChallengeClickListener() {
            @Override
            public void onCompleteClick(int challengeId) {
                completeChallenge(challengeId);
            }
        });
        rvChallenges.setAdapter(challengeAdapter);
        challengeAdapter.notifyDataSetChanged();
    }
    
    private void completeChallenge(int challengeId) {
        Challenge challenge = db.getChallenge(challengeId);
        if (challenge == null) return;
        
        if (challenge.isCompleted()) {
            Toast.makeText(this, "This challenge is already completed!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Mark as complete
        if (db.completeChallenge(challengeId)) {
            int reward = db.getChallengeReward(challengeId);
            db.addEcoPointsFromChallenge(reward);
            
            Toast.makeText(this, "Challenge completed! You earned " + reward + " eco points!", Toast.LENGTH_LONG).show();
            updateChallengesList();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateChallengesList();
    }
}

