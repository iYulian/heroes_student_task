package com.heroes_task.programs;

import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;

class AlgorithmsTest {
    private Unit unit(String type, int attack, int health, int cost, int x, int y) {
        return new Unit(type + " 1", type, health, attack, cost, "melee", new HashMap<>(), new HashMap<>(), x, y);
    }
    private Unit at(int x, int y) { return unit("test", 10, 10, 10, x, y); }

    @Test void presetBudgetLimitAndCoordinates() {
        var templates = List.of(unit("a", 10, 10, 10, 0, 0), unit("b", 9, 10, 10, 0, 0), unit("c", 8, 10, 10, 0, 0), unit("d", 7, 10, 10, 0, 0));
        Army army = new GeneratePresetImpl().generate(templates, 435);
        assertEquals(43, army.getUnits().size());
        assertEquals(430, army.getPoints());
        assertEquals(430, army.getUnits().stream().mapToInt(Unit::getCost).sum());
        Set<String> names = new HashSet<>(), cells = new HashSet<>();
        Map<String,Integer> counts = new HashMap<>();
        for (Unit u : army.getUnits()) {
            assertTrue(names.add(u.getName()));
            assertTrue(cells.add(u.getxCoordinate() + ":" + u.getyCoordinate()));
            assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() <= 2 && u.getyCoordinate() >= 0 && u.getyCoordinate() < 21);
            assertTrue(counts.merge(u.getUnitType(), 1, Integer::sum) <= 11);
            assertTrue(u.isAlive());
        }
    }
    @Test void presetAttackRatioThenHealthRatio() {
        var a = unit("a", 20, 10, 20, 0, 0);
        var b = unit("b", 10, 30, 10, 0, 0);
        var c = unit("c", 9, 100, 10, 0, 0);
        var result = new GeneratePresetImpl().generate(List.of(c,a,b), 10);
        assertEquals("b", result.getUnits().get(0).getUnitType());
        assertNotSame(b, result.getUnits().get(0));
        assertNotSame(b.getAttackBonuses(), result.getUnits().get(0).getAttackBonuses());
    }
    @Test void presetEmptyOrUnaffordable() {
        var generator = new GeneratePresetImpl();
        assertTrue(generator.generate(List.of(), 100).getUnits().isEmpty());
        assertTrue(generator.generate(List.of(at(0,0)), 9).getUnits().isEmpty());
    }
    @Test void targetsBothSidesAndRows() {
        Unit a = at(0,2), b = at(2,2), c = at(1,3), d = at(1,2);
        var finder = new SuitableForAttackUnitsFinderImpl();
        var rows = List.of(List.of(a,c), List.of(b,d));
        assertEquals(Set.of(b,c), new HashSet<>(finder.getSuitableUnits(rows,true)));
        assertEquals(Set.of(a,c), new HashSet<>(finder.getSuitableUnits(rows,false)));
        b.setAlive(false);
        assertEquals(Set.of(d,c), new HashSet<>(finder.getSuitableUnits(rows,true)));
    }
    @Test void targetsEmptyAndDead() {
        Unit a = at(0,0); a.setAlive(false);
        var finder = new SuitableForAttackUnitsFinderImpl();
        assertTrue(finder.getSuitableUnits(List.of(List.of(a), List.of()),true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(),false).isEmpty());
    }
    private void checkPath(List<Edge> path, Unit a, Unit b, int length, List<Unit> obstacles) {
        assertEquals(length, path.size());
        assertEquals(a.getxCoordinate(),path.get(0).getX());
        assertEquals(a.getyCoordinate(),path.get(0).getY());
        assertEquals(b.getxCoordinate(),path.get(length-1).getX());
        assertEquals(b.getyCoordinate(),path.get(length-1).getY());
        for (int i=0;i<length;i++) {
            Edge e=path.get(i);
            assertTrue(e.getX()>=0 && e.getX()<27 && e.getY()>=0 && e.getY()<21);
            if(i>0) assertEquals(1,Math.max(Math.abs(e.getX()-path.get(i-1).getX()),Math.abs(e.getY()-path.get(i-1).getY())));
            for(Unit u:obstacles) if(u.isAlive()) assertFalse(e.getX()==u.getxCoordinate() && e.getY()==u.getyCoordinate());
        }
    }
    @Test void shortestPathAndDiagonal() {
        var f=new UnitTargetPathFinderImpl(); Unit a=at(0,0), b=at(4,2);
        checkPath(f.getTargetPath(a,b,List.of(a,b)),a,b,5,List.of());
        b=at(3,3); checkPath(f.getTargetPath(a,b,List.of(a,b)),a,b,4,List.of());
    }
    @Test void pathAroundWallAndDeadObstacle() {
        var f=new UnitTargetPathFinderImpl(); Unit a=at(0,0), b=at(2,0), w1=at(1,0), w2=at(1,1);
        checkPath(f.getTargetPath(a,b,List.of(a,b,w1,w2)),a,b,5,List.of(w1,w2));
        w1.setAlive(false); checkPath(f.getTargetPath(a,b,List.of(a,b,w1,w2)),a,b,3,List.of(w1,w2));
    }
    @Test void pathUnreachableAndSameCell() {
        var f=new UnitTargetPathFinderImpl(); Unit a=at(0,0), b=at(2,2);
        assertTrue(f.getTargetPath(a,b,List.of(a,b,at(0,1),at(1,0),at(1,1))).isEmpty());
        checkPath(f.getTargetPath(a,a,List.of(a)),a,a,1,List.of());
    }
    private void program(Unit u, Supplier<Unit> action) {
        u.setProgram(new Program(u,null,null,null) { public Unit attack() { return action.get(); } });
    }
    private SimulateBattleImpl simulator(List<String> log) throws Exception {
        var s=new SimulateBattleImpl(); var field=SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(s,(PrintBattleLog)(u,t)->log.add(u.getName()+":"+(t==null?"null":t.getName())));
        return s;
    }
    private Unit kill(Unit u) { u.setAlive(false); return u; }
    @Test @Timeout(3) void battleOrderSkippedDeadAndUnequalQueues() throws Exception {
        Unit p1=unit("p1",20,10,1,0,0), p2=unit("p2",10,10,1,0,1), p3=unit("p3",5,10,1,0,2), c1=unit("c1",20,10,1,2,0), c2=unit("c2",10,10,1,2,1);
        program(p1,()->kill(c1)); program(c1,()->{throw new AssertionError("dead unit acted");});
        program(c2,()->null); program(p2,()->null); program(p3,()->kill(c2));
        List<String> log=new ArrayList<>(); simulator(log).simulate(new Army(List.of(p3,p2,p1)),new Army(List.of(c2,c1)));
        assertEquals(List.of("p1 1:c1 1","c2 1:null","p2 1:null","p3 1:c2 1"),log);
    }
    @Test @Timeout(3) void battleMultipleRoundsAndComputerVictory() throws Exception {
        Unit p=unit("p",10,10,1,0,0), c=unit("c",10,10,1,2,0); int[] turns={0};
        program(p,()->null); program(c,()->++turns[0]==3?kill(p):p);
        List<String> log=new ArrayList<>(); simulator(log).simulate(new Army(List.of(p)),new Army(List.of(c)));
        assertEquals(6,log.size()); assertFalse(p.isAlive()); assertTrue(c.isAlive());
    }
    @Test @Timeout(3) void battleEmptyArmy() throws Exception {
        List<String> log=new ArrayList<>(); simulator(log).simulate(new Army(List.of()),new Army(List.of(at(2,0)))); assertTrue(log.isEmpty());
    }
    @Test @Timeout(5) void battleManyUnits() throws Exception {
        List<Unit> p=new ArrayList<>(), c=new ArrayList<>(); Deque<Unit> targets=new ArrayDeque<>();
        for(int i=0;i<1000;i++){Unit u=at(2,0); c.add(u); targets.add(u); program(u,()->null);}
        for(int i=0;i<1000;i++){Unit u=at(0,0); p.add(u); program(u,()->kill(targets.remove()));}
        List<String> log=new ArrayList<>(); simulator(log).simulate(new Army(p),new Army(c)); assertTrue(c.stream().noneMatch(Unit::isAlive));
    }
}
