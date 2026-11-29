package it.unicam.hackhub.application.hackathon;

import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.hackathon.HackathonStateType;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryHackathonRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryStaffRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryTeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica il caso d'uso "Crea hackathon", in particolare il caricamento
 * dello staff: i mentori devono esistere, essere distinti e avere il ruolo
 * giusto.
 */
@DisplayName("Crea hackathon")
class HackathonServiceTest {

    private HackathonService hackathonService;

    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Mentore secondoMentore;

    @BeforeEach
    void prepara() {
        InMemoryStaffRepository staffRepository = new InMemoryStaffRepository();
        hackathonService = new HackathonService(
                new InMemoryHackathonRepository(), staffRepository, new InMemoryTeamRepository());

        organizzatore = (Organizzatore) staffRepository.salva(
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi"));
        giudice = (Giudice) staffRepository.salva(
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"));
        mentore = (Mentore) staffRepository.salva(
                new Mentore("sara@unicam.it", "password", "Sara Verdi"));
        secondoMentore = (Mentore) staffRepository.salva(
                new Mentore("paolo@unicam.it", "password", "Paolo Neri"));
    }

    private DatiHackathon dati(List<UUID> idMentori) {
        return new DatiHackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore.getId(), giudice.getId(), idMentori);
    }

    @Test
    @DisplayName("con dati validi l'hackathon nasce in fase di iscrizione con i suoi mentori")
    void creaHackathon() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId(), secondoMentore.getId())));

        assertEquals(HackathonStateType.IN_ISCRIZIONE, creato.tipoStato());
        assertEquals(2, creato.getMentori().size());
    }

    @Test
    @DisplayName("lo stesso mentore indicato due volte e' rifiutato")
    void mentoreDuplicato() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(mentore.getId(), mentore.getId()))));
    }

    @Test
    @DisplayName("un mentore inesistente e' rifiutato")
    void mentoreInesistente() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(mentore.getId(), UUID.randomUUID()))));
    }

    @Test
    @DisplayName("un membro dello staff senza il ruolo di mentore e' rifiutato")
    void ruoloSbagliato() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(giudice.getId()))));
    }
}
