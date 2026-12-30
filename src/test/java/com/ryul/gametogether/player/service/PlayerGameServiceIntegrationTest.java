package com.ryul.gametogether.player.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ryul.gametogether.game.entity.Game;
import com.ryul.gametogether.game.repository.GameRepository;
import com.ryul.gametogether.player.DTO.UpdateTogetherRequest;
import com.ryul.gametogether.player.entity.Player;
import com.ryul.gametogether.player.entity.PlayerGame;
import com.ryul.gametogether.player.repository.PlayerGameRepository;
import com.ryul.gametogether.player.repository.PlayerRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
class PlayerGameServiceIntegrationTest {
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private PlayerGameService playerGameService;
    @Autowired
    private PlayerGameRepository playerGameRepository;
    @Autowired
    private GameRepository gameRepository;

    @Test
    void together_ON_요청_후_OFF_요청_테스트() {
        // given
        // 테스트용 객체들 준비하기
        // 더미 플레이어 저장
        Player player = new Player("test1", "test1", "test1");
        Player testPlayer = playerRepository.saveAndFlush(player);

        // 더미 게임 저장
        List<Game> testGames = new ArrayList<>();
        for(int i = 1; i <= 3; i++) {
            testGames.add(new Game(
                String.format("testGame%d", i),
                String.format("testGenre%d", i))
            );
        }
        List<Game> allTestGames = gameRepository.saveAllAndFlush(testGames);

        // 더미 플레이어 게임 저장
        List<PlayerGame> playerGames = allTestGames.stream()
            .map(game -> new PlayerGame(testPlayer, game)).toList();
        playerGames = playerGameRepository.saveAllAndFlush(playerGames);
        
        List<Long> onGameIds = playerGames.stream()
            .map(game -> game.getGame().getId()).toList();
        List<Long> offGameIds = List.of(playerGames.get(0).getGame().getId());
        
        UpdateTogetherRequest onRequest = new UpdateTogetherRequest(onGameIds, List.of());
        UpdateTogetherRequest offRequest = new UpdateTogetherRequest(List.of(), offGameIds);

        // when
        playerGameService.updateTogether(onRequest, testPlayer.getId());
        
        // then
        entityManager.flush();
        entityManager.clear();
        List<PlayerGame> afterPlayerGames = playerGameRepository.findByPlayer_Id(testPlayer.getId());
        
        for(Long gameId : onGameIds) {
            PlayerGame playerGame = afterPlayerGames.stream()
            .filter(game -> game.getGame().getId().equals(gameId))
            .findFirst()
            .orElseThrow();
            
            assertTrue(playerGame.isTogether());
        }

        // when
        playerGameService.updateTogether(offRequest, testPlayer.getId());
        
        // then
        entityManager.flush();
        entityManager.clear();
        afterPlayerGames = playerGameRepository.findByPlayer_Id(testPlayer.getId());

        for(Long gameId : offGameIds) {
            PlayerGame playerGame = afterPlayerGames.stream()
                .filter(game -> game.getGame().getId().equals(gameId))
                .findFirst()
                .orElseThrow();
            
            assertFalse(playerGame.isTogether());
        }
    }

    @Test
    void together_ON_OFF_통합_요청_테스트() {
        // given
        // 더미 플레이어 저장
        Player player = new Player("test2", "test2", "test2");
        Player testPlayer = playerRepository.saveAndFlush(player);

        // 더미 게임 저장
        List<Game> testGames = new ArrayList<>();
        for(int i = 1; i <= 3; i++) {
            testGames.add(new Game(
                String.format("testGame%d", i),
                String.format("testGenre%d", i))
            );
        }
        List<Game> allTestGames = gameRepository.saveAllAndFlush(testGames);

        // 더미 플레이어 게임 저장
        List<PlayerGame> playerGames = allTestGames.stream()
            .map(game -> new PlayerGame(testPlayer, game)).toList();
        playerGames.get(0).updateTogether(true);
        playerGames = playerGameRepository.saveAllAndFlush(playerGames);
        entityManager.clear();
        
        // 요청 데이터 구성
        List<Long> onGameIds = playerGames.stream().skip(1)
            .map(game -> game.getGame().getId()).toList();
        List<Long> offGameIds = List.of(playerGames.get(0).getGame().getId());
        UpdateTogetherRequest request = new UpdateTogetherRequest(onGameIds, offGameIds);
        
        // when
        playerGameService.updateTogether(request, player.getId());
        playerGames = playerGameRepository.findByPlayer_Id(player.getId());
        
        // then
        for(Long onId : onGameIds){
            PlayerGame onPlayerGame = playerGames.stream().filter(
                game -> game.getGame().getId().equals(onId))
                .findFirst().orElseThrow();
            assertTrue(onPlayerGame.isTogether());
        }
        for(Long offId : offGameIds){
            PlayerGame offPlayerGame = playerGames.stream().filter(
                game -> game.getGame().getId().equals(offId))
                .findFirst().orElseThrow();
            assertFalse(offPlayerGame.isTogether());
        }
    }

    @Test
    void together_소유하지_않은_게임에_ON_요청_테스트() {
        // given
        // player 준비
        Player mainPlayer = new Player("test3", "test3", "test3");
        Player subPlayer = new Player("test4", "test4", "test4");
        playerRepository.save(mainPlayer);
        playerRepository.save(subPlayer);

        // game 준비
        Game game = new Game("testGame", "testGenre");
        game = gameRepository.save(game);

        // playerGame 준비
        PlayerGame mainPlayerGame = new PlayerGame(mainPlayer, game);
        mainPlayerGame = playerGameRepository.saveAndFlush(mainPlayerGame);

        // request 준비
        UpdateTogetherRequest request = new UpdateTogetherRequest(
            List.of(mainPlayerGame.getGame().getId()), List.of());

        // when & then
        assertThrows(IllegalArgumentException.class, () -> playerGameService.updateTogether(request, subPlayer.getId()));
    }

    @Test
    void together_소유하지_않은_게임에_OFF_요청_테스트() {
        // given
        // player 준비
        Player mainPlayer = new Player("test5", "test5", "test5");
        Player subPlayer = new Player("test6", "test6", "test6");
        playerRepository.save(mainPlayer);
        playerRepository.save(subPlayer);

        // game 준비
        Game game = new Game("testGame", "testGenre");
        game = gameRepository.save(game);

        // playerGame 준비
        PlayerGame mainPlayerGame = new PlayerGame(mainPlayer, game);
        mainPlayerGame.updateTogether(true);
        mainPlayerGame = playerGameRepository.saveAndFlush(mainPlayerGame);

        // request 준비
        UpdateTogetherRequest request = new UpdateTogetherRequest(
            List.of(), List.of(mainPlayerGame.getGame().getId()));

        // when & then
        assertThrows(IllegalArgumentException.class, () -> playerGameService.updateTogether(request, subPlayer.getId()));
    }

    @Test
    void together_소유한_게임과_남의_게임을_섞어서_ON_요청_테스트() {
        // given
        // player 준비
        Player mainPlayer = new Player("test7", "test7", "test7");
        Player subPlayer = new Player("test8", "test8", "test8");
        playerRepository.save(mainPlayer);
        playerRepository.save(subPlayer);

        // game 준비
        Game game1 = new Game("testGame", "testGenre");
        Game game2 = new Game("testGame2", "testGenre2");
        game1 = gameRepository.save(game1);   
        game2 = gameRepository.save(game2);   

        // playerGame 준비
        PlayerGame mainPlayerGame = new PlayerGame(mainPlayer, game1);
        PlayerGame subPlayerGame = new PlayerGame(subPlayer, game2);
        mainPlayerGame = playerGameRepository.save(mainPlayerGame);
        subPlayerGame = playerGameRepository.saveAndFlush(subPlayerGame);

        // OnGameId 준비
        List<Long> onGameIds = new ArrayList<>();
        onGameIds.add(mainPlayerGame.getGame().getId());
        onGameIds.add(subPlayerGame.getGame().getId());

        // request 준비
        UpdateTogetherRequest request = new UpdateTogetherRequest(onGameIds, List.of());

        // when & then
        assertThrows(IllegalArgumentException.class, () -> playerGameService.updateTogether(request, mainPlayer.getId()));

        entityManager.flush();
        entityManager.clear();

        PlayerGame mainResult = playerGameRepository
            .findById(mainPlayerGame.getId())
            .orElseThrow();
        PlayerGame subResult = playerGameRepository
            .findById(subPlayerGame.getId())
            .orElseThrow();

        assertFalse(mainResult.isTogether());
        assertFalse(subResult.isTogether());
    }
}
