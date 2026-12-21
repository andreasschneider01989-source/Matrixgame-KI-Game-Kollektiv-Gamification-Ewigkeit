# Tower Fire-Control: Quick Start

This package is a child increment of PR #287. Its core class reuses BattleDoctrineCore.Vec2 and BattleDoctrineCore.currentTowerProfile() from that parent branch.

Build from the checked-out feature branch with Java 17:

    javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
    java -cp out matrixgame.combat.TowerFireControlSelfTest

Expected result: 20 assertions in 7 test groups.

Open examples/tower-fire-control-lab.html in a modern browser for a side-by-side interactive comparison of legacy area damage and the limited-target rule.

This increment is not yet integrated into MatrixgameInfinityCanvas2 0.4.5. It does not change the live simulator or main branch.

The interactive lab's UI smoke test can be run with:

    node tests/web/tower-fire-control-lab-smoke-test.cjs

Expected result: 15 browser-UI smoke assertions.

Run the combat learning progression tests as well:

    java -cp out matrixgame.combat.CombatQuestSelfTest

Expected result: 25 assertions in 5 quest test groups.
