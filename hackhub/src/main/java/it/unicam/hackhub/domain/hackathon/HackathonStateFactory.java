package it.unicam.hackhub.domain.hackathon;

/**
 * Factory degli stati dell'hackathon: dato un tipo e il Context,
 * restituisce l'oggetto-stato corrispondente.
 *
 * E' l'unico punto in cui gli stati concreti vengono istanziati: la usano
 * il costruttore di Hackathon (stato iniziale) e ogni stato quando passa
 * alla fase successiva. Cosi' Hackathon e gli stati non dipendono dalle
 * classi concrete degli altri stati.
 *
 * E' una Simple Factory (metodo statico), non il Factory Method del GoF.
 */
public final class HackathonStateFactory {

    private HackathonStateFactory() { }

    public static HackathonState crea(HackathonStateType tipo, Hackathon hackathon) {
        if (tipo == null || hackathon == null) {
            throw new IllegalArgumentException("Tipo di stato e hackathon sono obbligatori");
        }
        return switch (tipo) {
            case IN_ISCRIZIONE  -> new SubscriptionState(hackathon);
            case IN_CORSO       -> new ProgressState(hackathon);
            case IN_VALUTAZIONE -> new EvaluationState(hackathon);
            case CONCLUSO       -> new EndedState(hackathon);
        };
    }
}
