package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> allUnits = new ArrayList<>();
        Map<String, Integer> unitCount = new HashMap<>();
        Random random = new Random();
        int usedPoints = 0;

        unitList.sort((u1, u2) -> {
            double e1 = (double) u1.getBaseAttack() / u1.getCost();
            double e2 = (double) u2.getBaseAttack() / u2.getCost();
            if (Double.compare(e2, e1) != 0) {
                return Double.compare(e2, e1);
            }
            double h1 = (double) u1.getHealth() / u1.getCost();
            double h2 = (double) u2.getHealth() / u2.getCost();
            return Double.compare(h2, h1);
        });

        Queue<Unit> queue = new LinkedList<>(unitList);

        while (maxPoints > 0 && !queue.isEmpty()) {
            Unit unitType = queue.peek();
            String typeName = unitType.getUnitType();
            int cost = unitType.getCost();
            int count = unitCount.getOrDefault(typeName, 0);

            if (count < 11 && maxPoints >= cost) {
                int[] coords = findCoords(allUnits, random);
                if (coords != null) {
                    count++;
                    unitCount.put(typeName, count);

                    String unitName = typeName + " " + count;
                    Unit newUnit = new Unit(
                            unitName,
                            unitType.getUnitType(),
                            unitType.getHealth(),
                            unitType.getBaseAttack(),
                            unitType.getCost(),
                            unitType.getAttackType(),
                            unitType.getAttackBonuses(),
                            unitType.getDefenceBonuses(),
                            coords[0],
                            coords[1]
                    );

                    allUnits.add(newUnit);
                    army.getUnits().add(newUnit);
                    maxPoints -= cost;
                    usedPoints += cost;

                    System.out.println("Added " + allUnits.size() + " unit: " + unitName);
                } else {
                    queue.poll();
                }
            } else {
                queue.poll();
            }
        }

        army.setPoints(usedPoints);
        System.out.println("Total: " + allUnits.size() + " units, " + usedPoints + " points");
        return army;
    }

    private int[] findCoords(List<Unit> existingUnits, Random random) {
        for (int i = 0; i < 100; i++) {
            int y = random.nextInt(21); // 0-20
            int x = random.nextInt(3);  // 0, 1, 2

            boolean free = true;
            for (Unit unit : existingUnits) {
                if (unit.getxCoordinate() == x && unit.getyCoordinate() == y) {
                    free = false;
                    break;
                }
            }

            if (free) {
                return new int[]{x, y};
            }
        }
        return null;
    }
}