package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();

        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return suitableUnits;
        }

        int numRows = unitsByRow.size();

        for (int row = 0; row < numRows; row++) {
            List<Unit> rowUnits = unitsByRow.get(row);
            if (rowUnits == null || rowUnits.isEmpty()) {
                continue;
            }

            int numCols = rowUnits.size();

            for (int col = 0; col < numCols; col++) {
                Unit unit = rowUnits.get(col);
                if (unit != null && unit.isAlive()) {
                    if (!isBlocked(unitsByRow, row, col, isLeftArmyTarget)) {
                        suitableUnits.add(unit);
                    }
                }
            }
        }

        return suitableUnits;
    }

    private boolean isBlocked(List<List<Unit>> unitsByRow, int row, int col, boolean isLeftArmyTarget) {
        if (isLeftArmyTarget) {
            if (row > 0) {
                List<Unit> leftRow = unitsByRow.get(row - 1);
                if (leftRow != null && col < leftRow.size()) {
                    Unit leftUnit = leftRow.get(col);
                    if (leftUnit != null && leftUnit.isAlive()) {
                        return true;
                    }
                }
            }
        } else {
            if (row < unitsByRow.size() - 1) {
                List<Unit> rightRow = unitsByRow.get(row + 1);
                if (rightRow != null && col < rightRow.size()) {
                    Unit rightUnit = rightRow.get(col);
                    if (rightUnit != null && rightUnit.isAlive()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}