package com.horizonhunters.tmdb.seriesDiscover;

import static com.horizonhunters.tmdb.Connstant.API_KEY;
import static com.horizonhunters.tmdb.Connstant.BASE_URL;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.horizonhunters.tmdb.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DiscoverTvShowFragment extends Fragment {

    private RecyclerView recyclerView;
    private List<DiscoverTvShow> tvShowList;
    private DiscoverTvShowAdapter tvShowAdapter;

    private static final String TAG = "DiscoverTvShowFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_movie_discover, container, false);
        recyclerView = view.findViewById(R.id.discoverMoviesRecyclerView);

        tvShowList = new ArrayList<>();
        tvShowAdapter = new DiscoverTvShowAdapter(tvShowList, getActivity());
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 3);
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setAdapter(tvShowAdapter);

        recyclerView.setHasFixedSize(true);

        fetchDiscoverTvShows();

        return view;
    }

    private void fetchDiscoverTvShows() {
        if (getActivity() == null) return;

        String url = BASE_URL + "discover/tv?include_adult=true&language=en-US&api_key=" + API_KEY;
        Log.d(TAG, "Request URL: " + url);

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                tvShowList.clear();
                JSONArray results = response.getJSONArray("results");

                if (results.length() == 0) {
                    Toast.makeText(getActivity(), "No content found", Toast.LENGTH_SHORT).show();
                }

                for (int i = 0; i < results.length(); i++) {
                    JSONObject obj = results.getJSONObject(i);

                    DiscoverTvShow tvShow = new DiscoverTvShow(
                            obj.optString("name", ""),
                            obj.optString("overview", ""),
                            obj.optString("poster_path", ""),
                            obj.optString("first_air_date", ""),
                            obj.optDouble("vote_average", 0.0),
                            obj.optString("id"),
                            obj.optString("backdrop_path", ""),
                            obj.optString("original_language", ""),
                            obj.optString("original_name", ""),
                            obj.optString("media_type", ""),
                            obj.optBoolean("adult", false)
                    );

                    tvShowList.add(tvShow);
                }

                tvShowAdapter.notifyDataSetChanged();

            } catch (JSONException e) {
                Log.e(TAG, "Error parsing JSON", e);
                if (getActivity() != null) Toast.makeText(getActivity(), "Error parsing content data", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e(TAG, "Error: " + (error.getMessage() == null ? "unknown" : error.getMessage()));
            if (getActivity() != null) Toast.makeText(getActivity(), "Error fetching data", Toast.LENGTH_SHORT).show();
        });

        requestQueue.add(request);
    }
}
