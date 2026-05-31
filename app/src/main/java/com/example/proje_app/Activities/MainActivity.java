package com.example.proje_app.Activities;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log; // Hata loglarını yazdırmak için eklendi
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.google.gson.Gson;
import com.example.proje_app.Adapters.FilmListAdapter;
import com.example.proje_app.Adapters.SliderAdapters;
import com.example.proje_app.Domain.ListFilm;
import com.example.proje_app.Domain.SliderItems;
import com.example.proje_app.R;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView.Adapter adapterBestMovies, AdapterUpComing, adapterCategory;
    private RecyclerView recyclerViewViewBestMovies, recyclerViewUpcoming, recyclerViewCategory;

    private RequestQueue nRequestQueue;
    private StringRequest nStringRequest, getnStringRequest2, getnStringRequest3;
    private ProgressBar loading1, loading2, loading3;
    private ViewPager2 viewPager2;
    private Handler slideHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initView();
        banners();
        sendRequest();
    }

    private void sendRequest() {
        nRequestQueue = Volley.newRequestQueue(this);
        loading1.setVisibility(View.VISIBLE); // İstek başlarken yükleme ikonunu göster

        nStringRequest = new StringRequest(Request.Method.GET, "https://api.npoint.io/2c57c3405a338a68e346", response -> {
            Gson gson = new Gson();
            loading1.setVisibility(View.GONE); // Veri gelince yükleme ikonunu gizle

            ListFilm items = gson.fromJson(response, ListFilm.class);

            adapterBestMovies = new FilmListAdapter(items);
            recyclerViewViewBestMovies.setAdapter(adapterBestMovies);

        }, error -> {
            loading1.setVisibility(View.GONE); // Hata olursa da yükleme ikonunu gizle
            Log.i("UiLover", "onErrorResponse: " + error.toString()); // Hatayı log ekranına yazdır
        });

        nRequestQueue.add(nStringRequest);
    }

    private void banners() {
        List<SliderItems> sliderItems = new ArrayList<>();

        sliderItems.add(new SliderItems(R.drawable.wide));
        sliderItems.add(new SliderItems(R.drawable.wide1));
        sliderItems.add(new SliderItems(R.drawable.wide3));

        viewPager2.setAdapter(new SliderAdapters(viewPager2, sliderItems));
        viewPager2.setClipToPadding(false);
        viewPager2.setClipChildren(false);
        viewPager2.setOffscreenPageLimit(3);

        viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(48));
        compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float r = 1 - Math.abs(position);
                page.setScaleY(0.85f + r * 0.15f);
            }
        });

        viewPager2.setPageTransformer(compositePageTransformer);
        viewPager2.setCurrentItem(1);

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                slideHandler.removeCallbacks(sliderRunnable);
                slideHandler.postDelayed(sliderRunnable, 2000);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        slideHandler.postDelayed(sliderRunnable, 2000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        slideHandler.removeCallbacks(sliderRunnable);
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            viewPager2.setCurrentItem(viewPager2.getCurrentItem() + 1);
        }
    };

    private void initView(){
        viewPager2 = findViewById(R.id.viewpagerSlider);

        recyclerViewViewBestMovies = findViewById(R.id.view1);
        recyclerViewViewBestMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        recyclerViewUpcoming = findViewById(R.id.view2);
        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        recyclerViewCategory = findViewById(R.id.view3);
        recyclerViewCategory.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        loading1 = findViewById(R.id.progressBar1);
        loading2 = findViewById(R.id.progressBar3);
        loading3 = findViewById(R.id.progressBar4);
    }
}