package com.taskflow.android.ui.category;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.CategoryEntity;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<CategoryEntity> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryEntity category);
        void onCategoryLongClick(CategoryEntity category);
    }

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories.get(position));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public void submitList(List<CategoryEntity> newCategories) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() { return categories.size(); }
            @Override
            public int getNewListSize() { return newCategories.size(); }
            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                return categories.get(oldPos).getId() == newCategories.get(newPos).getId();
            }
            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                return categories.get(oldPos).getName().equals(newCategories.get(newPos).getName());
            }
        });
        categories = new ArrayList<>(newCategories);
        diffResult.dispatchUpdatesTo(this);
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final View colorIndicator;
        private final TextView tvName;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            colorIndicator = itemView.findViewById(R.id.colorIndicator);
            tvName = itemView.findViewById(R.id.tvCategoryName);
        }

        void bind(CategoryEntity category) {
            tvName.setText(category.getName());
            try {
                colorIndicator.setBackgroundColor(Color.parseColor(
                        category.getColor() != null ? category.getColor() : "#4CAF50"));
            } catch (IllegalArgumentException e) {
                colorIndicator.setBackgroundColor(Color.parseColor("#4CAF50"));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCategoryClick(category);
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onCategoryLongClick(category);
                return true;
            });
        }
    }
}
