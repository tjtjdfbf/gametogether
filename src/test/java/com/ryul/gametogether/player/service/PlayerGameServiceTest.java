package com.ryul.gametogether.player.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ryul.gametogether.game.entity.Game;
import com.ryul.gametogether.game.repository.GameRepository;
import com.ryul.gametogether.player.DTO.UpdateTogetherRequest;
import com.ryul.gametogether.player.DTO.UpdateTogetherResponse;
import com.ryul.gametogether.player.entity.Player;
import com.ryul.gametogether.player.entity.PlayerGame;
import com.ryul.gametogether.player.repository.PlayerGameRepository;
import com.ryul.gametogether.player.repository.PlayerRepository;

// Mockito 연결
@ExtendWith (MockitoExtension.class)
class PlayerGameServiceTest {
    // @Mock : 가짜 객체 생성
    @Mock
    private PlayerGameRepository playerGameRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private GameRepository gameRepository;
    // @InjectMocks : 가짜 객체들을 이곳에 주입
    @InjectMocks 
    private PlayerGameService playerGameService;

    @Test
    void 투게더_ON_요청_시_OFF_상태인_게임을_ON으로_변경한다() {
        // given : 테스트용 데이터 준비
        Long playerId = 1L;
        Long gameId = 10L;

        // mock은 뭐지? = 필드를 null, 0 등 무의미한 값으로 채워넣은 테스트용 객체
        // 왜 PlayerGame은 새로 만들었지? => 테스트할 대상 객체니까!
        Player player = mock(Player.class);
        Game game = mock(Game.class);

        PlayerGame playerGame = new PlayerGame(player, game);

        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(gameId), List.of());

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, List.of(gameId)
            )).thenReturn(List.of(playerGame));
        
        // when: 테스트할 메서드 실행
        UpdateTogetherResponse response =
            playerGameService.updateTogether(request, playerId);

        // then: 결과 검증
        assertTrue(playerGame.isTogether());
        assertEquals(1, response.onTogether());
        assertEquals(0, response.offTogether());
    }

    // 위 코드를 토대로 직접 작성해보기
    @Test
    void 투게더_OFF_요청_시_ON_상태인_게임을_OFF로_변경한다() {
        // given
        Long playerId = 2L;
        Long gameId = 11L;

        // Player player = mock(); <- 인자값이 없으면 컴파일 오류 발생
        Player player = mock(Player.class);
        Game game  = mock(Game.class);

        PlayerGame playerGame = new PlayerGame(player, game);
        playerGame.updateTogether(true);

        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(), List.of(gameId));

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, List.of(gameId)
            )).thenReturn(List.of(playerGame));
        // when
        UpdateTogetherResponse response = playerGameService.updateTogether(request, playerId);

        // then
        assertFalse(playerGame.isTogether());
        assertEquals(0, response.onTogether());
        assertEquals(1, response.offTogether());
    }

    @Test 
    void 투게더_요청_데이터가_모두_비어있을_경우_예외_처리() {
        // given
        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(), List.of());

        Long playerId = 3L;

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> playerGameService.updateTogether(request, playerId));
    }

    @Test
    void 투게더_ON과_OFF_요청_데이터_내_같은_게임_ID가_있을_경우_예외_처리() {
        // given
        Long playerId = 4L;
        List<Long> onGameIds = List.of(1L, 2L);
        List<Long> offGameIds = List.of(2L, 3L);

        UpdateTogetherRequest request = new UpdateTogetherRequest(onGameIds, offGameIds);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> playerGameService.updateTogether(request, playerId));
    }

    @Test
    void 사용자가_소유하지_않은_게임을_투게더_ON_요청하였을_경우_예외_처리() {
        // given
        Long playerId = 5L;
        List<Long> onGameIds = List.of(1L, 2L);

        PlayerGame playerGame = mock(PlayerGame.class);

        UpdateTogetherRequest request = new UpdateTogetherRequest(onGameIds, List.of());

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, onGameIds))
            .thenReturn(List.of(playerGame));

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> playerGameService.updateTogether(request, playerId));
    }

    @Test 
    void 사용자가_소유하지_않은_게임을_투게더_OFF_요청하였을_경우_예외_처리() {
        // given
        Long playerId = 6L;
        List<Long> offGameIds = List.of(3L, 4L);

        PlayerGame playerGame = mock(PlayerGame.class);

        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(), offGameIds);

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, offGameIds))
            .thenReturn(List.of(playerGame));

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> playerGameService.updateTogether(request, playerId));
    }

    @Test
    void 투게더_ON_요청_시_이미_ON인_게임은_바꾸지_않도록_한다() {
        // given
        // player
        Player player = mock(Player.class);
        Long playerId = 1L;
        // game
        Game game = mock(Game.class);
        Long gameId = 1L;
        // playerGame
        PlayerGame playerGame = new PlayerGame(player, game);
        // request
        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(gameId), List.of());

        playerGame.updateTogether(true);

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, List.of(gameId)))
            .thenReturn(List.of(playerGame));

        // when
        UpdateTogetherResponse response = playerGameService.updateTogether(request, playerId);

        // then
        assertTrue(playerGame.isTogether());
        assertEquals(0, response.onTogether());
    }
    @Test
    void 투게더_OFF_요청_시_이미_OFF인_게임은_바꾸지_않도록_한다() {
        // given
        // player
        Player player = mock(Player.class);
        Long playerId = 1L;
        // game
        Game game = mock(Game.class);
        Long gameId = 1L;
        // playerGame
        PlayerGame playerGame = new PlayerGame(player, game);
        // request
        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(), List.of(gameId));

        when(playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, List.of(gameId)))
            .thenReturn(List.of(playerGame));

        // when
        UpdateTogetherResponse response = playerGameService.updateTogether(request, playerId);

        // then
        assertFalse(playerGame.isTogether());
        assertEquals(0, response.offTogether());
    }
}
