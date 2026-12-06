package com.example.navigationshowcaseapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Toolbar kot naslovna vrstica
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Navigacijski predal + hamburger ikona
        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Zavihki: TabLayout + ViewPager2 + FragmentStateAdapter
        viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(new TabAdapter(this));

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        int[] imena = {R.string.tab_diver, R.string.tab_dress, R.string.tab_pilot};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(imena[position])).attach();

        // FAB -> dodaj novo uro
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> dodajUro());

        // Gumb Back najprej zapre predal
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // ---------- navigacijski predal ----------

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home || id == R.id.nav_diver) {
            viewPager.setCurrentItem(0);
        } else if (id == R.id.nav_dress) {
            viewPager.setCurrentItem(1);
        } else if (id == R.id.nav_pilot) {
            viewPager.setCurrentItem(2);
        } else if (id == R.id.nav_favorites) {
            prikaziPriljubljene();
        } else if (id == R.id.nav_settings) {
            Toast.makeText(this, R.string.msg_settings, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_share) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_app_text));
            startActivity(Intent.createChooser(send, getString(R.string.share_via)));
        } else if (id == R.id.nav_about) {
            prikaziOAplikaciji();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // ---------- meni z možnostmi ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                TabFragment f = trenutniZavihek();
                if (f != null) f.isci(newText);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        TabFragment f = trenutniZavihek();

        if (id == R.id.action_add) {
            dodajUro();
        } else if (id == R.id.action_sort_asc) {
            if (f != null) f.razvrsti(true);
        } else if (id == R.id.action_sort_desc) {
            if (f != null) f.razvrsti(false);
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, R.string.msg_settings, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.action_about) {
            prikaziOAplikaciji();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // ---------- pomožne metode ----------

    /** ViewPager2 shrani fragmente pod oznako "f" + pozicija. */
    private TabFragment trenutniZavihek() {
        Fragment f = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem());
        return (TabFragment) f;
    }

    private void dodajUro() {
        EditText input = new EditText(this);
        input.setHint(R.string.dialog_name_hint);
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_title)
                .setView(input)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String ime = input.getText().toString().trim();
                    TabFragment f = trenutniZavihek();
                    if (ime.isEmpty()) {
                        Toast.makeText(this, R.string.msg_empty_name, Toast.LENGTH_SHORT).show();
                    } else if (f != null) {
                        f.dodaj(ime);
                        Toast.makeText(this, R.string.msg_added, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void prikaziPriljubljene() {
        StringBuilder sb = new StringBuilder();
        for (List<Ura> kategorija : Ura.KATEGORIJE) {
            for (Ura u : kategorija) {
                if (u.priljubljena) sb.append("• ").append(u.ime).append("\n");
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.nav_favorites)
                .setMessage(sb.length() > 0 ? sb.toString() : getString(R.string.dialog_favorites_empty))
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    private void prikaziOAplikaciji() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.nav_about)
                .setMessage(R.string.about_text)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    /** Adapter za zavihke: vsak zavihek je TabFragment z drugo kategorijo. */
    private static class TabAdapter extends FragmentStateAdapter {
        TabAdapter(FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return TabFragment.newInstance(position);
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}
