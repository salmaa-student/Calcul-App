package com.example.calcul;
import android.annotation.SuppressLint;
import android.os.Bundle;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, android.R.string.yes, android.R.string.no);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CalculStandard()).commit();
            navigationView.setCheckedItem(R.id.calcul_standard);
            setTitle("Calculatrice Standard");
        }

       navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.calcul_standard) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CalculStandard()).commit();
                setTitle("Calculatrice Standard");
            } else if (id == R.id.calcul_scientific) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CalculScientifique()).commit();
                setTitle("Calculatrice Scientifique");
            } else if (id == R.id.calcul_graph) {
                 getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CalGraph()).commit();
                setTitle("Calculatrice Graphique");
            } else if (id == R.id.nav_settings) {
             } else if (id == R.id.nav_logout) {
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    @SuppressLint("GestureBackNavigation")
    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}