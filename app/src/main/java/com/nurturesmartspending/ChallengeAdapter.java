package com.nurturesmartspending;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChallengeAdapter extends RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder> {
    private List<Challenge> challengeList;
    private OnChallengeClickListener listener;
    private ChallengesActivity activity;
    
    public interface OnChallengeClickListener {
        void onCompleteClick(int challengeId);
    }
    
    public ChallengeAdapter(ChallengesActivity activity, List<Challenge> challengeList, OnChallengeClickListener listener) {
        this.activity = activity;
        this.challengeList = challengeList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_challenge, parent, false);
        return new ChallengeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        Challenge challenge = challengeList.get(position);
        
        holder.tvChallengeName.setText(challenge.getName());
        holder.tvChallengeProgress.setText(challenge.getCurrent() + "/" + challenge.getTarget());
        
        if (challenge.isCompleted()) {
            holder.btnComplete.setText("✅ Completed");
            holder.btnComplete.setEnabled(false);
            holder.btnComplete.setAlpha(0.6f);
        } else {
            holder.btnComplete.setText("✅ Mark Complete");
            holder.btnComplete.setEnabled(true);
            holder.btnComplete.setAlpha(1.0f);
        }
        
        holder.btnComplete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCompleteClick(challenge.getChallengeId());
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return challengeList.size();
    }
    
    static class ChallengeViewHolder extends RecyclerView.ViewHolder {
        TextView tvChallengeName, tvChallengeProgress;
        Button btnComplete;
        
        ChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChallengeName = itemView.findViewById(R.id.tvChallengeName);
            tvChallengeProgress = itemView.findViewById(R.id.tvChallengeProgress);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}

