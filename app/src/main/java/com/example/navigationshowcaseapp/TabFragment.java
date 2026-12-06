package com.example.navigationshowcaseapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

/**
 * En zavihek = en fragment. Prikaže besedilo in seznam ur ene kategorije.
 */
public class TabFragment extends Fragment {

    private static final String ARG_KATEGORIJA = "kategorija";

    private int kategorija;
    private List<Ura> ure;                              // vse ure kategorije
    private final List<Ura> prikaz = new ArrayList<>(); // ure, ki ustrezajo iskanju
    private String iskanje = "";
    private ArrayAdapter<Ura> adapter;

    public static TabFragment newInstance(int kategorija) {
        TabFragment f = new TabFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_KATEGORIJA, kategorija);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab, container, false);

        kategorija = requireArguments().getInt(ARG_KATEGORIJA);
        ure = Ura.KATEGORIJE.get(kategorija);

        int[] besedila = {R.string.tab_diver_text, R.string.tab_dress_text, R.string.tab_pilot_text};
        TextView opis = view.findViewById(R.id.tab_text);
        opis.setText(besedila[kategorija]);

        ListView listView = view.findViewById(R.id.list_view);
        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, prikaz);
        listView.setAdapter(adapter);

        // Klik -> podrobnosti (nova aktivnost)
        listView.setOnItemClickListener((parent, v, position, id) -> {
            Ura ura = adapter.getItem(position);
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_IME, ura.ime);
            intent.putExtra(DetailActivity.EXTRA_OPIS, ura.opis);
            startActivity(intent);
        });

        // Dolg pritisk -> kontekstni meni
        registerForContextMenu(listView);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        osvezi();
    }

    /** Ponovno napolni seznam glede na iskalni niz. */
    private void osvezi() {
        if (adapter == null) return;
        prikaz.clear();
        for (Ura u : ure) {
            if (u.ime.toLowerCase().contains(iskanje.toLowerCase())) prikaz.add(u);
        }
        adapter.notifyDataSetChanged();
    }

    // ---------- kontekstni meni ----------

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.context_menu, menu);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        menu.setHeaderTitle(adapter.getItem(info.position).ime);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Meni dobijo vsi zavihki, odzove se samo tisti, ki je trenutno viden
        if (!isResumed()) return false;

        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Ura ura = adapter.getItem(info.position);
        int id = item.getItemId();

        if (id == R.id.ctx_edit) {
            urediUro(ura);
        } else if (id == R.id.ctx_share) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, ura.ime + "\n" + ura.opis);
            startActivity(Intent.createChooser(send, getString(R.string.share_via)));
        } else if (id == R.id.ctx_delete) {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_msg)
                    .setPositiveButton(R.string.btn_delete, (d, w) -> {
                        ure.remove(ura);
                        osvezi();
                        Toast.makeText(getContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
        } else if (id == R.id.ctx_favorite) {
            ura.priljubljena = !ura.priljubljena;
            adapter.notifyDataSetChanged();
            Toast.makeText(getContext(), ura.priljubljena ? R.string.msg_fav_on : R.string.msg_fav_off,
                    Toast.LENGTH_SHORT).show();
        } else if (id == R.id.ctx_copy) {
            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("ura", ura.ime + " - " + ura.opis));
            Toast.makeText(getContext(), R.string.msg_copied, Toast.LENGTH_SHORT).show();
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }

    private void urediUro(Ura ura) {
        EditText input = new EditText(requireContext());
        input.setText(ura.ime);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_edit_title)
                .setView(input)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String ime = input.getText().toString().trim();
                    if (ime.isEmpty()) {
                        Toast.makeText(getContext(), R.string.msg_empty_name, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ura.ime = ime;
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), R.string.msg_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    // ---------- klicano iz MainActivity (meni z možnostmi) ----------

    public void dodaj(String ime) {
        ure.add(new Ura(ime, "Nova ura, opis še ni dodan."));
        osvezi();
    }

    public void isci(String besedilo) {
        iskanje = besedilo == null ? "" : besedilo;
        osvezi();
    }

    public void razvrsti(boolean narascajoce) {
        ure.sort((a, b) -> narascajoce ? a.ime.compareToIgnoreCase(b.ime) : b.ime.compareToIgnoreCase(a.ime));
        osvezi();
    }
}
