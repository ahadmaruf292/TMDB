package com.horizonhunters.tmdb.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.horizonhunters.tmdb.databinding.FragmentProfileBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Profile screen for user information and settings.
 * Shows user's favorite movies from TMDB API.
 */
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private FavoriteMovieAdapter adapter;
    private List<FavoriteMovie> favoriteMovies = new ArrayList<>();
    private static final String API_KEY = "YOUR_TMDB_API_KEY"; // Replace with your TMDB API key
    private static final String SESSION_ID = "YOUR_SESSION_ID"; // Replace with actual session ID
    private static final String ACCOUNT_ID = "YOUR_ACCOUNT_ID"; // Replace with actual account ID

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        setupRecyclerView();
        fetchFavoriteMovies();
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = binding.favoriteRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FavoriteMovieAdapter(favoriteMovies, getContext());
        recyclerView.setAdapter(adapter);
    }

    private void fetchFavoriteMovies() {
        showLoading(true);
        String url = "https://api.themoviedb.org/3/account/" + ACCOUNT_ID + "/favorite/movies?api_key=" + API_KEY + "&session_id=" + SESSION_ID;
        RequestQueue queue = Volley.newRequestQueue(requireContext());
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
            new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    showLoading(false);
                    try {
                        JSONArray results = response.getJSONArray("results");
                        favoriteMovies.clear();
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj = results.getJSONObject(i);
                            String title = obj.optString("title");
                            String posterPath = obj.optString("poster_path");
                            String overview = obj.optString("overview");
                            String releaseDate = obj.optString("release_date");
                            favoriteMovies.add(new FavoriteMovie(title, posterPath, overview, releaseDate));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        showError("Parsing error");
                    }
                }
            },
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    showLoading(false);
                    showError("Failed to load favorites");
                }
            });
        queue.add(request);
    }

    private void showLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}