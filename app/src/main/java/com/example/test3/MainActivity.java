
package com.example.test3;

import android.os.Bundle;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { openLogin(); return; }
        pages = new TripPages(this, user, this::openLogin);
        BottomNavigationView navigation = findViewById(R.id.bottomNav);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            pages.open(id == R.id.nav_trips ? "Trips" : id == R.id.nav_profile ? "Profile" : id == R.id.nav_explore ? "Explore" : "Home");
            return true;
        });
        int[] actions = {R.id.places, R.id.itinerary, R.id.budget, R.id.checklist};
        String[] names = {"Places", "Itinerary", "Budget", "Checklist"};
        for (int index = 0; index < actions.length; index++) {
            String name = names[index];
            findViewById(actions[index]).setOnClickListener(v -> pages.open(name));
        }
        int[] destinations = {R.id.tokyo, R.id.seoul, R.id.singapore};
        for (int index = 0; index < destinations.length; index++) {
            final int city = index;
            findViewById(destinations[index]).setOnClickListener(v -> pages.guide(city));
        }
        findViewById(R.id.upcoming).setOnClickListener(v -> navigation.setSelectedItemId(R.id.nav_trips));
        long days = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), java.time.LocalDate.of(2027,4,15));
        ((TextView)findViewById(R.id.countdown)).setText(days > 0 ? days + " days remaining" : "April 2027 trip");
        pages.day = savedInstanceState == null ? 0 : savedInstanceState.getInt("day");
        pages.open(savedInstanceState == null ? "Home" : savedInstanceState.getString("page", "Home"));
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (pages.current.equals("Home")) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                } else {
                    if (navigation.getSelectedItemId() == R.id.nav_trips && !pages.current.equals("Trips")) pages.open("Trips");
                    else navigation.setSelectedItemId(R.id.nav_home);
                }
            }
        });

        // Notification button
        View btnNotifications = findViewById(R.id.btnNotifications);

        if (btnNotifications != null) {
            btnNotifications.setOnClickListener(
                    v -> pages.open("Notifications")
            );
        }

        // View Details button
        View btnViewDetails = findViewById(R.id.btnViewDetails);

        if (btnViewDetails != null) {
            btnViewDetails.setOnClickListener(
                    v -> navigation.setSelectedItemId(R.id.nav_trips)
            );
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) openLogin();
    }

    private TripPages pages;

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (pages != null) { out.putString("page", pages.current); out.putInt("day", pages.day); }
    }

    @Override protected void onRestoreInstanceState(Bundle saved) {
        super.onRestoreInstanceState(saved);
        if (pages != null) pages.open(saved.getString("page", "Home"));
    }

    private void openLogin() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

}
