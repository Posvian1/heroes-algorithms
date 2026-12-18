package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;
    private static final int LEFT_COLUMNS = 3; // колонки компьютера: x = 0, 1, 2

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        if (unitList == null || unitList.isEmpty()) {
            Army empty = new Army(new ArrayList<>());
            empty.setPoints(0);
            return empty;
        }

        // 1. Сортируем типы юнитов по убыванию атака/стоимость, затем здоровье/стоимость
        List<Unit> sorted = new ArrayList<>(unitList);
        sorted.sort(new Comparator<Unit>() {
            @Override
            public int compare(Unit u1, Unit u2) {
                double atk1 = (double) u1.getBaseAttack() / u1.getCost();
                double atk2 = (double) u2.getBaseAttack() / u2.getCost();
                int cmp = Double.compare(atk2, atk1);
                if (cmp != 0) return cmp;

                double hp1 = (double) u1.getHealth() / u1.getCost();
                double hp2 = (double) u2.getHealth() / u2.getCost();
                return Double.compare(hp2, hp1);
            }
        });

        // 2. Собираем все клетки левой части поля (3 колонки × 21 строка) и перемешиваем
        List<int[]> freeCells = new ArrayList<>();
        for (int x = 0; x < LEFT_COLUMNS; x++) {
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                freeCells.add(new int[]{x, y});
            }
        }
        Collections.shuffle(freeCells);

        // 3. Формируем армию: до 11 юнитов каждого типа в пределах maxPoints
        List<Unit> armyUnits = new ArrayList<>();
        int remainingPoints = maxPoints;
        int cellIndex = 0;

        for (Unit prototype : sorted) {
            if (prototype.getCost() <= 0) continue;

            int count = 0;
            while (count < MAX_UNITS_PER_TYPE
                    && remainingPoints >= prototype.getCost()
                    && cellIndex < freeCells.size()) {

                int[] pos = freeCells.get(cellIndex++);
                int x = pos[0];
                int y = pos[1];

                Unit copy = new Unit(
                        prototype.getName() + " " + (count + 1),
                        prototype.getUnitType(),
                        prototype.getHealth(),
                        prototype.getBaseAttack(),
                        prototype.getCost(),
                        prototype.getAttackType(),
                        prototype.getAttackBonuses(),
                        prototype.getDefenceBonuses(),
                        x,
                        y
                );
                copy.setAlive(true);

                armyUnits.add(copy);
                remainingPoints -= prototype.getCost();
                count++;
            }
        }

        Army army = new Army(armyUnits);
        army.setPoints(maxPoints - remainingPoints);
        return army;
    }
}