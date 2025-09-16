package org.example.usecase.handlers;

import org.example.domain.events.GameState;
import org.example.domain.events.NoUserNameEvent;
import org.example.domain.events.PlayerJoinedEvent;
import org.example.domain.model.PlayerState;
import org.example.domain.model.Players;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.JoinGameCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static org.example.usecase.commands.CommandResult.noChange;

public final class JoinGameHandler implements CommandHandler<JoinGameCMD> {
    private static final Logger log = LoggerFactory.getLogger(JoinGameHandler.class);

    @Override
    public CommandResult handle(GameState s, JoinGameCMD c) {
        log.info("[Handler] 실행");

        String playerName = c.name();
        log.info("요청 플레이어={}", playerName);
        if (playerName.isEmpty()) {
            return new CommandResult(s, List.of(new NoUserNameEvent()));
        }

        // 기존 플레이어 로드
        Players players = s.players();
        List<PlayerState> list = new ArrayList<>();
        if (players != null) {
            list.addAll(players.all());
        }

        // 최대 플레이어 체크
        if (list.size() >= 4) {
            log.info("최대 4명까지 가능, 추가 거부됨");
            return noChange(s);
        }

        // 신규 플레이어 추가
        PlayerState newPlayer = new PlayerState(list.size(), playerName, 0);
        list.add(newPlayer);
        GameState next = s.withPlayers(new Players(list, 0));
        log.info("현재플래이어 수={}, {}", next.players().all().size(), next.players().all());
        return new CommandResult(next, List.of(new PlayerJoinedEvent(newPlayer.id(), newPlayer.name())));
    }

    @Override
    public Class<JoinGameCMD> commandType() {
        return JoinGameCMD.class;
    }
}