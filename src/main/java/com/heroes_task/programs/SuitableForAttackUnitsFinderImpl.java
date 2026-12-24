package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Map<Integer, Unit> unitMap = new HashMap<>();
        for (List<Unit> unitList : unitsByRow) {
            for (Unit unit : unitList) {
                if (!unit.isAlive()) {
                    continue;
                }
                if (unitMap.containsKey(unit.getyCoordinate())) {
                    Unit oldUnit = unitMap.get(unit.getyCoordinate());
                    if (isUnit2CloserByXCoordinate(oldUnit, unit, isLeftArmyTarget)) {
                        unitMap.put(unit.getyCoordinate(), unit);
                    }
                } else {
                    unitMap.put(unit.getyCoordinate(), unit);
                }
            }
        }
        return new ArrayList<>(unitMap.values());
    }

    private boolean isUnit2CloserByXCoordinate(Unit unit1, Unit unit2, boolean isLeftArmyTarget) {
        boolean isCloser;
        if (isLeftArmyTarget) {
            isCloser = compareUnitByXCoordinate(unit1, unit2) < 0;
        } else {
            isCloser = compareUnitByXCoordinate(unit1, unit2) > 0;
        }
        return isCloser;
    }

    private int compareUnitByXCoordinate(Unit unit1, Unit unit2) {
        return Integer.compare(unit1.getxCoordinate(), unit2.getxCoordinate());
    }
}
