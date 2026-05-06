package com.pomodoro.service;

import com.pomodoro.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TimerService {
    public enum TimerState {
        IDLE, RUNNING, PAUSED, BREAK
    }

    public enum TimerType {
        POMODORO, SHORT_BREAK, LONG_BREAK
    }

    private volatile TimerState state;
    private TimerType currentType;
    private Timer timer;
    private volatile int remainingSeconds;
    private int totalSeconds;
    private int completedPomodoros;
    private List<TimerListener> listeners;

    public interface TimerListener {
        void onTick(int remainingSeconds);
        void onStateChange(TimerState state);
        void onComplete(TimerType type);
    }

    public TimerService() {
        this.state = TimerState.IDLE;
        this.currentType = TimerType.POMODORO;
        this.listeners = new ArrayList<>();
        this.completedPomodoros = 0;
        resetTimer();
    }

    public void addListener(TimerListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TimerListener listener) {
        listeners.remove(listener);
    }

    public void start() {
        if (state == TimerState.IDLE || state == TimerState.PAUSED) {
            state = TimerState.RUNNING;
            notifyStateChange();

            timer = new Timer(true);
            timer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    if (remainingSeconds > 0) {
                        remainingSeconds--;
                        notifyTick();
                    } else {
                        complete();
                    }
                }
            }, 1000, 1000);
        }
    }

    public void pause() {
        if (state == TimerState.RUNNING) {
            state = TimerState.PAUSED;
            if (timer != null) {
                timer.cancel();
            }
            notifyStateChange();
        }
    }

    public void stop() {
        if (timer != null) {
            timer.cancel();
        }
        state = TimerState.IDLE;
        resetTimer();
        notifyStateChange();
    }

    private void complete() {
        if (timer != null) {
            timer.cancel();
        }

        if (currentType == TimerType.POMODORO) {
            completedPomodoros++;
        }

        notifyComplete();

        // 自动切换到下一个状态
        if (currentType == TimerType.POMODORO) {
            if (completedPomodoros % Constants.POMODOROS_BEFORE_LONG_BREAK == 0) {
                currentType = TimerType.LONG_BREAK;
            } else {
                currentType = TimerType.SHORT_BREAK;
            }
        } else {
            currentType = TimerType.POMODORO;
        }

        resetTimer();
        state = TimerState.IDLE;
        notifyStateChange();
    }

    private void resetTimer() {
        switch (currentType) {
            case POMODORO:
                totalSeconds = Constants.POMODORO_DURATION * 60;
                break;
            case SHORT_BREAK:
                totalSeconds = Constants.SHORT_BREAK_DURATION * 60;
                break;
            case LONG_BREAK:
                totalSeconds = Constants.LONG_BREAK_DURATION * 60;
                break;
        }
        remainingSeconds = totalSeconds;
    }

    public String getFormattedTime() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public int getProgress() {
        if (totalSeconds == 0) return 0;
        return (int) (((double) (totalSeconds - remainingSeconds) / totalSeconds) * 100);
    }

    // Getters
    public TimerState getState() { return state; }
    public TimerType getCurrentType() { return currentType; }
    public int getCompletedPomodoros() { return completedPomodoros; }
    public int getRemainingSeconds() { return remainingSeconds; }

    // 通知监听器
    private void notifyTick() {
        for (TimerListener listener : listeners) {
            listener.onTick(remainingSeconds);
        }
    }

    private void notifyStateChange() {
        for (TimerListener listener : listeners) {
            listener.onStateChange(state);
        }
    }

    private void notifyComplete() {
        for (TimerListener listener : listeners) {
            listener.onComplete(currentType);
        }
    }
}
