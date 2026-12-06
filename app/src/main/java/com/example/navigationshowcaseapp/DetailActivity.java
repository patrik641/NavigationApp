package com.example.navigationshowcaseapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Zaslon s podrobnostmi ure. Besedilo je v ScrollView, puščica Up vodi nazaj na MainActivity.
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_IME = "ime";
    public static final String EXTRA_OPIS = "opis";

    private String ime;
    private String opis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // puščica Up

        ime = getIntent().getStringExtra(EXTRA_IME);
        opis = getIntent().getStringExtra(EXTRA_OPIS);

        TextView naslov = findViewById(R.id.detail_title);
        TextView besedilo = findViewById(R.id.detail_text);
        naslov.setText(ime);
        besedilo.setText(opis);

        // Kontekstni meni ob dolgem pritisku na besedilo
        registerForContextMenu(besedilo);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(ime);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.ctx_share) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, ime + "\n" + opis);
            startActivity(Intent.createChooser(send, getString(R.string.share_via)));
        } else {
            Toast.makeText(this, item.getTitle(), Toast.LENGTH_SHORT).show();
        }
        return true;
    }
}
