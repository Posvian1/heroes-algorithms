package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        boolean[] occupiedY = new boolean[FIELD_HEIGHT];

        if (isLeftArmyTarget) {
            // Атакуется левая армия (x=0..2) справа налево:
            // не закрыт справа => берём максимальный X (слой 2 -> 0)
            for (int layer = unitsByRow.size() - 1; layer >= 0; layer--) {
                List<Unit> row = unitsByRow.get(layer);
                if (row == null) continue;
                for (Unit unit : row) {
                    if (unit != null && unit.isAlive()) {
                        int y = unit.getyCoordinate();
                        if (y >= 0 && y < FIELD_HEIGHT && !occupiedY[y]) {
                            result.add(unit);
                            occupiedY[y] = true;
                        }
                    }
                }
            }
        } else {
            // Атакуется правая армия (x=24..26) слева направо:
            // не закрыт слева => берём минимальный X (слой 0 -> 2)
            for (int layer = 0; layer < unitsByRow.size(); layer++) {
                List<Unit> row = unitsByRow.get(layer);
                if (row == null) continue;
                for (Unit unit : row) {
                    if (unit != null && unit.isAlive()) {
                        int y = unit.getyCoordinate();
                        if (y >= 0 && y < FIELD_HEIGHT && !occupiedY[y]) {
                            result.add(unit);
                            occupiedY[y] = true;
                        }
                    }
                }
            }
        }

        return result;
    }
}