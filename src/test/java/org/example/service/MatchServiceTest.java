package org.example.service;

import org.example.config.HibernateUtil;
import org.example.entity.MatchEntity;
import org.example.exception.MatchNotFoundException;
import org.example.model.Match;
import org.example.model.MatchStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MatchServiceTest {

    @Test
    void matchStatusBecomesFinishedAfterWinningTwoSets() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

            CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

            MatchService matchService = new MatchService(currentMatchStorage, finishedMatchPersistenceService);

            String player1Name = "Alex_" + UUID.randomUUID();
            String player2Name = "Bob_" + UUID.randomUUID();

            UUID uuid = matchService.createMatch(player1Name, player2Name);

            Match match = matchService.getMatchByUuid(uuid);

            for (int i = 1; i <= 48; i++) {
                matchService.addPointToMatch(uuid, player1Name);
            }
            assertEquals(MatchStatus.FINISHED, match.getStatus());

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                MatchEntity matchEntity = session.createQuery("FROM MatchEntity WHERE player1.name = :playerName",
                        MatchEntity.class).setParameter("playerName",
                        player1Name).getSingleResultOrNull();

                assertNotNull(matchEntity);
                assertEquals(player1Name, matchEntity.getPlayer1().getName());
                assertEquals(player2Name, matchEntity.getPlayer2().getName());
                assertEquals(player1Name, matchEntity.getWinner().getName());

                session.remove(matchEntity);
                session.remove(matchEntity.getPlayer1());
                session.remove(matchEntity.getPlayer2());

                transaction.commit();

            }

        }
    }


    @Test
    void cannotAddPointsToFinishedMatch() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

            CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

            MatchService matchService = new MatchService(currentMatchStorage, finishedMatchPersistenceService);


            String player1Name = "Alex_" + UUID.randomUUID();
            String player2Name = "Bob_" + UUID.randomUUID();

            UUID uuid = matchService.createMatch(player1Name, player2Name);

            for (int i = 1; i <= 48; i++) {
                matchService.addPointToMatch(uuid, player1Name);
            }

            assertThrows(MatchNotFoundException.class, () -> matchService.addPointToMatch(uuid, player1Name));

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                MatchEntity matchEntity = session.createQuery("FROM MatchEntity WHERE player1.name = :playerName",
                        MatchEntity.class).setParameter("playerName",
                        player1Name).getSingleResultOrNull();

                assertNotNull(matchEntity);
                assertEquals(player1Name, matchEntity.getPlayer1().getName());
                assertEquals(player2Name, matchEntity.getPlayer2().getName());
                assertEquals(player1Name, matchEntity.getWinner().getName());

                session.remove(matchEntity);
                session.remove(matchEntity.getPlayer1());
                session.remove(matchEntity.getPlayer2());

                transaction.commit();

            }
        }
    }


    @Test
    void shouldRemoveMatchFromStorageAfterSaving() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

            CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

            MatchService matchService = new MatchService(currentMatchStorage, finishedMatchPersistenceService);

            String player1Name = "Alex_" + UUID.randomUUID();
            String player2Name = "Bob_" + UUID.randomUUID();

            UUID uuid = matchService.createMatch(player1Name, player2Name);

            for (int i = 1; i <= 48; i++) {
                matchService.addPointToMatch(uuid, player1Name);
            }

            Match match = currentMatchStorage.getMatch(uuid);

            assertNull(match);

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                MatchEntity matchEntity = session.createQuery("FROM MatchEntity WHERE player1.name = :playerName",
                        MatchEntity.class).setParameter("playerName",
                        player1Name).getSingleResultOrNull();

                assertNotNull(matchEntity);
                assertEquals(player1Name, matchEntity.getPlayer1().getName());
                assertEquals(player2Name, matchEntity.getPlayer2().getName());
                assertEquals(player1Name, matchEntity.getWinner().getName());

                session.remove(matchEntity);
                session.remove(matchEntity.getPlayer1());
                session.remove(matchEntity.getPlayer2());

                transaction.commit();

            }
        }
    }


    @Test
    void addPointToMatchShouldThrowExceptionWhenPlayerNotFound() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Alex", "Bob");

        assertThrows(IllegalArgumentException.class, () -> matchService.addPointToMatch(uuid, "Mike"));
    }


    @Test
    void addPointToMatchShouldUpdateScoreByPlayerName() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Alex", "Bob");

        matchService.addPointToMatch(uuid, "Bob");

        Match match = matchService.getMatchByUuid(uuid);

        assertEquals(15, match.getCurrentScore().getPoints2());
        assertEquals(0, match.getCurrentScore().getPoints1());


    }


    @Test
    void createMatchShouldThrowExceptionWhenPlayerNamesAreEqual() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();
        MatchService matchService = new MatchService(currentMatchStorage, null);

        assertThrows(IllegalArgumentException.class, () -> matchService.createMatch("Alex", "Alex"));

    }


    @Test
    void createMatchShouldThrowExceptionWhenPlayerNameIsEmpty() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();
        MatchService matchService = new MatchService(currentMatchStorage, null);

        assertThrows(IllegalArgumentException.class, () -> matchService.createMatch("", "Alex"));

    }


    @Test
    void createMatchShouldThrowExceptionWhenPlayerNameIsBlank() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();
        MatchService matchService = new MatchService(currentMatchStorage, null);

        assertThrows(IllegalArgumentException.class, () -> matchService.createMatch("Bob", "   "));

    }


    @Test
    void createMatchShouldThrowExceptionWhenPlayerNameIsNull() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();
        MatchService matchService = new MatchService(currentMatchStorage, null);

        assertThrows(IllegalArgumentException.class, () -> matchService.createMatch(null, "Alex"));

    }


    @Test
    void addPointToMatchShouldThrowExceptionWhenMatchNotFound() {
        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = UUID.randomUUID();

        assertThrows(MatchNotFoundException.class, () -> matchService.addPointToMatch(uuid, "Bob"));
    }


    @Test
    void addPointToMatchShouldUpdateScore2() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Don", "Ron");

        matchService.addPointToMatch(uuid, "Ron");

        Match match = matchService.getMatchByUuid(uuid);

        assertEquals(15, match.getCurrentScore().getPoints2());
        assertEquals(0, match.getCurrentScore().getPoints1());
    }


    @Test
    void addPointToMatchShouldUpdateScore() {

        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Don", "Ron");

        matchService.addPointToMatch(uuid, "Don");

        Match match = matchService.getMatchByUuid(uuid);

        assertEquals(15, match.getCurrentScore().getPoints1());

    }


    @Test
    void getMatchByUuidThrowsExceptionWhenMatchNotFound() {
        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = UUID.randomUUID();

        assertThrows(MatchNotFoundException.class, () -> matchService.getMatchByUuid(uuid));

    }


    @Test
    void getMatchByUuidTest() {
        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Pete", "Greg");

        Match match = currentMatchStorage.getMatch(uuid);

        Match result = matchService.getMatchByUuid(uuid);

        assertSame(match, result);

    }


    @Test
    void createMatchShouldSaveMatch() {
        CurrentMatchStorage currentMatchStorage = new CurrentMatchStorage();

        MatchService matchService = new MatchService(currentMatchStorage, null);

        UUID uuid = matchService.createMatch("Kate", "Mary");

        Match match = currentMatchStorage.getMatch(uuid);

        assertNotNull(match);

        assertEquals("Kate", match.getPlayer1().getName());
        assertEquals("Mary", match.getPlayer2().getName());
    }


}
