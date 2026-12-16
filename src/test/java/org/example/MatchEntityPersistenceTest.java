package org.example;

import org.example.config.HibernateUtil;
import org.example.dto.PlayerScoreResponse;
import org.example.entity.MatchEntity;
import org.example.entity.PlayerEntity;
import org.example.model.Player;
import org.example.service.FinishedMatchPersistenceService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MatchEntityPersistenceTest {

    @Test
    void countAllFinishedMatchesReturnsCorrectCount() {

        HibernateUtil hibernateUtil = new HibernateUtil();


        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);


            long countBefore = finishedMatchPersistenceService.countAllFinishedMatches();

            Integer matchId;
            Integer match1Id;

            Integer player1Id;
            Integer player2Id;

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Roger_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Rafael_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);

                MatchEntity match = new MatchEntity(player1, player2, player1);
                MatchEntity match1 = new MatchEntity(player1, player2, player2);

                session.persist(match);
                session.persist(match1);

                transaction.commit();

                matchId = match.getId();
                match1Id = match1.getId();
                player1Id = player1.getId();
                player2Id = player2.getId();

            }

            try {
                long countAfter = finishedMatchPersistenceService.countAllFinishedMatches();

                assertEquals(countBefore + 2, countAfter);

            } finally {

                try (Session session = sessionFactory.openSession()) {

                    Transaction deleteTransaction = session.beginTransaction();

                    MatchEntity loadedMatch = session.get(MatchEntity.class, matchId);
                    MatchEntity loadedMatch1 = session.get(MatchEntity.class, match1Id);

                    session.remove(loadedMatch);
                    session.remove(loadedMatch1);

                    PlayerEntity loadedPlayer1 = session.get(PlayerEntity.class, player1Id);
                    PlayerEntity loadedPlayer2 = session.get(PlayerEntity.class, player2Id);

                    session.remove(loadedPlayer1);
                    session.remove(loadedPlayer2);
                    deleteTransaction.commit();

                }

            }

        }

    }

    @Test
    void findFinishedMatchesByPlayerNameReturnsDifferentPages() {
        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            Integer player1Id;
            Integer player2Id;
            Integer player3Id;

            Integer match1Id;
            Integer match2Id;
            Integer match3Id;

            String playerName;


            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Alex_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Bob_" + UUID.randomUUID());
                PlayerEntity player3 = new PlayerEntity("John_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);
                session.persist(player3);

                MatchEntity match1 = new MatchEntity(player1, player2, player1);
                MatchEntity match2 = new MatchEntity(player3, player1, player3);
                MatchEntity match3 = new MatchEntity(player2, player3, player2);

                session.persist(match1);
                session.persist(match2);
                session.persist(match3);

                transaction.commit();

                player1Id = player1.getId();
                player2Id = player2.getId();
                player3Id = player3.getId();

                match1Id = match1.getId();
                match2Id = match2.getId();
                match3Id = match3.getId();
                playerName = (player1.getName());

            }

            try {
                FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

                List<MatchEntity> matchEntityList = finishedMatchPersistenceService.findFinishedMatchesByPlayerName(playerName, 0, 1);
                List<MatchEntity> matchEntityList1 = finishedMatchPersistenceService.findFinishedMatchesByPlayerName(playerName, 1, 1);

                assertEquals(1, matchEntityList.size());
                assertEquals(1, matchEntityList1.size());

                assertEquals(match1Id, matchEntityList.get(0).getId());
                assertEquals(match2Id, matchEntityList1.get(0).getId());

            } finally {

                try (Session session = sessionFactory.openSession()) {

                    Transaction deleteTransaction = session.beginTransaction();

                    MatchEntity loadedMatch1 = session.get(MatchEntity.class, match1Id);
                    MatchEntity loadedMatch2 = session.get(MatchEntity.class, match2Id);
                    MatchEntity loadedMatch3 = session.get(MatchEntity.class, match3Id);

                    session.remove(loadedMatch1);
                    session.remove(loadedMatch2);
                    session.remove(loadedMatch3);

                    PlayerEntity loadedPlayer1 = session.get(PlayerEntity.class, player1Id);
                    PlayerEntity loadedPlayer2 = session.get(PlayerEntity.class, player2Id);
                    PlayerEntity loadedPlayer3 = session.get(PlayerEntity.class, player3Id);

                    session.remove(loadedMatch1);
                    session.remove(loadedMatch2);
                    session.remove(loadedMatch3);

                    session.remove(loadedPlayer1);
                    session.remove(loadedPlayer2);
                    session.remove(loadedPlayer3);

                    deleteTransaction.commit();

                }

            }

        }

    }

    @Test
    void findFinishedMatchesByPlayerNameReturnsMatchesForBothPlayers() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            Integer player1Id;
            Integer player2Id;
            Integer player3Id;

            Integer match1Id;
            Integer match2Id;
            Integer match3Id;

            String playerName;


            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Alex_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Bob_" + UUID.randomUUID());
                PlayerEntity player3 = new PlayerEntity("John_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);
                session.persist(player3);

                MatchEntity match1 = new MatchEntity(player1, player2, player1);
                MatchEntity match2 = new MatchEntity(player3, player1, player3);
                MatchEntity match3 = new MatchEntity(player2, player3, player2);

                session.persist(match1);
                session.persist(match2);
                session.persist(match3);

                transaction.commit();

                player1Id = player1.getId();
                player2Id = player2.getId();
                player3Id = player3.getId();

                match1Id = match1.getId();
                match2Id = match2.getId();
                match3Id = match3.getId();
                playerName = (player1.getName());

            }

            try {
                FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

                List<MatchEntity> matchEntityList = finishedMatchPersistenceService.findFinishedMatchesByPlayerName(playerName, 0, 10);

                assertEquals(2, matchEntityList.size());

                boolean foundMatch1 = false;
                boolean foundMatch2 = false;

                assertEquals(match1Id, matchEntityList.get(0).getId());
                assertEquals(match2Id, matchEntityList.get(1).getId());

            } finally {

                try (Session session = sessionFactory.openSession()) {

                    Transaction deleteTransaction = session.beginTransaction();

                    MatchEntity loadedMatch1 = session.get(MatchEntity.class, match1Id);
                    MatchEntity loadedMatch2 = session.get(MatchEntity.class, match2Id);
                    MatchEntity loadedMatch3 = session.get(MatchEntity.class, match3Id);

                    session.remove(loadedMatch1);
                    session.remove(loadedMatch2);
                    session.remove(loadedMatch3);

                    PlayerEntity loadedPlayer1 = session.get(PlayerEntity.class, player1Id);
                    PlayerEntity loadedPlayer2 = session.get(PlayerEntity.class, player2Id);
                    PlayerEntity loadedPlayer3 = session.get(PlayerEntity.class, player3Id);

                    session.remove(loadedMatch1);
                    session.remove(loadedMatch2);
                    session.remove(loadedMatch3);

                    session.remove(loadedPlayer1);
                    session.remove(loadedPlayer2);
                    session.remove(loadedPlayer3);

                    deleteTransaction.commit();

                }

            }

        }

    }


    @Test
    void findAllFinishedMatchesReturnsDifferentPages() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            Integer matchId;
            Integer match1Id;

            Integer player1Id;
            Integer player2Id;

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Roger_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Rafael_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);

                MatchEntity match = new MatchEntity(player1, player2, player1);
                MatchEntity match1 = new MatchEntity(player1, player2, player2);

                session.persist(match);
                session.persist(match1);

                transaction.commit();

                matchId = match.getId();
                match1Id = match1.getId();
                player1Id = player1.getId();
                player2Id = player2.getId();

            }

            try {
                FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

                List<MatchEntity> matchEntities = finishedMatchPersistenceService.findAllFinishedMatches(0, 1);
                List<MatchEntity> matchEntities1 = finishedMatchPersistenceService.findAllFinishedMatches(1, 1);

                assertEquals(1, matchEntities.size());
                assertEquals(1, matchEntities1.size());

                assertNotEquals(matchEntities.get(0).getId(), matchEntities1.get(0).getId());


            } finally {

                try (Session session = sessionFactory.openSession()) {

                    Transaction deleteTransaction = session.beginTransaction();

                    MatchEntity loadedMatch = session.get(MatchEntity.class, matchId);
                    MatchEntity loadedMatch1 = session.get(MatchEntity.class, match1Id);

                    session.remove(loadedMatch);
                    session.remove(loadedMatch1);

                    PlayerEntity loadedPlayer1 = session.get(PlayerEntity.class, player1Id);
                    PlayerEntity loadedPlayer2 = session.get(PlayerEntity.class, player2Id);

                    session.remove(loadedPlayer1);
                    session.remove(loadedPlayer2);
                    deleteTransaction.commit();

                }

            }
        }

    }


    @Test
    void findAllFinishedMatchesRespectsPageSize() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            Integer matchId;

            Integer player1Id;
            Integer player2Id;

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Roger_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Rafael_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);

                MatchEntity match = new MatchEntity(player1, player2, player1);

                session.persist(match);

                transaction.commit();

                matchId = match.getId();
                player1Id = player1.getId();
                player2Id = player2.getId();

            }

            try {
                FinishedMatchPersistenceService finishedMatchPersistenceService = new FinishedMatchPersistenceService(sessionFactory);

                List<MatchEntity> matchEntities = finishedMatchPersistenceService.findAllFinishedMatches(0, 10);

                assertTrue(!matchEntities.isEmpty());
                assertTrue(matchEntities.size() <= 10);


            } finally {

                try (Session session = sessionFactory.openSession()) {

                    Transaction deleteTransaction = session.beginTransaction();

                    MatchEntity loadedMatch = session.get(MatchEntity.class, matchId);

                    session.remove(loadedMatch);

                    PlayerEntity loadedPlayer1 = session.get(PlayerEntity.class, player1Id);
                    PlayerEntity loadedPlayer2 = session.get(PlayerEntity.class, player2Id);

                    session.remove(loadedPlayer1);
                    session.remove(loadedPlayer2);
                    deleteTransaction.commit();

                }

            }
        }

    }

    @Test
    void saveMatchWithExistingAndNewPlayer() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity playerEntity = new PlayerEntity("ExistingPlayer" + UUID.randomUUID());

                session.persist(playerEntity);

                transaction.commit();

                PlayerEntity foundPlayer = session.createQuery("FROM PlayerEntity  WHERE name = :playerName",
                        PlayerEntity.class).setParameter("playerName",
                        playerEntity.getName()).getSingleResultOrNull();


                assertNotNull(foundPlayer);
                assertEquals(playerEntity.getId(), foundPlayer.getId());

                Transaction matchTransaction = session.beginTransaction();

                PlayerEntity newPlayer = new PlayerEntity("NewPlayer_" + UUID.randomUUID());

                session.persist(newPlayer);

                MatchEntity match = new MatchEntity(foundPlayer, newPlayer, newPlayer);

                session.persist(match);

                matchTransaction.commit();

                assertNotNull(match.getId());

                Transaction deleteTransaction = session.beginTransaction();

                session.remove(match);

                deleteTransaction.commit();

                Transaction deletePlayersTransaction = session.beginTransaction();

                session.remove(newPlayer);
                session.remove(playerEntity);

                deletePlayersTransaction.commit();
            }

        }

    }

    @Test
    void saveAndReadFinishedMatch() {

        HibernateUtil hibernateUtil = new HibernateUtil();

        try (SessionFactory sessionFactory = hibernateUtil.createSessionFactory()) {

            Integer matchId;

            Integer player1Id;
            Integer player2Id;

            try (Session session = sessionFactory.openSession()) {

                Transaction transaction = session.beginTransaction();

                PlayerEntity player1 = new PlayerEntity("Roger_" + UUID.randomUUID());
                PlayerEntity player2 = new PlayerEntity("Rafael_" + UUID.randomUUID());

                session.persist(player1);
                session.persist(player2);

                MatchEntity match = new MatchEntity(player1, player2, player1);

                session.persist(match);

                transaction.commit();

                matchId = match.getId();
                player1Id = player1.getId();
                player2Id = player2.getId();

            }

            try (Session readSession = sessionFactory.openSession()) {

                MatchEntity loadedMatch = readSession.get(MatchEntity.class, matchId);

                assertNotNull(loadedMatch);

                assertEquals(matchId, loadedMatch.getId());

                assertNotNull(loadedMatch.getPlayer1());
                assertNotNull(loadedMatch.getPlayer2());
                assertNotNull(loadedMatch.getWinner());

                assertEquals(loadedMatch.getPlayer1().getId(), loadedMatch.getWinner().getId());

                assertEquals(player1Id, loadedMatch.getPlayer1().getId());
                assertEquals(player2Id, loadedMatch.getPlayer2().getId());


            }
        }
    }
}
