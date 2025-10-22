package com.example.des.util;

import com.example.des.enums.TimeOutEnum;
import com.example.des.models.Game;
import com.example.des.models.dto.TimeStampDto;
import com.example.des.services.GameService;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class TimerBuilder {
    // TODO: 1. send timestamp to frontEnd?  2. when to start the first timer? what is the signal of game begin  3. when to start the election timer?

    private final StompMessageUtil stompMessageUtil;

    @Value("${custom.timer-thread-pool.core-size}")
    private int coreSize;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(coreSize);

    /**
     * set a timer for a specific delay, and broadcast to a room topic when time is up
     * @param roomId room identifier
     * @param seconds delay in seconds
     * @param timeOutEnum type of the timeout
     */
    public void setTimer (String roomId, int seconds, TimeOutEnum timeOutEnum, Instant targetTime) {
        // calculate the delay of start time
        long delayMillis = java.time.Duration.between(Instant.now(), targetTime).toMillis();
        delayMillis = Math.max(delayMillis, 0);
        long totalDelay = delayMillis + seconds * 1000L;

        scheduler.schedule(() -> {
            stompMessageUtil.timeOut(roomId, timeOutEnum);
        }, totalDelay, TimeUnit.MILLISECONDS);
    }

    public void setActionTimer (Game game) {
        setTimer(game.getRoom().getId(), game.getSettings().getStateActionDuration(),
                TimeOutEnum.ACTION, setAndSendStartTime(game));
    }

    public void setArgumentTimer (Game game) {
        setTimer(game.getRoom().getId(), game.getSettings().getArgumentPhaseDuration(),
                TimeOutEnum.ARGUMENT, setAndSendStartTime(game));
    }

    public void setElectionTimer (Game game) {
        setTimer(game.getRoom().getId(), game.getSettings().getElectionPhaseDuration(),
                TimeOutEnum.ELECTION, setAndSendStartTime(game));
    }

    /**
     * Get timestamp, store it into game and send it to the frontend
     * @param game the game in process
     * @return the current time
     */
    private Instant setAndSendStartTime (Game game) {
        Instant now = Instant.now();

        // store timestamp into game
        game.setPhaseStartTime(now);
        // broadcast to frontend
        TimeStampDto timeStampDto = new TimeStampDto(now.toEpochMilli(),
                game.getSettings().getArgumentPhaseDuration());
        stompMessageUtil.broadcastToRoom(game.getRoom().getId(), "timeStamp", timeStampDto);
        return now;
    }

    @PreDestroy
    public void shutDown() {
        scheduler.shutdown();
    }
}
