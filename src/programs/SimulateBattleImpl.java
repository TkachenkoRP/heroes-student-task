package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        int round = 0;

        System.out.println("=== BATTLE START ===");

        while (true) {
            List<Unit> playerUnits = getAliveUnitsSafely(playerArmy);
            List<Unit> computerUnits = getAliveUnitsSafely(computerArmy);

            if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                System.out.println("One army has no alive units. Battle ends.");
                break;
            }

            System.out.println("\n=== ROUND " + (round + 1) + " ===");
            System.out.println("Player: " + playerUnits.size() + " units | Computer: " + computerUnits.size() + " units");

            Set<Unit> movedThisRound = new HashSet<>();

            PriorityQueue<Unit> playerQueue = createPriorityQueue(playerUnits, movedThisRound);
            PriorityQueue<Unit> computerQueue = createPriorityQueue(computerUnits, movedThisRound);

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {
                Unit attacker = getNextAttacker(playerQueue, computerQueue);
                if (attacker == null) {
                    break;
                }

                if (!attacker.isAlive()) {
                    continue;
                }

                try {
                    Unit target = attacker.getProgram().attack();

                    if (target != null && target.isAlive()) {
                        if (printBattleLog != null) {
                            printBattleLog.printBattleLog(attacker, target);
                        }

                        attackUnit(attacker, target);

                        Thread.sleep(30);
                    }
                } catch (Exception e) {
                    System.err.println("Error during attack by " + attacker.getName() + ": " + e.getMessage());
                }

                movedThisRound.add(attacker);

                if (getAliveUnitsSafely(playerArmy).isEmpty() ||
                    getAliveUnitsSafely(computerArmy).isEmpty()) {
                    break;
                }
            }


            round++;

            playerUnits = getAliveUnitsSafely(playerArmy);
            computerUnits = getAliveUnitsSafely(computerArmy);

            System.out.println("Round " + round + " completed.");
            System.out.println("Player: " + playerUnits.size() + " | Computer: " + computerUnits.size());

            Thread.sleep(100);

        }

        determineWinner(playerArmy, computerArmy);
    }

    private List<Unit> getAliveUnitsSafely(Army army) {
        List<Unit> alive = new ArrayList<>();
        if (army == null || army.getUnits() == null) {
            return alive;
        }

        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                alive.add(unit);
            }
        }
        return alive;
    }

    private PriorityQueue<Unit> createPriorityQueue(List<Unit> units, Set<Unit> excluded) {
        PriorityQueue<Unit> queue = new PriorityQueue<>(
                Comparator.comparingInt(Unit::getBaseAttack).reversed()
        );

        for (Unit unit : units) {
            if (unit != null && !excluded.contains(unit)) {
                queue.add(unit);
            }
        }
        return queue;
    }

    private Unit getNextAttacker(PriorityQueue<Unit> playerQueue, PriorityQueue<Unit> computerQueue) {
        Unit player = playerQueue.peek();
        Unit computer = computerQueue.peek();

        if (player != null && computer != null) {
            if (player.getBaseAttack() >= computer.getBaseAttack()) {
                return playerQueue.poll();
            } else {
                return computerQueue.poll();
            }
        } else if (player != null) {
            return playerQueue.poll();
        } else if (computer != null) {
            return computerQueue.poll();
        }

        return null;
    }

    private void attackUnit(Unit attacker, Unit target) {
        try {
            int damage = calculateDamage(attacker, target);
            int newHealth = target.getHealth() - damage;
            target.setHealth(Math.max(0, newHealth));

            if (newHealth <= 0) {
                target.setAlive(false);
                System.out.println(attacker.getName() + " kills " + target.getName());
            } else {
                System.out.println(attacker.getName() + " hits " + target.getName() +
                                   " for " + damage + " damage");
            }
        } catch (Exception e) {
            System.err.println("Error in attack calculation: " + e.getMessage());
        }
    }

    private int calculateDamage(Unit attacker, Unit target) {
        int damage = attacker.getBaseAttack();

        if (attacker.getAttackBonuses() != null) {
            Double bonus = attacker.getAttackBonuses().get(target.getUnitType());
            if (bonus != null) {
                damage = (int) (damage * (1.0 + bonus));
            }
        }

        if (target.getDefenceBonuses() != null) {
            Double defense = target.getDefenceBonuses().get(attacker.getUnitType());
            if (defense != null) {
                damage = (int) (damage * (1.0 - defense));
            }
        }

        return Math.max(1, damage);
    }

    private void determineWinner(Army playerArmy, Army computerArmy) {
        List<Unit> playerUnits = getAliveUnitsSafely(playerArmy);
        List<Unit> computerUnits = getAliveUnitsSafely(computerArmy);

        System.out.println("\n=== BATTLE OVER ===");
        System.out.println("Final count - Player: " + playerUnits.size() + " | Computer: " + computerUnits.size());

        if (playerUnits.isEmpty() && computerUnits.isEmpty()) {
            System.out.println("DRAW!");
        } else if (playerUnits.isEmpty()) {
            System.out.println("COMPUTER WINS!");
        } else {
            System.out.println("PLAYER WINS!");
        }
    }

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }
}