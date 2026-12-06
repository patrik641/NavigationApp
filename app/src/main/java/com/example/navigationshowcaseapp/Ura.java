package com.example.navigationshowcaseapp;

import java.util.ArrayList;
import java.util.List;

/**
 * Ena ura v zbirki + seznami ur za vsako kategorijo (podatki so kar v pomnilniku).
 */
public class Ura {

    public String ime;
    public String opis;
    public boolean priljubljena;

    public Ura(String ime, String opis) {
        this.ime = ime;
        this.opis = opis;
    }

    // ListView (ArrayAdapter) izpiše to besedilo
    @Override
    public String toString() {
        return ime;
    }

    // 3 kategorije, vsaka ima 5 ur
    public static final List<List<Ura>> KATEGORIJE = new ArrayList<>();

    static {
        List<Ura> potapljaske = new ArrayList<>();
        potapljaske.add(new Ura("Abyss 200", "Moja prva sestavljena ura. Ohišje SKX, mehanizem NH35 in črna številčnica. Kazalci zelo svetijo v temi."));
        potapljaske.add(new Ura("Turtle Lagoon", "Okroglo ohišje v obliki želve in zelena številčnica. Ima prikaz dneva in datuma (NH36)."));
        potapljaske.add(new Ura("Deep Gilt", "Starinski izgled z zlatimi napisi. Nošena na jubilee zapestnici."));
        potapljaske.add(new Ura("Stealth Tuna", "Čisto črna, velika in težka ura. Nošena na gumijastem traku."));
        potapljaske.add(new Ura("Blue Wave", "Modra številčnica z vzorcem valov. Ohišje ima ostre robove."));
        KATEGORIJE.add(potapljaske);

        List<Ura> elegantne = new ArrayList<>();
        elegantne.add(new Ura("Cream Explorer", "Krem številčnica s številkami 3, 6 in 9. Rjav usnjen pašček."));
        elegantne.add(new Ura("Teal Cocktail", "Zeleno-modra številčnica. Na zadnji strani se vidi mehanizem."));
        elegantne.add(new Ura("Silver Fluted", "Manjše ohišje (36 mm) z nazobčanim obročem in lupo nad datumom."));
        elegantne.add(new Ura("Midnight Bauhaus", "Zelo preprosta temno modra številčnica brez številk."));
        elegantne.add(new Ura("Onyx Classic", "Črna številčnica z rimskimi številkami. Za bolj formalne priložnosti."));
        KATEGORIJE.add(elegantne);

        List<Ura> pilotske = new ArrayList<>();
        pilotske.add(new Ura("Flieger A", "Klasična pilotska ura s trikotnikom na 12. uri in modrimi kazalci."));
        pilotske.add(new Ura("Flieger B", "Minute so na notranjem krogu, ure na zunanjem. Mat ohišje."));
        pilotske.add(new Ura("GMT Navigator", "Ima dodaten kazalec za drug časovni pas (NH34)."));
        pilotske.add(new Ura("Desert Khaki", "Peščena barva številčnice, nošena na olivnem NATO pasčku."));
        pilotske.add(new Ura("Night Hawk", "Temno zelena, številke ponoči svetijo skozi izrezane luknje."));
        KATEGORIJE.add(pilotske);

        potapljaske.get(0).priljubljena = true;
        pilotske.get(2).priljubljena = true;
    }
}
