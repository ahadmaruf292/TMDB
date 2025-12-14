package com.horizonhunters.tmdb.movieDiscover;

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
import com.horizonhunters.tmdb.CustomProgressDialog;
import com.horizonhunters.tmdb.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * DiscoverMovieFragment
 * Simplified to match HomeFragment's fetch style: single fetch with progressDialog,
 * clear list then notify adapter. No pagination or auto-scrolling.
 */
public class DiscoverMovieFragment extends Fragment {

    // UI
    private RecyclerView recyclerView;

    // Adapter / data
    private List<DiscoverMovie> movieList;
    private DiscoverMovieAdapter movieAdapter;


    // Simple TAG used for logcat output
    private static final String TAG = "DiscoverFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate layout
        View view = inflater.inflate(R.layout.fragment_movie_discover, container, false);
        recyclerView = view.findViewById(R.id.discoverMoviesRecyclerView);

        movieList = new ArrayList<>();
        movieAdapter = new DiscoverMovieAdapter(movieList, getActivity());
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 3);
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setAdapter(movieAdapter);

        // Improve performance by telling RecyclerView the size won't change (if true)
        recyclerView.setHasFixedSize(true);

        // Load data once (no pagination / auto-scrolling)
        fetchDiscoverMovies();

        return view;
    }



    // Fetch discover/movie results once — follows HomeFragment's pattern
    private void fetchDiscoverMovies() {
        if (getActivity() == null) return;


        String url = BASE_URL + "discover/movie?include_adult=true&language=en-US&api_key=" + API_KEY;
        Log.d(TAG, "Request URL: " + url);

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                movieList.clear();
                JSONArray results = response.getJSONArray("results");

                if (results.length() == 0) {
                    Toast.makeText(getActivity(), "No content found", Toast.LENGTH_SHORT).show();
                }

                for (int i = 0; i < results.length(); i++) {
                    JSONObject obj = results.getJSONObject(i);

                    DiscoverMovie movie = new DiscoverMovie(
                            obj.optString("title", ""),
                            obj.optString("overview", ""),
                            obj.optString("poster_path", ""),
                            obj.optString("release_date", ""),
                            obj.optDouble("vote_average", 0.0),
                            obj.optString("id"),
                            obj.optString("backdrop_path", ""),
                            obj.optString("original_language", ""),
                            obj.optString("original_title", ""),
                            obj.optString("media_type", ""),
                            obj.optBoolean("adult", false)
                    );

                    movieList.add(movie);
                }

                movieAdapter.notifyDataSetChanged();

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