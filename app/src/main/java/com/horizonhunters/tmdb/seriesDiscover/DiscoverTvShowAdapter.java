package com.horizonhunters.tmdb.seriesDiscover;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.horizonhunters.tmdb.R;

import java.util.List;

public class DiscoverTvShowAdapter extends RecyclerView.Adapter<DiscoverTvShowAdapter.TvShowViewHolder> {
    private List<DiscoverTvShow> tvShowList;
    private Context context;

    public DiscoverTvShowAdapter(List<DiscoverTvShow> tvShowList, Context context) {
        this.tvShowList = tvShowList;
        this.context = context;
    }

    @NonNull
    @Override
    public TvShowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_discover_poster, parent, false);
        return new TvShowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TvShowViewHolder holder, int position) {
        DiscoverTvShow tvShow = tvShowList.get(position);
        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + tvShow.getPosterPath())
                .placeholder(R.drawable.error_poster)
                .into(holder.poster);
    }

    @Override
    public int getItemCount() {
        return tvShowList.size();
    }

    public static class TvShowViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;
        public TvShowViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.poster);
        }
    }
}
