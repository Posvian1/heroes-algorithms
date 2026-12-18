package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            List<Unit> turnOrder = new ArrayList<>();

            if (playerArmy.getUnits() != null) {
                for (Unit unit : playerArmy.getUnits()) {
                    if (unit != null && unit.isAlive()) {
                        turnOrder.add(unit);
                    }
                }
            }
            if (computerArmy.getUnits() != null) {
                for (Unit unit : computerArmy.getUnits()) {
                    if (unit != null && unit.isAlive()) {
                        turnOrder.add(unit);
                    }
                }
            }

            turnOrder.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            for (Unit unit : turnOrder) {
                if (!unit.isAlive()) {
                    continue;
                }

                Unit target = unit.getProgram().attack();
                if (target != null && printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }

                // Задержка не обязательна; getSimSpeed() в библиотеке нет.
            }
        }
    }

    private boolean hasAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }
        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                return true;
            }
        }
        return false;
    }
}