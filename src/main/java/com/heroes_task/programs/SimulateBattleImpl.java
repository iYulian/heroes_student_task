package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Queue;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        long playerAliveCount = getAliveCount(playerArmy);
        long computerAliveCount = getAliveCount(computerArmy);

        while (playerAliveCount > 0 && computerAliveCount > 0) {
            Queue<Unit> playerQueue = getTurnQueue(playerArmy);
            Queue<Unit> computerQueue = getTurnQueue(computerArmy);

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {
                Unit playerUnit = getNextAliveUnit(playerQueue);
                if (playerUnit != null) {
                    if (attack(playerUnit)) {
                        computerAliveCount--;
                    }

                    if (computerAliveCount == 0) {
                        return;
                    }
                }

                Unit computerUnit = getNextAliveUnit(computerQueue);
                if (computerUnit != null) {
                    if (attack(computerUnit)) {
                        playerAliveCount--;
                    }

                    if (playerAliveCount == 0) {
                        return;
                    }
                }
            }
        }
    }

    private Queue<Unit> getTurnQueue(Army army) {
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                .collect(Collectors.toCollection(ArrayDeque::new));
    }

    private Unit getNextAliveUnit(Queue<Unit> queue) {
        while (!queue.isEmpty()) {
            Unit unit = queue.poll();
            if (unit.isAlive()) {
                return unit;
            }
        }
        return null;
    }

    private boolean attack(Unit unit) throws InterruptedException {
        Unit target = unit.getProgram().attack();
        printBattleLog.printBattleLog(unit, target);
        return target != null && !target.isAlive();
    }

    private long getAliveCount(Army army) {
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .count();
    }
}