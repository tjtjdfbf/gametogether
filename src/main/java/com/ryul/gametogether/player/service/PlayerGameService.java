package com.ryul.gametogether.player.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ryul.gametogether.game.entity.Game;
import com.ryul.gametogether.game.repository.GameRepository;
import com.ryul.gametogether.player.DTO.AddPlayerGameRequest;
import com.ryul.gametogether.player.DTO.AddPlayerGameResponse;
import com.ryul.gametogether.player.DTO.UpdateTogetherRequest;
import com.ryul.gametogether.player.DTO.UpdateTogetherResponse;
import com.ryul.gametogether.player.entity.Player;
import com.ryul.gametogether.player.entity.PlayerGame;
import com.ryul.gametogether.player.repository.PlayerGameRepository;
import com.ryul.gametogether.player.repository.PlayerRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PlayerGameService {
    private final PlayerGameRepository playerGameRepository;
    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;

    public AddPlayerGameResponse addGames(AddPlayerGameRequest request, Long playerId) {

        // 요청 받은 게임 id 추출
        List<Long> gameIds = request.gameIds().stream().distinct().toList();

        // 요청에 기반한 게임 목록 추출. 존재하지 않는 id는 자동 제외
        List<Game> requestgames = gameRepository.findAllById(gameIds);

        // 중복 게임 리스트 = existPlayerGames
        List<PlayerGame> existPlayerGames = playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, gameIds);

        // PlayerGame 저장용 유저 엔티티 생성
        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new EntityNotFoundException("사용자를 찾을 수 없습니다."));

        List<PlayerGame> toSave = requestgames.stream()
            .filter(game -> existPlayerGames.stream().noneMatch(pg -> pg.getGame().getId().equals(game.getId())))
            .map(game -> new PlayerGame(player, game))
            .toList();

        playerGameRepository.saveAll(toSave);

        // GameInfo 리스트 제작
        List<AddPlayerGameResponse.GameInfo> gameInfos = toSave.stream()
            .map(playerGames -> new AddPlayerGameResponse.GameInfo(
                playerGames.getGame().getId(),
                playerGames.getGame().getName()
            )).toList();

        return new AddPlayerGameResponse(
            "내 게임 등록 성공",
            gameInfos.size(),
            gameInfos
        );
    }

    // 투게더 ON/OFF 메서드
    public UpdateTogetherResponse updateTogether(UpdateTogetherRequest request, Long playerId) {
        // 어느 유저의 라이브러리인가?
        // 테이블에서 데이터 조회 -> ToList 및 변수화 -> 리스트를 토대로 patch
        List<Long> togetherOnIds = request.onGameIds().stream().distinct().toList();
        List<Long> togetherOffIds = request.onGameIds().stream().distinct().toList();

        if (togetherOnIds.stream().anyMatch(onIds -> togetherOffIds.contains(onIds))) {
            throw new IllegalArgumentException("투게더 등록 및 해제 목록에 중복된 게임이 있습니다.");
        }

        List<PlayerGame> togetherOnGames = playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, togetherOnIds);
        List<PlayerGame> togetherOffGames = playerGameRepository.findByPlayer_IdAndGame_IdIn(playerId, togetherOffIds);

        togetherOnGames.stream().forEach(game -> game.togetherOnOff(true));
        togetherOffGames.stream().forEach(game -> game.togetherOnOff(false));

        return null;
    }
}
