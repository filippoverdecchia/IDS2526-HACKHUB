package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica la factory degli stati, usata dal costruttore di Hackathon e da
 * ogni stato per passare alla fase successiva.
 */
@DisplayName("Factory degli stati dell'hackathon")
class HackathonStateFactoryTest {

    private Hackathon hackathon;

    @BeforeEach
    void preparaHackathon() {
        hackathon = new Hackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi"),
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"),
                List.of(new Mentore("sara@unicam.it", "password", "Sara Verdi")));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(HackathonStateType.class)
    @DisplayName("per ogni tipo crea lo stato corrispondente")
    void creaLoStatoCorrispondente(HackathonStateType tipo) {
        HackathonState stato = HackathonStateFactory.crea(tipo, hackathon);

        assertEquals(tipo, stato.tipo());
    }

    @Test
    @DisplayName("tipo o hackathon mancanti sono rifiutati")
    void parametriMancanti() {
        assertThrows(IllegalArgumentException.class,
                () -> HackathonStateFactory.crea(null, hackathon));
        assertThrows(IllegalArgumentException.class,
                () -> HackathonStateFactory.crea(HackathonStateType.IN_CORSO, null));
    }
}
